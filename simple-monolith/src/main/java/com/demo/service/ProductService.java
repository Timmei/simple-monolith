package com.demo.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.demo.dto.ProductCacheDTO;
import com.demo.entity.Product;
import com.demo.mapper.ProductMapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Service;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {
    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    @Resource
    private ProductCacheService productCacheService;

    public Product getProductById(Long id){
        // 不能用强转：缓存格式不对 / 被人手工写入时会抛 ClassCastException，直接把接口打挂
        Object cached;
        try {
            cached = redisTemplate.opsForValue().get(ProductCacheService.cacheKey(id));
        } catch (SerializationException e) {
            // 旧格式或损坏的缓存（例如缺少 @class），删掉后回源重建，自愈
            productCacheService.deleteCache(id);
            cached = null;
        }
        if(!(cached instanceof ProductCacheDTO cache) || cache.getData() == null){
            // 缓存不存在，查库写入
            return productCacheService.loadAndSaveCache(id);
        }
        // 缓存存在，判断逻辑过期
        long now = System.currentTimeMillis();
        if(cache.getExpireTs() == null || cache.getExpireTs() < now){
            // 过期，尝试加锁后异步重建，当前请求仍返回旧数据
            if(productCacheService.tryLock(id)){
                productCacheService.asyncRefreshCache(id);
            }
        }
        return cache.getData();
    }

    // 修改商品后，删除缓存
    public boolean updateProduct(Product product){
        boolean ok = this.updateById(product);
        if(ok){
            productCacheService.deleteCache(product.getId());
        }
        return ok;
    }
}
