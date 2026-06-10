package com.project.platform.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.project.platform.dto.CurrentUserDTO;
import com.project.platform.dto.RetrievePasswordDTO;
import com.project.platform.dto.UpdatePasswordDTO;
import com.project.platform.entity.User;
import com.project.platform.exception.CustomException;
import com.project.platform.mapper.UserMapper;
import com.project.platform.service.UserService;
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
public class UserServiceImpl implements UserService {
    private static final String REGISTER_SCENE = "REGISTER";
    private static final String RETRIEVE_PASSWORD_SCENE = "RETRIEVE_PASSWORD";

    @Resource
    private UserMapper userMapper;
    @Resource
    private VerificationCodeService verificationCodeService;

    @Value("${resetPassword}")
    private String resetPassword;

    @Override
    public PageVO<User> page(Map<String, Object> query, Integer pageNum, Integer pageSize) {
        PageVO<User> page = new PageVO<>();
        List<User> list = userMapper.queryPage((pageNum - 1) * pageSize, pageSize, query);
        page.setList(list);
        page.setTotal(userMapper.queryCount(query));
        return page;
    }

    @Override
    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<User> list() {
        return userMapper.list();
    }

    @Override
    public void insert(User entity) {
        normalizeEntity(entity);
        if (entity.getPassword() == null) {
            entity.setPassword(resetPassword);
        }
        validateCreateEntity(entity);
        entity.setBalance(entity.getBalance() == null ? 0.0f : entity.getBalance());
        userMapper.insert(entity);
    }

    @Override
    public void updateById(User entity) {
        normalizeEntity(entity);
        validateUpdatableFields(entity);
        checkUsernameUnique(entity.getUsername(), entity.getId());
        if (AccountValidationUtils.trimToNull(entity.getTel()) != null) {
            checkTelUnique(entity.getTel(), entity.getId());
        }
        userMapper.updateById(entity);
    }

    @Override
    public void removeByIds(List<Integer> ids) {
        userMapper.removeByIds(ids);
    }

    @Override
    public CurrentUserDTO login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new CustomException("用户名或密码错误");
        }
        if ("禁用".equals(user.getStatus())) {
            throw new CustomException("当前账号已被禁用");
        }
        CurrentUserDTO currentUserDTO = new CurrentUserDTO();
        BeanUtils.copyProperties(user, currentUserDTO);
        return currentUserDTO;
    }

    @Override
    public void register(JSONObject data) {
        String tel = AccountValidationUtils.trimToNull(data.getString("tel"));
        verificationCodeService.validateCode("USER", tel, REGISTER_SCENE, data.getString("code"));

        User user = new User();
        user.setUsername(AccountValidationUtils.trimToNull(data.getString("username")));
        user.setNickname(AccountValidationUtils.trimToNull(data.getString("nickname")));
        user.setAvatarUrl(AccountValidationUtils.trimToNull(data.getString("avatarUrl")));
        user.setPassword(AccountValidationUtils.trimToNull(data.getString("password")));
        user.setTel(tel);
        user.setBalance(0F);
        user.setStatus("启用");
        insert(user);
        verificationCodeService.clearCode("USER", tel, REGISTER_SCENE);
    }

    @Override
    public void updateCurrentUserInfo(CurrentUserDTO currentUserDTO) {
        User user = userMapper.selectById(currentUserDTO.getId());
        user.setNickname(AccountValidationUtils.trimToNull(currentUserDTO.getNickname()));
        user.setAvatarUrl(AccountValidationUtils.trimToNull(currentUserDTO.getAvatarUrl()));
        user.setTel(AccountValidationUtils.trimToNull(currentUserDTO.getTel()));
        user.setEmail(AccountValidationUtils.trimToNull(currentUserDTO.getEmail()));
        AccountValidationUtils.validateNickname(user.getNickname());
        AccountValidationUtils.validateTel(user.getTel());
        AccountValidationUtils.validateEmail(user.getEmail());
        checkTelUnique(user.getTel(), user.getId());
        userMapper.updateById(user);
    }

    @Override
    public void updateCurrentUserPassword(UpdatePasswordDTO updatePassword) {
        User user = userMapper.selectById(CurrentUserThreadLocal.getCurrentUser().getId());
        if (!user.getPassword().equals(updatePassword.getOldPassword())) {
            throw new CustomException("旧密码不正确");
        }
        String newPassword = AccountValidationUtils.trimToNull(updatePassword.getNewPassword());
        AccountValidationUtils.validatePassword(newPassword);
        user.setPassword(newPassword);
        userMapper.updateById(user);
    }

    @Override
    public void resetPassword(Integer id) {
        AccountValidationUtils.validatePassword(resetPassword);
        User user = userMapper.selectById(id);
        user.setPassword(resetPassword);
        userMapper.updateById(user);
    }

    @Override
    public void retrievePassword(RetrievePasswordDTO retrievePasswordDTO) {
        String tel = AccountValidationUtils.trimToNull(retrievePasswordDTO.getTel());
        String password = AccountValidationUtils.trimToNull(retrievePasswordDTO.getPassword());
        AccountValidationUtils.validateTel(tel);
        AccountValidationUtils.validatePassword(password);
        verificationCodeService.validateCode("USER", tel, RETRIEVE_PASSWORD_SCENE, retrievePasswordDTO.getCode());
        User user = userMapper.selectByTel(tel);
        if (user == null) {
            throw new CustomException("手机号不存在");
        }
        user.setPassword(password);
        userMapper.updateById(user);
        verificationCodeService.clearCode("USER", tel, RETRIEVE_PASSWORD_SCENE);
    }

    @Override
    public boolean existsByTel(String tel) {
        return userMapper.selectByTel(tel) != null;
    }

    @Override
    public void topUp(Integer userId, Float amount) {
        User user = selectById(userId);
        user.setBalance(user.getBalance() + amount);
        userMapper.updateById(user);
    }

    @Override
    public void consumption(Integer userId, Float amount) {
        User user = selectById(userId);
        user.setBalance(user.getBalance() - amount);
        if (user.getBalance() < 0) {
            throw new CustomException("余额不足");
        }
        userMapper.updateById(user);
    }

    private void validateCreateEntity(User entity) {
        AccountValidationUtils.validateUsername(entity.getUsername());
        AccountValidationUtils.validateNickname(entity.getNickname());
        AccountValidationUtils.validatePassword(entity.getPassword());
        AccountValidationUtils.validateTel(entity.getTel());
        checkUsernameUnique(entity.getUsername(), entity.getId());
        checkTelUnique(entity.getTel(), entity.getId());
    }

    private void validateUpdatableFields(User entity) {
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

    private void normalizeEntity(User entity) {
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
        User existing = userMapper.selectByUsername(username);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("用户名已存在");
        }
    }

    private void checkTelUnique(String tel, Integer currentId) {
        User existing = userMapper.selectByTel(tel);
        if (existing != null && !Objects.equals(existing.getId(), currentId)) {
            throw new CustomException("手机号已存在");
        }
    }
}
