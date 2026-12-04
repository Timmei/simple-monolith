package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String productName;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private String imgUrl; // 商品图 https链接
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
