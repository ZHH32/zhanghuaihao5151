package com.campusmeal.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存工具：缓存未命中查库后写入（带过期时间），
 * 数据变更后删除受影响的 key（支持按前缀通配删除）。
 */
@Component
public class RedisUtil {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /** 保存数据并设置过期时间（秒），过期兜底防止脏数据长期留存 */
    public void set(String key, Object value, long timeoutSeconds) {
        redisTemplate.opsForValue().set(key, value, timeoutSeconds, TimeUnit.SECONDS);
    }

    /** 根据 key 读取，key 不存在或已过期时返回 null */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /** 删除指定缓存，数据发生修改时调用 */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /** 按通配符删除缓存，如 campusmeal:product:list:* */
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
