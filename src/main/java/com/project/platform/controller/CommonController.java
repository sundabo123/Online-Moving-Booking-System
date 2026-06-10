package com.project.platform.controller;

import com.alibaba.fastjson2.JSONObject;
import com.project.platform.dto.CurrentUserDTO;
import com.project.platform.dto.LoginDTO;
import com.project.platform.dto.RetrievePasswordDTO;
import com.project.platform.dto.SendVerificationCodeDTO;
import com.project.platform.dto.UpdatePasswordDTO;
import com.project.platform.exception.CustomException;
import com.project.platform.service.AdminService;
import com.project.platform.service.CinemaService;
import com.project.platform.service.CommonService;
import com.project.platform.service.TopUpOrderService;
import com.project.platform.service.UserService;
import com.project.platform.service.VerificationCodeService;
import com.project.platform.utils.CurrentUserThreadLocal;
import com.project.platform.utils.JwtUtils;
import com.project.platform.vo.ResponseVO;
import com.project.platform.vo.SendVerificationCodeVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/common")
public class CommonController {

    @Resource
    private AdminService adminService;
    @Resource
    private UserService userService;
    @Resource
    private CinemaService cinemaService;
    @Resource
    private VerificationCodeService verificationCodeService;
    @Resource
    private TopUpOrderService topUpOrderService;

    @PostMapping("login")
    public ResponseVO<String> login(@RequestBody LoginDTO loginDTO) {
        CommonService<?> commonService = getCommonService(loginDTO.getType());
        CurrentUserDTO currentUserDTO = commonService.login(loginDTO.getUsername(), loginDTO.getPassword());
        currentUserDTO.setType(loginDTO.getType());
        String token = JwtUtils.generateToken(currentUserDTO);
        return ResponseVO.ok(token);
    }

    @PutMapping("register")
    public ResponseVO<Void> register(@RequestBody JSONObject data) {
        CommonService<?> commonService = getCommonService(data.getString("type"));
        commonService.register(data);
        return ResponseVO.ok();
    }

    @PostMapping("sendVerificationCode")
    public ResponseVO<SendVerificationCodeVO> sendVerificationCode(@RequestBody SendVerificationCodeDTO dto) {
        return ResponseVO.ok(verificationCodeService.sendCode(dto.getType(), dto.getTel(), dto.getScene()));
    }

    @PostMapping("updateCurrentUser")
    public ResponseVO<Void> updateCurrentUser(@RequestBody CurrentUserDTO currentUserDTO) {
        CommonService<?> commonService = getCommonService(CurrentUserThreadLocal.getCurrentUser().getType());
        commonService.updateCurrentUserInfo(currentUserDTO);
        return ResponseVO.ok();
    }

    @PostMapping("updatePassword")
    public ResponseVO<Void> updatePassword(@RequestBody UpdatePasswordDTO updatePassword) {
        CommonService<?> commonService = getCommonService(CurrentUserThreadLocal.getCurrentUser().getType());
        commonService.updateCurrentUserPassword(updatePassword);
        return ResponseVO.ok();
    }

    @PostMapping("resetPassword")
    public ResponseVO<Void> resetPassword(@RequestParam String type, @RequestParam Integer id) {
        CommonService<?> commonService = getCommonService(type);
        commonService.resetPassword(id);
        return ResponseVO.ok();
    }

    @GetMapping("currentUser")
    public ResponseVO<CurrentUserDTO> getCurrentUser() {
        Integer userId = CurrentUserThreadLocal.getCurrentUser().getId();
        CommonService<?> commonService = getCommonService(CurrentUserThreadLocal.getCurrentUser().getType());
        CurrentUserDTO currentUserDTO = new CurrentUserDTO();
        BeanUtils.copyProperties(commonService.selectById(userId), currentUserDTO);
        currentUserDTO.setType(CurrentUserThreadLocal.getCurrentUser().getType());
        return ResponseVO.ok(currentUserDTO);
    }

    @PostMapping("retrievePassword")
    public ResponseVO<Void> retrievePassword(@RequestBody RetrievePasswordDTO retrievePasswordDTO) {
        CommonService<?> commonService = getCommonService(retrievePasswordDTO.getType());
        commonService.retrievePassword(retrievePasswordDTO);
        return ResponseVO.ok();
    }

    @GetMapping(value = "mockTopUp/confirm/{orderNo}", produces = MediaType.TEXT_HTML_VALUE)
    public String confirmMockTopUp(@PathVariable String orderNo) {
        topUpOrderService.confirmMockPayment(orderNo);
        return """
                <html>
                <head><meta charset="UTF-8"><title>支付成功</title></head>
                <body style="font-family: Arial, sans-serif; padding: 32px; text-align: center;">
                  <h2>模拟扫码支付成功</h2>
                  <p>当前订单已标记为已支付，可以返回充值页面查看结果。</p>
                </body>
                </html>
                """;
    }

    private CommonService<?> getCommonService(String type) {
        return switch (type) {
            case "ADMIN" -> adminService;
            case "USER" -> userService;
            case "CINEMA" -> cinemaService;
            default -> throw new CustomException("用户类型错误");
        };
    }
}
