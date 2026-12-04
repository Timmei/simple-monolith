package com.demo.dto;

import com.demo.entity.Product;
import lombok.Data;

@Data
public class ProductCacheDTO {
    private Product data;
    // 逻辑过期时间 毫秒
    private Long expireTs;
}
