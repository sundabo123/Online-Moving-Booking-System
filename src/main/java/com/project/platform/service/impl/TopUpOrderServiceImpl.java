package com.project.platform.service.impl;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.project.platform.config.AlipayPaymentProperties;
import com.project.platform.entity.UserTopUpOrder;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.UserTopUpOrderMapper;
import com.project.platform.service.TopUpOrderService;
import com.project.platform.service.UserService;
import com.project.platform.vo.TopUpOrderVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@Slf4j
public class TopUpOrderServiceImpl implements TopUpOrderService {
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_CLOSED = "CLOSED";
    private static final String PROVIDER_ALIPAY = "ALIPAY";
    private static final String PROVIDER_MOCK = "MOCK_ALIPAY";

    @Resource
    private UserTopUpOrderMapper userTopUpOrderMapper;
    @Resource
    private UserService userService;
    @Resource
    private AlipayPaymentProperties alipayPaymentProperties;

    @Value("${server.ip:localhost}")
    private String serverIp;
    @Value("${server.port:1000}")
    private String serverPort;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TopUpOrderVO createOrder(Integer userId, BigDecimal amount) {
        validateAmount(amount);
        userService.selectById(userId);

        String orderNo = "TOPUP" + IdUtil.getSnowflakeNextIdStr();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusMinutes(alipayPaymentProperties.getExpireMinutes());
        PaymentCreateResult createResult = createPayment(orderNo, amount, expireTime);

        UserTopUpOrder order = new UserTopUpOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAmount(normalizeAmount(amount));
        order.setProvider(createResult.getProvider());
        order.setProviderTradeNo(createResult.getProviderTradeNo());
        order.setQrContent(createResult.getQrContent());
        order.setStatus(STATUS_PENDING);
        order.setExpireTime(expireTime);
        userTopUpOrderMapper.insert(order);
        return buildOrderVO(order, createResult.isMockMode(), createResult.getMockConfirmUrl());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TopUpOrderVO queryOrder(String orderNo, Integer userId) {
        UserTopUpOrder order = getOwnedOrder(orderNo, userId);
        if (STATUS_PENDING.equals(order.getStatus())) {
            if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
                order.setStatus(STATUS_CLOSED);
                userTopUpOrderMapper.updateById(order);
            } else if (PROVIDER_ALIPAY.equals(order.getProvider()) && isAlipayConfigured()) {
                syncAlipayOrder(order);
            }
        }
        UserTopUpOrder latestOrder = getOwnedOrder(orderNo, userId);
        return buildOrderVO(latestOrder, PROVIDER_MOCK.equals(latestOrder.getProvider()), buildMockConfirmUrl(latestOrder.getOrderNo()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmMockPayment(String orderNo) {
        UserTopUpOrder order = userTopUpOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new CustomException("充值订单不存在");
        }
        if (!PROVIDER_MOCK.equals(order.getProvider())) {
            throw new CustomException("当前订单不是模拟支付订单");
        }
        if (STATUS_PAID.equals(order.getStatus())) {
            return;
        }
        markPaid(order, "MOCK_" + orderNo);
    }

    private UserTopUpOrder getOwnedOrder(String orderNo, Integer userId) {
        UserTopUpOrder order = userTopUpOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new CustomException("充值订单不存在");
        }
        if (!userId.equals(order.getUserId())) {
            throw new CustomException("无权查看该充值订单");
        }
        return order;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new CustomException("充值金额不能为空");
        }
        BigDecimal normalizedAmount = normalizeAmount(amount);
        if (normalizedAmount.compareTo(BigDecimal.ONE) < 0) {
            throw new CustomException("充值金额必须为正整数");
        }
        if (normalizedAmount.stripTrailingZeros().scale() > 0) {
            throw new CustomException("充值金额必须为正整数");
        }
        if (normalizedAmount.compareTo(new BigDecimal("50000")) > 0) {
            throw new CustomException("单次充值金额不能超过50000元");
        }
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private PaymentCreateResult createPayment(String orderNo, BigDecimal amount, LocalDateTime expireTime) {
        if (!isAlipayConfigured()) {
            String mockConfirmUrl = buildMockConfirmUrl(orderNo);
            return new PaymentCreateResult(PROVIDER_MOCK, null, mockConfirmUrl, true, mockConfirmUrl);
        }

        try {
            AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
            AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
            model.setOutTradeNo(orderNo);
            model.setSubject(alipayPaymentProperties.getSubjectPrefix());
            model.setTotalAmount(normalizeAmount(amount).toPlainString());
            model.setTimeoutExpress(alipayPaymentProperties.getExpireMinutes() + "m");
            request.setBizModel(model);

            AlipayTradePrecreateResponse response = createAlipayClient().execute(request);
            if (!response.isSuccess() || !StringUtils.hasText(response.getQrCode())) {
                log.warn("支付宝预下单失败，转为开发模式模拟支付，orderNo={}, code={}, subMsg={}",
                        orderNo, response.getCode(), response.getSubMsg());
                String mockConfirmUrl = buildMockConfirmUrl(orderNo);
                return new PaymentCreateResult(PROVIDER_MOCK, null, mockConfirmUrl, true, mockConfirmUrl);
            }
            return new PaymentCreateResult(PROVIDER_ALIPAY, null, response.getQrCode(), false, null);
        } catch (Exception e) {
            log.error("创建支付宝充值订单失败，转为开发模式模拟支付", e);
            String mockConfirmUrl = buildMockConfirmUrl(orderNo);
            return new PaymentCreateResult(PROVIDER_MOCK, null, mockConfirmUrl, true, mockConfirmUrl);
        }
    }

    private void syncAlipayOrder(UserTopUpOrder order) {
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(order.getOrderNo());
            request.setBizModel(model);
            AlipayTradeQueryResponse response = createAlipayClient().execute(request);
            if (!response.isSuccess()) {
                return;
            }
            String tradeStatus = response.getTradeStatus();
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                markPaid(order, response.getTradeNo());
                return;
            }
            if ("TRADE_CLOSED".equals(tradeStatus)) {
                order.setStatus(STATUS_CLOSED);
                userTopUpOrderMapper.updateById(order);
            }
        } catch (Exception e) {
            log.error("查询支付宝订单状态失败，orderNo={}", order.getOrderNo(), e);
        }
    }

    private void markPaid(UserTopUpOrder order, String providerTradeNo) {
        int updated = userTopUpOrderMapper.markPaid(order.getOrderNo(), providerTradeNo, LocalDateTime.now());
        if (updated > 0) {
            userService.topUp(order.getUserId(), order.getAmount().floatValue());
        }
    }

    private TopUpOrderVO buildOrderVO(UserTopUpOrder order, boolean mockMode, String mockConfirmUrl) {
        TopUpOrderVO vo = new TopUpOrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setAmount(order.getAmount());
        vo.setProvider(order.getProvider());
        vo.setStatus(order.getStatus());
        vo.setExpireTime(order.getExpireTime());
        vo.setMockMode(mockMode);
        vo.setMockConfirmUrl(mockMode ? mockConfirmUrl : null);
        vo.setQrCodeBase64(generateQrCodeBase64(order.getQrContent()));
        return vo;
    }

    private String generateQrCodeBase64(String content) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        QrConfig qrConfig = new QrConfig(260, 260);
        qrConfig.setMargin(2);
        BufferedImage bufferedImage = QrCodeUtil.generate(content, qrConfig);
        return ImgUtil.toBase64DataUri(bufferedImage, "png");
    }

    private boolean isAlipayConfigured() {
        return alipayPaymentProperties.isEnabled()
                && StringUtils.hasText(alipayPaymentProperties.getAppId())
                && StringUtils.hasText(alipayPaymentProperties.getPrivateKey())
                && StringUtils.hasText(alipayPaymentProperties.getAlipayPublicKey());
    }

    private String buildMockConfirmUrl(String orderNo) {
        return "http://" + serverIp + ":" + serverPort + "/common/mockTopUp/confirm/" + orderNo;
    }

    private AlipayClient createAlipayClient() throws Exception {
        AlipayConfig config = new AlipayConfig();
        config.setServerUrl(alipayPaymentProperties.getGatewayUrl());
        config.setAppId(alipayPaymentProperties.getAppId());
        config.setPrivateKey(alipayPaymentProperties.getPrivateKey());
        config.setAlipayPublicKey(alipayPaymentProperties.getAlipayPublicKey());
        config.setFormat("json");
        config.setCharset(alipayPaymentProperties.getCharset());
        config.setSignType(alipayPaymentProperties.getSignType());
        return new DefaultAlipayClient(config);
    }

    private static class PaymentCreateResult {
        private final String provider;
        private final String providerTradeNo;
        private final String qrContent;
        private final boolean mockMode;
        private final String mockConfirmUrl;

        private PaymentCreateResult(String provider, String providerTradeNo, String qrContent, boolean mockMode, String mockConfirmUrl) {
            this.provider = provider;
            this.providerTradeNo = providerTradeNo;
            this.qrContent = qrContent;
            this.mockMode = mockMode;
            this.mockConfirmUrl = mockConfirmUrl;
        }

        public String getProvider() {
            return provider;
        }

        public String getProviderTradeNo() {
            return providerTradeNo;
        }

        public String getQrContent() {
            return qrContent;
        }

        public boolean isMockMode() {
            return mockMode;
        }

        public String getMockConfirmUrl() {
            return mockConfirmUrl;
        }
    }
}
