package com.demo.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // GenericJackson2JsonRedisSerializer 默认用裸 ObjectMapper，不认识 LocalDateTime
        // 必须注册 JavaTimeModule，否则 Product 的 createTime/updateTime 序列化会抛异常
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        // 时间写成 ISO 字符串（如 2026-12-02T15:22:40），而不是可读性差的时间戳数组
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 缓存里多出字段时不让反序列化失败，避免旧缓存把接口打挂
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        // 【关键】GenericJackson2JsonRedisSerializer 不会自动开启 DefaultTyping，
        // 不写 @class 的话读回来只能是 LinkedHashMap，instanceof 判断失败会导致缓存永远不命中。
        // 白名单必须包含实体里用到的 JDK 类型：BigDecimal 会被写成 ["java.math.BigDecimal", ...]，
        // 漏掉 java.math 会直接抛 InvalidTypeIdException，缓存同样永远不命中。
        BasicPolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.demo.")
                .allowIfSubType("java.math.")
                .allowIfSubType("java.util.")
                .allowIfSubType("java.time.")
                .build();
        mapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);

        StringRedisSerializer keySer = new StringRedisSerializer();
        // 该类自己会检测 mapper 是否开启了 DefaultTyping，开启后才会写入/读取 @class
        GenericJackson2JsonRedisSerializer valueSer = new GenericJackson2JsonRedisSerializer(mapper);

        template.setKeySerializer(keySer);
        template.setValueSerializer(valueSer);
        template.setHashKeySerializer(keySer);
        template.setHashValueSerializer(valueSer);
        template.afterPropertiesSet();
        return template;
    }
}
