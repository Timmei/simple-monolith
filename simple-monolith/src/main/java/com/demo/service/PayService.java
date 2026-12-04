package com.demo.service;

import com.demo.entity.Payment;

public interface PayService {

    /** 创建支付单 */
    String createPayOrder(Long orderId);

    Payment getByPayNo(String payNo);

    /** mock支付成功 */
    boolean mockPaySuccess(String payNo);

    /** 统一支付成功处理逻辑 */
    void handlePaySuccess(String payNo, String tradeNo);

    // 支付宝真实接口，mock=false再实现
    String alipayPreCreate(String payNo);
    void alipayQueryAndHandle(Payment payment);
}
