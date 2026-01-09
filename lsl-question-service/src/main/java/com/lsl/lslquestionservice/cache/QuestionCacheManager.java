package com.lsl.lslquestionservice.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.gson.Gson;
import com.lsl.lslquestionservice.service.QuestionService;
import com.lsl.model.dto.question.QuestionInfoDTO;
import com.lsl.model.entity.Question;
import com.lsl.model.vo.QuestionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.lsl.lslquestionservice.cache.QuestionCacheConstants.*;

@Slf4j
@Component
public class QuestionCacheManager {

    private TopK hotKeyDetector;

    private Cache<String, Object> localCache;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private final static Gson GSON = new Gson();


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

    /**
     * 更新本地缓存的热数据
     * @param id
     * @param field
     * @param value
     */
    public void updateLocalCacheFiled(Long id, String field, Integer value) {
        String questionId = String.valueOf(id);
        QuestionVO cache = (QuestionVO)localCache.getIfPresent(questionId);
        if (cache != null) {
            switch (field) {
                case FIELD_FAVOUR_NUM: cache.setFavourNum(value); break;
                case FIELD_SUBMIT_NUM: cache.setSubmitNum(value); break;
                case FIELD_ACCEPTED_NUM: cache.setAcceptedNum(value); break;
                case FIELD_THUMB_NUM: cache.setThumbNum(value); break;
            }
        }
    }

    /**
     * 判断是否是hotkey并增加计数
     * @param id
     * @return
     */
    public boolean isHotkey(Long id) {
        String questionId = String.valueOf(id);
        AddResult addResult = hotKeyDetector.add(questionId, 1);
        return addResult.isHotKey();
    }

    /**
     * 删除本地缓存
     * @param id
     */
    public void delLocalCache(Long id) {
        String questionId = String.valueOf(id);
        localCache.invalidate(questionId);
    }

    // ==================== Redis Hash 缓存操作 ====================

    /**
     * 从Redis中获取完整QuestionVO数据 合并冷热数据 --- 一个key存一个QuestionVO
     * @param id
     * @return
     */
    public QuestionVO getFromRedis(Long id) {
        String key = getQuestionKey(id);
        Object nullCheck = redisTemplate.opsForHash().get(key, FIELD_INFO);
        if (NULL_VALUE.equals(nullCheck)) {
            log.debug("Redis命中空值标记：{}", id);
            return null;
        }
        // 获取所以字段
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        if (entries == null || entries.isEmpty()) {
            return null;
        }
        // 处理静态数据，转换为questionVO
        Object infoJson = entries.get(FIELD_INFO);
        QuestionInfoDTO questionInfoDTO = GSON.fromJson(infoJson.toString(), QuestionInfoDTO.class);
        QuestionVO vo = questionInfoDTO.toVO();
        // 填充热数据 TODO 需要Integer做安全转换
        vo.setAcceptedNum(Integer.valueOf(entries.get(FIELD_ACCEPTED_NUM).toString()));
        vo.setFavourNum(Integer.valueOf(entries.get(FIELD_FAVOUR_NUM).toString()));
        vo.setSubmitNum(Integer.valueOf(entries.get(FIELD_SUBMIT_NUM).toString()));
        vo.setThumbNum(Integer.valueOf(entries.get(FIELD_THUMB_NUM).toString()));

        return vo;
    }

    /**
     * 将questionVO对象分离存入Redis
     * @param questionVO
     * @return
     */
    public void saveToRedis(QuestionVO questionVO) {
        Long id = questionVO.getId();
        String key = getQuestionKey(id);
        Map<String, Object> hashMap = new HashMap<>();
        QuestionInfoDTO questionInfoDTO = QuestionInfoDTO.fromVO(questionVO);
        Integer acceptedNum = questionVO.getAcceptedNum();
        Integer favourNum = questionVO.getFavourNum();
        Integer submitNum = questionVO.getSubmitNum();
        Integer thumbNum = questionVO.getThumbNum();

        hashMap.put(FIELD_INFO, GSON.toJson(questionInfoDTO));
        hashMap.put(FIELD_ACCEPTED_NUM, acceptedNum);
        hashMap.put(FIELD_FAVOUR_NUM, favourNum);
        hashMap.put(FIELD_SUBMIT_NUM, submitNum);
        hashMap.put(FIELD_THUMB_NUM, thumbNum);
        redisTemplate.opsForHash().putAll(key, hashMap);
    }

    /**
     * 缓存空对象
     * @param id
     */
    public void saveNullToRedis(Long id) {
        String key = getQuestionKey(id);
        redisTemplate.opsForHash().put(key, FIELD_INFO, NULL_VALUE);
        redisTemplate.expire(key, NULL_CACHE_TTL_MINUTES, TimeUnit.MINUTES);
        log.debug("缓存空值: {}", id);
    }

    /**
     * 删除缓存
     * @param id
     */
    public void deleteFromRedis(Long id) {
        redisTemplate.delete(getQuestionKey(id));
    }

    /**
     * 原子增加点赞数
     * @param id
     * @param num
     * @return
     */
    public Long incrementThumbNum(Long id,int num) {
        String key = getQuestionKey(id);
        Long increment = redisTemplate.opsForHash().increment(key, FIELD_THUMB_NUM, num);
        // 同时更新本地缓存
        delLocalCache(id);

        return increment;
    }

    /**
     * 批量获取多个题目的统计数据（使用 Pipeline 优化）
     * @param ids 题目 ID 列表
     * @return Map<题目ID, Map<字段名, 值>>
     */
    public Map<Long, Map<String, Integer>> batchGetStats(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, Map<String, Integer>> result = new HashMap<>();
        
        // 使用 Pipeline 批量获取
        List<Object> pipelineResults = redisTemplate.executePipelined(
            (org.springframework.data.redis.core.RedisCallback<Object>) connection -> {
                for (Long id : ids) {
                    byte[] key = (QUESTION_KEY_PREFIX + id).getBytes(StandardCharsets.UTF_8);
                    connection.hMGet(key, 
                        FIELD_THUMB_NUM.getBytes(StandardCharsets.UTF_8),
                        FIELD_FAVOUR_NUM.getBytes(StandardCharsets.UTF_8),
                        FIELD_SUBMIT_NUM.getBytes(StandardCharsets.UTF_8),
                        FIELD_ACCEPTED_NUM.getBytes(StandardCharsets.UTF_8)
                    );
                }
                return null;
            }
        );

        // 解析 Pipeline 结果
        for (int i = 0; i < ids.size() && i < pipelineResults.size(); i++) {
            Long id = ids.get(i);
            Object obj = pipelineResults.get(i);
            if (obj instanceof List) {
                List<?> values = (List<?>) obj;
                if (values.size() >= 4) {
                    Map<String, Integer> stats = new java.util.HashMap<>();
                    stats.put(FIELD_THUMB_NUM, parseIntSafe(values.get(0)));
                    stats.put(FIELD_FAVOUR_NUM, parseIntSafe(values.get(1)));
                    stats.put(FIELD_SUBMIT_NUM, parseIntSafe(values.get(2)));
                    stats.put(FIELD_ACCEPTED_NUM, parseIntSafe(values.get(3)));
                    result.put(id, stats);
                }
            }
        }
        return result;
    }

    /**
     * 安全解析整数
     */
    private Integer parseIntSafe(Object obj) {
        if (obj == null) {
            return 0;
        }
        try {
            return Integer.valueOf(obj.toString());
        } catch (Exception e) {
            return 0;
        }
    }
}
