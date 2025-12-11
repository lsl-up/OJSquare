package com.lsl.lslquestionservice.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class QuestionCacheManager {

    private TopK hotKeyDetector;

    private Cache<String, Object> localCache;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Bean //单例保证
    public TopK getHotKeyDetector() {
        hotKeyDetector = new HeavyKeeper(
                // 监控 Top 100 Key
                100,
                // 哈希表宽度
                100000,
                // 哈希表深度
                5,
                // 衰减系数
                0.92,
                // 最小出现 10 次才记录
                10
        );
        return hotKeyDetector;
    }

    @Bean
    public Cache<String, Object> localCache() {
        return localCache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build();
    }

    /**
     * 获取本地缓存
     * @param id
     * @return
     */
    public Object getLocalCache(Long id) {
        String questionId = String.valueOf(id);
        // 1. 记录访问（计数 +1）
        AddResult addResult = hotKeyDetector.add(questionId, 1);

        // 2. 不是hotkey不需要查询本地缓存
        if (!addResult.isHotKey()) {
            return null;
        }

        // 2. 查本地缓存
        Object value = localCache.getIfPresent(questionId);
        if (value != null) {
            log.info("本地缓存获取到数据 {} = {}", id, value);
        }

        return value;
    }

    /**
     * 设置本地缓存
     * @param id
     * @param questionVo
     */
    public void setLocalCache(Long id, Object questionVo) {
        String questionId = String.valueOf(id);
        localCache.put(questionId, questionVo);
    }

}
