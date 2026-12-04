package com.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.demo.config.WebSocketPushEndpoint;
import com.demo.entity.Order;
import com.demo.entity.Payment;
import com.demo.mapper.PaymentMapper;
import com.demo.service.OrderService;
import com.demo.service.PayService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PayServiceImpl implements PayService {

    @Resource
    private PaymentMapper paymentMapper;
    @Resource
    private OrderService orderService;

    @Override
    @Transactional
    public String createPayOrder(Long orderId) {
        // 1. 查询订单，校验必须是待支付
        Order order = orderService.getById(orderId);
        if(order == null){
            throw new RuntimeException("订单不存在");
        }
        if(!order.getStatus().equals(0)){
            throw new RuntimeException("订单状态不是待支付，不能发起支付");
        }

        // 简单生成payNo，你也可以换成雪花ID
        String payNo = "PAY-" + UUID.randomUUID().toString().replace("-","");

        Payment payment = new Payment();
        payment.setPayNo(payNo);
        payment.setOrderId(orderId);
        payment.setUserId(order.getUserId());
        payment.setAmount(order.getPrice());
        payment.setStatus(0);
        paymentMapper.insert(payment);

        // 回写订单的payNo，绑定关系
        orderService.bindPayNo(orderId, payNo);
        return payNo;
    }

    @Override
    public Payment getByPayNo(String payNo) {
        LambdaQueryWrapper<Payment> w = new LambdaQueryWrapper<>();
        w.eq(Payment::getPayNo, payNo);
        return paymentMapper.selectOne(w);
    }

    @Override
    @Transactional
    public boolean mockPaySuccess(String payNo) {
        Payment payment = getByPayNo(payNo);
        if(payment == null || !payment.getStatus().equals(0)){
            return false;
        }
        handlePaySuccess(payNo, "MOCK_TRADE_"+payNo);
        return true;
    }

    @Override
    @Transactional
    public void handlePaySuccess(String payNo, String tradeNo) {
        Payment payment = getByPayNo(payNo);
        if(payment == null) return;

        // 更新支付单
        LambdaUpdateWrapper<Payment> pw = new LambdaUpdateWrapper<>();
        pw.eq(Payment::getPayNo, payNo)
                .set(Payment::getStatus, 1)
                .set(Payment::getTradeNo, tradeNo)
                .set(Payment::getSuccessTime, LocalDateTime.now());
        paymentMapper.update(null, pw);

        // 更新订单为已支付
        orderService.paySuccess(payment.getOrderId(), payNo);

        // ========== 新增：推送支付成功消息给该用户 ==========
        String pushJson = String.format("""
        {"type":"PAY_SUCCESS","payNo":"%s","orderId":%d,"msg":"支付成功"}
        """, payNo, payment.getOrderId());
        WebSocketPushEndpoint.sendToUser(payment.getUserId(), pushJson);
    }

    // 真实支付宝分支，现在mock模式不会走到这里，后面再实现
    @Override
    public String alipayPreCreate(String payNo) {
        return null;
    }
    @Override
    public void alipayQueryAndHandle(Payment payment) {
    }
}
