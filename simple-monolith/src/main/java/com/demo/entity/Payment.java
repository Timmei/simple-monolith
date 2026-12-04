package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_payment")
public class Payment {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 支付单号，对外给mock/支付宝用 */
    private String payNo;
    private Long orderId;
    private Long userId;
    private BigDecimal amount;

    /** 0待支付 1支付成功 4已关闭 */
    private Integer status;

    /** 第三方交易号，mock就是MOCK_xxx */
    private String tradeNo;
    private LocalDateTime createTime;
    private LocalDateTime successTime;
}
