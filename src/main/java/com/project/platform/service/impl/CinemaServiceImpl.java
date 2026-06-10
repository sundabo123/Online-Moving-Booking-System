package com.project.platform.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.project.platform.dto.CurrentUserDTO;
import com.project.platform.dto.RetrievePasswordDTO;
import com.project.platform.dto.UpdatePasswordDTO;
import com.project.platform.entity.Cinema;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.CinemaMapper;
import com.project.platform.service.CinemaService;
import com.project.platform.service.VerificationCodeService;
import com.project.platform.util.AccountValidationUtils;
import com.project.platform.utils.CurrentUserThreadLocal;
import com.project.platform.vo.PageVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class CinemaServiceImpl implements CinemaService {
    private static final String REGISTER_SCENE = "REGISTER";
    private static final String RETRIEVE_PASSWORD_SCENE = "RETRIEVE_PASSWORD";

    @Resource
    private CinemaMapper cinemaMapper;
    @Resource
    private VerificationCodeService verificationCodeService;

    @Value("${resetPassword}")
    private String resetPassword;

    @Override
    public PageVO<Cinema> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<Cinema> page = new PageVO<>();
        List<Cinema> list = cinemaMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(cinemaMapper.queryCount(query));
        return page;
    }

    @Override
    public Cinema selectById(Integer id) {
        return cinemaMapper.selectById(id);
    }

    @Override
    public List<Cinema> list() {
        return cinemaMapper.list();
    }

    @Override
    public void insert(Cinema entity) {
        normalizeEntity(entity);
        if (entity.getPassword() == null) {
            entity.setPassword(resetPassword);
        }
        validateCreateEntity(entity);
        cinemaMapper.insert(entity);
    }

    @Override
    public void updateById(Cinema entity) {
        normalizeEntity(entity);
        validateUpdatableFields(entity);
        checkUsernameUnique(entity.getUsername(), entity.getId());
        if (AccountValidationUtils.trimToNull(entity.getTel()) != null) {
            checkTelUnique(entity.getTel(), entity.getId());
        }
        cinemaMapper.updateById(entity);
    }

    @Override
    public void removeByIds(List<Integer> ids) {
        cinemaMapper.removeByIds(ids);
    }

    @Override
    public CurrentUserDTO login(String username, String password) {
        Cinema cinema = cinemaMapper.selectByUserName(username);
        if (cinema == null || !cinema.getPassword().equals(password)) {
            throw new CustomException("用户名或密码错误");
        }
        if ("禁用".equals(cinema.getStatus())) {
            throw new CustomException("当前账号已被禁用");
        }
        CurrentUserDTO currentUserDTO = new CurrentUserDTO();
        BeanUtils.copyProperties(cinema, currentUserDTO);
        return currentUserDTO;
    }

    @Override
    public void register(JSONObject data) {
        String tel = AccountValidationUtils.trimToNull(data.getString("tel"));
        verificationCodeService.validateCode("CINEMA", tel, REGISTER_SCENE, data.getString("code"));

        Cinema cinema = new Cinema();
        cinema.setUsername(AccountValidationUtils.trimToNull(data.getString("username")));
        cinema.setNickname(AccountValidationUtils.trimToNull(data.getString("nickname")));
        cinema.setAvatarUrl(AccountValidationUtils.trimToNull(data.getString("avatarUrl")));
        cinema.setPassword(AccountValidationUtils.trimToNull(data.getString("password")));
        cinema.setAddress(AccountValidationUtils.trimToNull(data.getString("address")));
        cinema.setLabel(AccountValidationUtils.trimToNull(data.getString("label")));
        cinema.setTel(tel);
        cinema.setStatus("启用");
        insert(cinema);
        verificationCodeService.clearCode("CINEMA", tel, REGISTER_SCENE);
    }

    @Override
    public void updateCurrentUserInfo(CurrentUserDTO currentUserDTO) {
        Cinema cinema = cinemaMapper.selectById(currentUserDTO.getId());
        cinema.setNickname(AccountValidationUtils.trimToNull(currentUserDTO.getNickname()));
        cinema.setAvatarUrl(AccountValidationUtils.trimToNull(currentUserDTO.getAvatarUrl()));
        cinema.setTel(AccountValidationUtils.trimToNull(currentUserDTO.getTel()));
        cinema.setEmail(AccountValidationUtils.trimToNull(currentUserDTO.getEmail()));
        cinema.setAddress(AccountValidationUtils.trimToNull(currentUserDTO.getAddress()));
        cinema.setLabel(AccountValidationUtils.trimToNull(currentUserDTO.getLabel()));
        AccountValidationUtils.validateNickname(cinema.getNickname());
        AccountValidationUtils.validateTel(cinema.getTel());
        AccountValidationUtils.validateEmail(cinema.getEmail());
        if (!Objects.equals(AccountValidationUtils.trimToNull(cinema.getLabel()), null) && cinema.getLabel().length() > 100) {
            throw new CustomException("影院标签长度不能超过100个字符");
        }
        checkTelUnique(cinema.getTel(), cinema.getId());
        cinemaMapper.updateById(cinema);
    }

    @Override
    public void updateCurrentUserPassword(UpdatePasswordDTO updatePassword) {
        Cinema cinema = cinemaMapper.selectById(CurrentUserThreadLocal.getCurrentUser().getId());
        if (!cinema.getPassword().equals(updatePassword.getOldPassword())) {
            throw new CustomException("旧密码不正确");
        }
        String newPassword = AccountValidationUtils.trimToNull(updatePassword.getNewPassword());
        AccountValidationUtils.validatePassword(newPassword);
        cinema.setPassword(newPassword);
        cinemaMapper.updateById(cinema);
    }

    @Override
    public void resetPassword(Integer id) {
        AccountValidationUtils.validatePassword(resetPassword);
        Cinema cinema = cinemaMapper.selectById(id);
        cinema.setPassword(resetPassword);
        cinemaMapper.updateById(cinema);
    }

    @Override
    public void retrievePassword(RetrievePasswordDTO retrievePasswordDTO) {
        String tel = AccountValidationUtils.trimToNull(retrievePasswordDTO.getTel());
        String password = AccountValidationUtils.trimToNull(retrievePasswordDTO.getPassword());
        AccountValidationUtils.validateTel(tel);
        AccountValidationUtils.validatePassword(password);
        verificationCodeService.validateCode("CINEMA", tel, RETRIEVE_PASSWORD_SCENE, retrievePasswordDTO.getCode());
        Cinema cinema = cinemaMapper.selectByTel(tel);
        if (cinema == null) {
            throw new CustomException("手机号不存在");
        }
        cinema.setPassword(password);
        cinemaMapper.updateById(cinema);
        verificationCodeService.clearCode("CINEMA", tel, RETRIEVE_PASSWORD_SCENE);
    }

    @Override
    public boolean existsByTel(String tel) {
        return cinemaMapper.selectByTel(tel) != null;
    }

    private void validateCreateEntity(Cinema entity) {
        AccountValidationUtils.validateUsername(entity.getUsername());
        AccountValidationUtils.validateNickname(entity.getNickname());
        AccountValidationUtils.validatePassword(entity.getPassword());
        AccountValidationUtils.validateTel(entity.getTel());
        if (entity.getLabel() == null) {
            throw new CustomException("影院标签不能为空");
        }
        checkUsernameUnique(entity.getUsername(), entity.getId());
        checkTelUnique(entity.getTel(), entity.getId());
    }

    private void validateUpdatableFields(Cinema entity) {
        if (entity.getUsername() != null) {
            AccountValidationUtils.validateUsername(entity.getUsername());
        }
        if (entity.getNickname() != null) {
            AccountValidationUtils.validateNickname(entity.getNickname());
        }
        if (entity.getPassword() != null) {
            AccountValidationUtils.validatePassword(entity.getPassword());
        }
        if (entity.getTel() != null) {
            AccountValidationUtils.validateTel(entity.getTel());
        }
        if (entity.getEmail() != null) {
            AccountValidationUtils.validateEmail(entity.getEmail());
        }
        if (entity.getLabel() != null && entity.getLabel().length() > 100) {
            throw new CustomException("影院标签长度不能超过100个字符");
        }
    }

    private void normalizeEntity(Cinema entity) {
        entity.setUsername(AccountValidationUtils.trimToNull(entity.getUsername()));
        entity.setNickname(AccountValidationUtils.trimToNull(entity.getNickname()));
        entity.setAvatarUrl(AccountValidationUtils.trimToNull(entity.getAvatarUrl()));
        entity.setPassword(AccountValidationUtils.trimToNull(entity.getPassword()));
        entity.setTel(AccountValidationUtils.trimToNull(entity.getTel()));
        entity.setEmail(AccountValidationUtils.trimToNull(entity.getEmail()));
        entity.setAddress(AccountValidationUtils.trimToNull(entity.getAddress()));
        entity.setLabel(AccountValidationUtils.trimToNull(entity.getLabel()));
    }

    private void checkUsernameUnique(String username, Integer currentId) {
        if (username == null) {
            return;
        }
        Cinema existing = cinemaMapper.selectByUserName(username);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("用户名已存在");
        }
    }

    private void checkTelUnique(String tel, Integer currentId) {
        Cinema existing = cinemaMapper.selectByTel(tel);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("手机号已存在");
        }
    }
}
