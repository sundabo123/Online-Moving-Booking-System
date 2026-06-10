package com.project.platform.service;

import com.project.platform.vo.TopUpOrderVO;

import java.math.BigDecimal;

public interface TopUpOrderService {
    TopUpOrderVO createOrder(Integer userId, BigDecimal amount);

    TopUpOrderVO queryOrder(String orderNo, Integer userId);

    void confirmMockPayment(String orderNo);
}
