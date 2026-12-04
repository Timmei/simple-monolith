package com.demo.controller;

import com.demo.entity.Payment;
import com.demo.service.PayService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pay")
public class PayController {

    @Resource
    private PayService payService;

    @Value("${pay.mock:true}")
    private boolean mockPay;

    @PostMapping("/create")
    public Map<String,Object> create(@RequestBody Map<String,Object> req){
        Long orderId = Long.valueOf(req.get("orderId").toString());
        String payNo = payService.createPayOrder(orderId);

        Map<String,Object> res = new HashMap<>();
        if(mockPay){
            String qrCodeUrl = "mock-pay://local-pay/" + payNo;
            res.put("payNo", payNo);
            res.put("qrCodeUrl", qrCodeUrl);
        }else{
            String qrCodeUrl = payService.alipayPreCreate(payNo);
            res.put("payNo", payNo);
            res.put("qrCodeUrl", qrCodeUrl);
        }
        return res;
    }

    @GetMapping("/query")
    public Map<String,Object> query(String payNo){
        Payment payment = payService.getByPayNo(payNo);
        Map<String,Object> res = new HashMap<>();
        if(payment == null){
            res.put("status", -1);
            res.put("msg","支付单不存在");
            return res;
        }
        if(!mockPay && payment.getStatus() == 0){
            payService.alipayQueryAndHandle(payment);
        }
        res.put("payNo", payment.getPayNo());
        res.put("status", payment.getStatus());
        res.put("orderId", payment.getOrderId());
        return res;
    }

    @PostMapping("/mock-success")
    public String mockSuccess(@RequestBody Map<String,Object> req){
        if(!mockPay){
            return "当前不是mock模式";
        }
        String payNo = req.get("payNo").toString();
        boolean ok = payService.mockPaySuccess(payNo);
        return ok ? "success" : "fail";
    }

    @PostMapping("/mock-notify")
    public String mockNotify(@RequestBody Map<String,Object> req){
        if(!mockPay){
            return "当前不是mock模式";
        }
        String payNo = req.get("payNo").toString();
        payService.handlePaySuccess(payNo, "MOCK_TRADE_"+payNo);
        return "success";
    }

    @PostMapping("/notify/alipay")
    public String alipayNotify(){
        if(mockPay){
            return "mock模式，忽略支付宝回调";
        }
        return "success";
    }
}
