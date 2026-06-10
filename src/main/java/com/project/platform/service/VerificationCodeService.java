package com.project.platform.service;

import com.project.platform.vo.SendVerificationCodeVO;

public interface VerificationCodeService {
    SendVerificationCodeVO sendCode(String type, String tel, String scene);

    void validateCode(String type, String tel, String scene, String code);

    void clearCode(String type, String tel, String scene);
}
