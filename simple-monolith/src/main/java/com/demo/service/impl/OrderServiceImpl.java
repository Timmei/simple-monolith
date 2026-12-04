package com.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.demo.entity.Product;
import com.demo.entity.Order;
import com.demo.mapper.ProductMapper;
import com.demo.mapper.OrderMapper;
import com.demo.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrderServiceImpl implements OrderService {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private ProductMapper productMapper;

    @Override
    public Order createOrder(Long userId, Long goodsId) {
        Product product = productMapper.selectById(goodsId);
        if(product == null){
            throw new RuntimeException("商品不存在");
        }
        Order order = new Order();
        order.setUserId(userId);
        order.setGoodsId(goodsId);
        order.setGoodsName(product.getProductName());
        order.setPrice(product.getPrice());
        order.setStatus(0);
        // 15分钟过期
        order.setExpireTime(LocalDateTime.now().plusMinutes(15));
        orderMapper.insert(order);
        // mybatis-plus ASSIGN_ID自动雪花id，直接拿id当orderNo简单演示
        order.setOrderNo(String.valueOf(order.getId()));
        // 更新orderNo回库（可选，也可以单独雪花工具生成orderNo，推荐后者）
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, order.getId()).set(Order::getOrderNo, order.getOrderNo());
        orderMapper.update(null, wrapper);
        return order;
    }

    @Override
    public Order getById(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    @Override
    public void bindPayNo(Long orderId, String payNo) {
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getPayNo, payNo);
        orderMapper.update(null, wrapper);
    }

    @Override
    public void paySuccess(Long orderId, String payNo) {
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getStatus, 1)
                .set(Order::getPayNo, payNo)
                .set(Order::getPayTime, LocalDateTime.now());
        orderMapper.update(null, wrapper);
    }
}
