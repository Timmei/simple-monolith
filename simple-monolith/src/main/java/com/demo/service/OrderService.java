package com.demo.service;

import com.demo.entity.Order;

public interface OrderService {

    /**
     * 创建订单
     */
    Order createOrder(Long userId, Long goodsId);

    /**
     * 根据id查订单
     */
    Order getById(Long orderId);

    /**
     * 更新订单payNo（去支付的时候绑定支付单）
     */
    void bindPayNo(Long orderId, String payNo);

    /**
     * 订单支付成功
     */
    void paySuccess(Long orderId, String payNo);
}
