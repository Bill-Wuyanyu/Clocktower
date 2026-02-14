package com.kaoqin.jssdk.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/**
 * 【请在此写上此类功能描述文字】
 *
 * @author wuyanyu
 * @date 2025-10-17 13:48
 */
@Component
public class SimpleCacheManager {

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private static class CacheEntry {
        private final Object value;
        private final long expiryTime;

        public CacheEntry(Object value, long ttl) {
            this.value = value;
            this.expiryTime = System.currentTimeMillis() + ttl;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }

        public Object getValue() {
            return value;
        }
    }

    /**
     * 存入缓存
     * @param key 键
     * @param value 值
     * @param ttl 存活时间(毫秒)
     */
    public void put(String key, Object value, long ttl) {
        cache.put(key, new CacheEntry(value, ttl));
    }

    /**
     * 获取缓存
     * @param key 键
     * @return 值，如果不存在或已过期返回null
     */
    public Object get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }

        if (entry.isExpired()) {
            cache.remove(key);
            return null;
        }

        return entry.getValue();
    }

    /**
     * 删除缓存
     * @param key 键
     */
    public void remove(String key) {
        cache.remove(key);
    }

    /**
     * 清理过期缓存
     */
    public void cleanup() {
        cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    /**
     * 获取缓存大小
     */
    public int size() {
        return cache.size();
    }
}
