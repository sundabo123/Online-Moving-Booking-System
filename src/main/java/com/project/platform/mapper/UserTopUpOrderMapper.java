package com.project.platform.mapper;

import com.project.platform.entity.UserTopUpOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

public interface UserTopUpOrderMapper {
    int insert(UserTopUpOrder entity);

    @Select("SELECT * FROM user_top_up_order WHERE order_no = #{orderNo}")
    UserTopUpOrder selectByOrderNo(String orderNo);

    int updateById(UserTopUpOrder entity);

    int markPaid(@Param("orderNo") String orderNo,
                 @Param("providerTradeNo") String providerTradeNo,
                 @Param("paidTime") LocalDateTime paidTime);
}
