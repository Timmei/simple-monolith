package com.demo.controller;

import com.demo.entity.Product;
import com.demo.service.ProductService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Resource
    private ProductService productService;

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id){
        return productService.getProductById(id);
    }

    @PutMapping
    public boolean update(@RequestBody Product product){
        return productService.updateProduct(product);
    }
}
