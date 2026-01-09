package com.lsl.lslquestionservice.job;

import com.lsl.lslquestionservice.mapper.QuestionMapper;

import com.lsl.model.dto.question.QuestionStatsUpdateDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static com.lsl.lslquestionservice.cache.QuestionCacheConstants.*;

@Slf4j
@Component
public class QuestionStats2DBSyncJob {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private QuestionMapper questionMapper;

    @Value("${question.stats.sync.enabled:true}")
    private boolean syncEnabled;

    /**
     * 每 5 分钟执行一次
     */
    @Scheduled(cron = "0 */30 * * * ?") // 每30分钟（原为每5分钟）
    public void syncToDatabase() {
        if (!syncEnabled) {
            return;
        }

        try {
            // 1. 获取 Redis 中所有题目 Key
            Set<String> keys = redisTemplate.keys(QUESTION_KEY_PREFIX + "*");
            if (keys == null || keys.isEmpty()) {
                return;
            }

            List<QuestionStatsUpdateDTO> batchList = new ArrayList<>();

            for (String key : keys) {
                Long questionId = parseIdFromKey(key);
                if (questionId == null) {
                    continue;
                }
                Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
                if (entries == null || entries.isEmpty()) {
                    continue;
                }

                Object infoVal = entries.get(FIELD_INFO);
                if (infoVal == null || NULL_VALUE.equals(infoVal)) {
                    // 空值标记或未初始化，不同步
                    continue;
                }

                QuestionStatsUpdateDTO dto = new QuestionStatsUpdateDTO();
                dto.setId(questionId);
                dto.setSubmitNum(parseInt(entries.get(FIELD_SUBMIT_NUM)));
                dto.setAcceptedNum(parseInt(entries.get(FIELD_ACCEPTED_NUM)));
                dto.setThumbNum(parseInt(entries.get(FIELD_THUMB_NUM)));
                dto.setFavourNum(parseInt(entries.get(FIELD_FAVOUR_NUM)));

                batchList.add(dto); // 收集要更新的题目
            }

            if (batchList.isEmpty()) {
                return;
            }

            // 2. 调用 Mapper 批量更新
            int updated = questionMapper.batchUpdateStats(batchList);
            log.info("同步题目统计到 MySQL，题目数={}，受影响行数={}", batchList.size(), updated);
        } catch (Exception e) {
            log.error("同步题目统计到 MySQL 失败", e);
        }
    }

    private Long parseIdFromKey(String key) {
        try {
            String idStr = key.substring(QUESTION_KEY_PREFIX.length());
            return Long.valueOf(idStr);
        } catch (Exception e) {
            log.warn("解析题目 Key 失败: {}", key, e);
            return null;
        }
    }

    private Integer parseInt(Object obj) {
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