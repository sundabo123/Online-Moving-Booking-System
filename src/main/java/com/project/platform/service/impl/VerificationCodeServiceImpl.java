package com.project.platform.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.project.platform.config.AliyunSmsProperties;
import com.project.platform.entity.Admin;
import com.project.platform.entity.Cinema;
import com.project.platform.entity.User;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.AdminMapper;
import com.project.platform.mapper.CinemaMapper;
import com.project.platform.mapper.UserMapper;
import com.project.platform.service.VerificationCodeService;
import com.project.platform.util.AccountValidationUtils;
import com.project.platform.vo.SendVerificationCodeVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cn.hutool.core.util.RandomUtil;

@Service
@Slf4j
public class VerificationCodeServiceImpl implements VerificationCodeService {
    private static final Duration EXPIRE_DURATION = Duration.ofMinutes(5);
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);
    private static final String REGISTER_SCENE = "REGISTER";
    private static final String RETRIEVE_PASSWORD_SCENE = "RETRIEVE_PASSWORD";

    private final Map<String, CodeRecord> codeStore = new ConcurrentHashMap<>();

    @Resource
    private AliyunSmsProperties aliyunSmsProperties;
    @Resource
    private AdminMapper adminMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private CinemaMapper cinemaMapper;

    @Override
    public SendVerificationCodeVO sendCode(String type, String tel, String scene) {
        String normalizedType = normalizeType(type);
        String normalizedScene = normalizeScene(scene);
        String normalizedTel = AccountValidationUtils.trimToNull(tel);
        AccountValidationUtils.validateTel(normalizedTel);
        validateBusinessScene(normalizedType, normalizedTel, normalizedScene);

        String key = buildKey(normalizedType, normalizedScene, normalizedTel);
        LocalDateTime now = LocalDateTime.now();
        CodeRecord existing = codeStore.get(key);
        if (existing != null && existing.getSentAt().plusSeconds(SEND_INTERVAL.getSeconds()).isAfter(now)) {
            throw new CustomException("验证码发送过于频繁，请稍后再试");
        }

        String code = RandomUtil.randomNumbers(6);
        boolean mockMode = !isAliyunSmsConfigured();
        if (mockMode) {
            log.warn("阿里云短信未配置，当前使用开发模式验证码，手机号：{}，验证码：{}", normalizedTel, code);
        } else {
            sendByAliyun(normalizedTel, code);
        }

        codeStore.put(key, new CodeRecord(code, now, now.plusSeconds(EXPIRE_DURATION.getSeconds())));

        SendVerificationCodeVO result = new SendVerificationCodeVO();
        result.setExpireSeconds((int) EXPIRE_DURATION.getSeconds());
        result.setCooldownSeconds((int) SEND_INTERVAL.getSeconds());
        result.setMockMode(mockMode);
        result.setDebugCode(mockMode && aliyunSmsProperties.isDebugReturnCode() ? code : null);
        return result;
    }

    @Override
    public void validateCode(String type, String tel, String scene, String code) {
        String normalizedType = normalizeType(type);
        String normalizedScene = normalizeScene(scene);
        String normalizedTel = AccountValidationUtils.trimToNull(tel);
        AccountValidationUtils.validateTel(normalizedTel);
        if (!StringUtils.hasText(code)) {
            throw new CustomException("验证码不能为空");
        }

        String key = buildKey(normalizedType, normalizedScene, normalizedTel);
        CodeRecord record = codeStore.get(key);
        if (record == null) {
            throw new CustomException("验证码不存在或已失效，请重新获取");
        }
        if (record.getExpireAt().isBefore(LocalDateTime.now())) {
            codeStore.remove(key);
            throw new CustomException("验证码已过期，请重新获取");
        }
        if (!record.getCode().equals(code.trim())) {
            throw new CustomException("验证码错误");
        }
    }

    @Override
    public void clearCode(String type, String tel, String scene) {
        codeStore.remove(buildKey(normalizeType(type), normalizeScene(scene), AccountValidationUtils.trimToNull(tel)));
    }

    private void validateBusinessScene(String type, String tel, String scene) {
        boolean telExists = existsByTel(type, tel);
        if (REGISTER_SCENE.equals(scene) && telExists) {
            throw new CustomException("该手机号已被注册");
        }
        if (RETRIEVE_PASSWORD_SCENE.equals(scene) && !telExists) {
            throw new CustomException("该手机号尚未注册");
        }
    }

    private boolean existsByTel(String type, String tel) {
        return switch (type) {
            case "ADMIN" -> adminMapper.selectByTel(tel) != null;
            case "USER" -> userMapper.selectByTel(tel) != null;
            case "CINEMA" -> cinemaMapper.selectByTel(tel) != null;
            default -> throw new CustomException("用户类型错误");
        };
    }

    private String normalizeType(String type) {
        if (!StringUtils.hasText(type)) {
            throw new CustomException("用户类型不能为空");
        }
        return type.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeScene(String scene) {
        if (!StringUtils.hasText(scene)) {
            throw new CustomException("验证码场景不能为空");
        }
        String value = scene.trim().toUpperCase(Locale.ROOT);
        if (!REGISTER_SCENE.equals(value) && !RETRIEVE_PASSWORD_SCENE.equals(value)) {
            throw new CustomException("验证码场景错误");
        }
        return value;
    }

    private String buildKey(String type, String scene, String tel) {
        return type + ":" + scene + ":" + tel;
    }

    private boolean isAliyunSmsConfigured() {
        return aliyunSmsProperties.isEnabled()
                && StringUtils.hasText(aliyunSmsProperties.getAccessKeyId())
                && StringUtils.hasText(aliyunSmsProperties.getAccessKeySecret())
                && StringUtils.hasText(aliyunSmsProperties.getSignName())
                && StringUtils.hasText(aliyunSmsProperties.getTemplateCode());
    }

    private void sendByAliyun(String tel, String code) {
        try {
            Config config = new Config()
                    .setAccessKeyId(aliyunSmsProperties.getAccessKeyId())
                    .setAccessKeySecret(aliyunSmsProperties.getAccessKeySecret());
            config.setEndpoint(aliyunSmsProperties.getEndpoint());
            Client client = new Client(config);

            JSONObject templateParam = new JSONObject();
            templateParam.put(aliyunSmsProperties.getCodeParamName(), code);

            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(tel)
                    .setSignName(aliyunSmsProperties.getSignName())
                    .setTemplateCode(aliyunSmsProperties.getTemplateCode())
                    .setTemplateParam(templateParam.toJSONString());
            SendSmsResponse response = client.sendSms(request);
            String resultCode = response.getBody().getCode();
            if (!"OK".equalsIgnoreCase(resultCode)) {
                throw new CustomException("验证码发送失败：" + response.getBody().getMessage());
            }
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.error("阿里云短信发送失败", e);
            throw new CustomException("验证码发送失败，请稍后重试");
        }
    }

    private static class CodeRecord {
        private final String code;
        private final LocalDateTime sentAt;
        private final LocalDateTime expireAt;

        private CodeRecord(String code, LocalDateTime sentAt, LocalDateTime expireAt) {
            this.code = code;
            this.sentAt = sentAt;
            this.expireAt = expireAt;
        }

        public String getCode() {
            return code;
        }

        public LocalDateTime getSentAt() {
            return sentAt;
        }

        public LocalDateTime getExpireAt() {
            return expireAt;
        }
    }
}
