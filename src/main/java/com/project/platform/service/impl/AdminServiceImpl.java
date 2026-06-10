package com.project.platform.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.project.platform.dto.CurrentUserDTO;
import com.project.platform.dto.RetrievePasswordDTO;
import com.project.platform.dto.UpdatePasswordDTO;
import com.project.platform.entity.Admin;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.AdminMapper;
import com.project.platform.service.AdminService;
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
public class AdminServiceImpl implements AdminService {
    private static final String REGISTER_SCENE = "REGISTER";
    private static final String RETRIEVE_PASSWORD_SCENE = "RETRIEVE_PASSWORD";

    @Resource
    private AdminMapper adminMapper;
    @Resource
    private VerificationCodeService verificationCodeService;

    @Value("${resetPassword}")
    private String resetPassword;

    @Override
    public PageVO<Admin> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<Admin> page = new PageVO<>();
        List<Admin> list = adminMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(adminMapper.queryCount(query));
        return page;
    }

    @Override
    public Admin selectById(Integer id) {
        return adminMapper.selectById(id);
    }

    @Override
    public List<Admin> list() {
        return adminMapper.list();
    }

    @Override
    public void insert(Admin entity) {
        normalizeEntity(entity);
        if (entity.getPassword() == null) {
            entity.setPassword(resetPassword);
        }
        validateCreateEntity(entity);
        adminMapper.insert(entity);
    }

    @Override
    public void updateById(Admin entity) {
        normalizeEntity(entity);
        validateUpdatableFields(entity);
        checkUsernameUnique(entity.getUsername(), entity.getId());
        if (AccountValidationUtils.trimToNull(entity.getTel()) != null) {
            checkTelUnique(entity.getTel(), entity.getId());
        }
        adminMapper.updateById(entity);
    }

    @Override
    public void removeByIds(List<Integer> ids) {
        adminMapper.removeByIds(ids);
    }

    @Override
    public CurrentUserDTO login(String username, String password) {
        Admin admin = adminMapper.selectByUserName(username);
        if (admin == null || !admin.getPassword().equals(password)) {
            throw new CustomException("用户名或密码错误");
        }
        if ("禁用".equals(admin.getStatus())) {
            throw new CustomException("当前账号已被禁用");
        }
        CurrentUserDTO currentUserDTO = new CurrentUserDTO();
        BeanUtils.copyProperties(admin, currentUserDTO);
        return currentUserDTO;
    }

    @Override
    public void register(JSONObject data) {
        String tel = AccountValidationUtils.trimToNull(data.getString("tel"));
        verificationCodeService.validateCode("ADMIN", tel, REGISTER_SCENE, data.getString("code"));

        Admin admin = new Admin();
        admin.setUsername(AccountValidationUtils.trimToNull(data.getString("username")));
        admin.setNickname(AccountValidationUtils.trimToNull(data.getString("nickname")));
        admin.setAvatarUrl(AccountValidationUtils.trimToNull(data.getString("avatarUrl")));
        admin.setPassword(AccountValidationUtils.trimToNull(data.getString("password")));
        admin.setTel(tel);
        admin.setStatus("启用");
        insert(admin);
        verificationCodeService.clearCode("ADMIN", tel, REGISTER_SCENE);
    }

    @Override
    public void updateCurrentUserInfo(CurrentUserDTO currentUserDTO) {
        Admin admin = adminMapper.selectById(currentUserDTO.getId());
        admin.setNickname(AccountValidationUtils.trimToNull(currentUserDTO.getNickname()));
        admin.setAvatarUrl(AccountValidationUtils.trimToNull(currentUserDTO.getAvatarUrl()));
        admin.setTel(AccountValidationUtils.trimToNull(currentUserDTO.getTel()));
        admin.setEmail(AccountValidationUtils.trimToNull(currentUserDTO.getEmail()));
        AccountValidationUtils.validateNickname(admin.getNickname());
        AccountValidationUtils.validateTel(admin.getTel());
        AccountValidationUtils.validateEmail(admin.getEmail());
        checkTelUnique(admin.getTel(), admin.getId());
        adminMapper.updateById(admin);
    }

    @Override
    public void updateCurrentUserPassword(UpdatePasswordDTO updatePassword) {
        Admin admin = adminMapper.selectById(CurrentUserThreadLocal.getCurrentUser().getId());
        if (!admin.getPassword().equals(updatePassword.getOldPassword())) {
            throw new CustomException("旧密码不正确");
        }
        String newPassword = AccountValidationUtils.trimToNull(updatePassword.getNewPassword());
        AccountValidationUtils.validatePassword(newPassword);
        admin.setPassword(newPassword);
        adminMapper.updateById(admin);
    }

    @Override
    public void resetPassword(Integer id) {
        AccountValidationUtils.validatePassword(resetPassword);
        Admin admin = adminMapper.selectById(id);
        admin.setPassword(resetPassword);
        adminMapper.updateById(admin);
    }

    @Override
    public void retrievePassword(RetrievePasswordDTO retrievePasswordDTO) {
        String tel = AccountValidationUtils.trimToNull(retrievePasswordDTO.getTel());
        String password = AccountValidationUtils.trimToNull(retrievePasswordDTO.getPassword());
        AccountValidationUtils.validateTel(tel);
        AccountValidationUtils.validatePassword(password);
        verificationCodeService.validateCode("ADMIN", tel, RETRIEVE_PASSWORD_SCENE, retrievePasswordDTO.getCode());
        Admin admin = adminMapper.selectByTel(tel);
        if (admin == null) {
            throw new CustomException("手机号不存在");
        }
        admin.setPassword(password);
        adminMapper.updateById(admin);
        verificationCodeService.clearCode("ADMIN", tel, RETRIEVE_PASSWORD_SCENE);
    }

    @Override
    public boolean existsByTel(String tel) {
        return adminMapper.selectByTel(tel) != null;
    }

    private void validateCreateEntity(Admin entity) {
        AccountValidationUtils.validateUsername(entity.getUsername());
        AccountValidationUtils.validateNickname(entity.getNickname());
        AccountValidationUtils.validatePassword(entity.getPassword());
        AccountValidationUtils.validateTel(entity.getTel());
        checkUsernameUnique(entity.getUsername(), entity.getId());
    }

    private void validateUpdatableFields(Admin entity) {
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
    }

    private void normalizeEntity(Admin entity) {
        entity.setUsername(AccountValidationUtils.trimToNull(entity.getUsername()));
        entity.setNickname(AccountValidationUtils.trimToNull(entity.getNickname()));
        entity.setAvatarUrl(AccountValidationUtils.trimToNull(entity.getAvatarUrl()));
        entity.setPassword(AccountValidationUtils.trimToNull(entity.getPassword()));
        entity.setTel(AccountValidationUtils.trimToNull(entity.getTel()));
        entity.setEmail(AccountValidationUtils.trimToNull(entity.getEmail()));
    }

    private void checkUsernameUnique(String username, Integer currentId) {
        if (username == null) {
            return;
        }
        Admin existing = adminMapper.selectByUserName(username);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("用户名已存在");
        }
    }

    private void checkTelUnique(String tel, Integer currentId) {
        Admin existing = adminMapper.selectByTel(tel);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("手机号已存在");
        }
    }
}
