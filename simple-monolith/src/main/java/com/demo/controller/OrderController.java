package com.demo.controller;

import com.demo.entity.Order;
import com.demo.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    /**
     * 创建订单（简单版，直接下单，这里先不做Redis秒杀库存，后面再加）
     * POST /api/order/create
     * body: {"userId":1,"goodsId":1}
     */
    @PostMapping("/create")
    public Map<String,Object> create(@RequestBody Map<String,Object> req){
        Long userId = Long.valueOf(req.get("userId").toString());
        Long goodsId = Long.valueOf(req.get("goodsId").toString());
        Order order = orderService.createOrder(userId, goodsId);

        Map<String,Object> res = new HashMap<>();
        res.put("code",200);
        res.put("orderId", order.getId());
        res.put("orderNo", order.getOrderNo());
        res.put("status", order.getStatus());
        res.put("expireTime", order.getExpireTime());
        return res;
    }
}
