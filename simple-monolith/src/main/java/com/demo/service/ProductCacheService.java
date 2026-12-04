package com.demo.service;

import com.demo.dto.ProductCacheDTO;
import com.demo.entity.Product;
import com.demo.mapper.ProductMapper;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 商品缓存读写。
 * 独立成一个 Bean，是为了让 {@code @Async} 的刷新方法被外部调用，
 * 否则同类内自调用不走代理，异步注解会失效。
 */
@Component
public class ProductCacheService {

    public static final String KEY_PREFIX = "product:info:";
    public static final String LOCK_PREFIX = "lock:product:info:";
    // 逻辑过期时长：30分钟
    public static final long LOGIC_EXPIRE = 30 * 60 * 1000L;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public static String cacheKey(Long id) {
        return KEY_PREFIX + id;
    }

    public static String lockKey(Long id) {
        return LOCK_PREFIX + id;
    }

    /**
     * 查库并回写缓存，返回最新数据（查不到返回 null）
     */
    public Product loadAndSaveCache(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            return null;
        }
        ProductCacheDTO dto = new ProductCacheDTO();
        dto.setData(product);
        dto.setExpireTs(System.currentTimeMillis() + LOGIC_EXPIRE);
        redisTemplate.opsForValue().set(cacheKey(id), dto);
        return product;
    }

    /**
     * 逻辑过期后的异步重建缓存，重建完成后释放锁
     */
    @Async
    public void asyncRefreshCache(Long id) {
        try {
            loadAndSaveCache(id);
        } finally {
            redisTemplate.delete(lockKey(id));
        }
    }

    /**
     * 尝试获取重建锁，成功返回 true
     */
    public boolean tryLock(Long id) {
        Boolean ok = redisTemplate.opsForValue()
                .setIfAbsent(lockKey(id), "1", 10, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(ok);
    }

    public void deleteCache(Long id) {
        redisTemplate.delete(cacheKey(id));
    }
}
