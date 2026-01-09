-- ====================================================
-- LSL-OJSquare 编程圈子功能 - 数据库设计
-- ====================================================
-- 作者：LSL
-- 日期：2024-12-03
-- 说明：本脚本包含题解、讨论、评论、点赞、收藏等核心表
-- ====================================================

-- ====================================================
-- 1. 题解表 (solution)
-- ====================================================
-- 注意：使用驼峰命名以保持与现有 question、user 表的一致性
CREATE TABLE IF NOT EXISTS `solution` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `questionId` BIGINT NOT NULL COMMENT '关联题目 ID',
    `userId` BIGINT NOT NULL COMMENT '作者用户 ID',
    `title` VARCHAR(255) NOT NULL COMMENT '题解标题',
    `content` TEXT NOT NULL COMMENT '题解内容（Markdown 格式）',
    `language` VARCHAR(50) DEFAULT NULL COMMENT '编程语言（Java/Python/C++等）',
    `code` TEXT DEFAULT NULL COMMENT '代码示例',
    `timeComplexity` VARCHAR(100) DEFAULT NULL COMMENT '时间复杂度（如 O(n)）',
    `spaceComplexity` VARCHAR(100) DEFAULT NULL COMMENT '空间复杂度（如 O(1)）',
    `viewCount` INT DEFAULT 0 COMMENT '浏览量',
    `likeCount` INT DEFAULT 0 COMMENT '点赞数',
    `collectCount` INT DEFAULT 0 COMMENT '收藏数',
    `commentCount` INT DEFAULT 0 COMMENT '评论数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已隐藏',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `isDelete` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_questionId` (`questionId`),
    INDEX `idx_userId` (`userId`),
    INDEX `idx_createTime` (`createTime`),
    INDEX `idx_likeCount` (`likeCount`),
    INDEX `idx_status` (`status`, `isDelete`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题解表';

-- ====================================================
-- 2. 讨论表 (discussion)
-- ====================================================
CREATE TABLE IF NOT EXISTS `discussion` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `questionId` BIGINT DEFAULT NULL COMMENT '关联题目 ID（可以是全站讨论，此时为NULL）',
    `userId` BIGINT NOT NULL COMMENT '发起人用户 ID',
    `title` VARCHAR(255) NOT NULL COMMENT '讨论标题',
    `content` TEXT NOT NULL COMMENT '讨论内容',
    `type` TINYINT DEFAULT 1 COMMENT '讨论类型：1-提问 2-分享 3-求助 4-其他',
    `replyCount` INT DEFAULT 0 COMMENT '回复数',
    `viewCount` INT DEFAULT 0 COMMENT '浏览量',
    `likeCount` INT DEFAULT 0 COMMENT '点赞数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已隐藏',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `isDelete` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_questionId` (`questionId`),
    INDEX `idx_userId` (`userId`),
    INDEX `idx_createTime` (`createTime`),
    INDEX `idx_type` (`type`),
    INDEX `idx_status` (`status`, `isDelete`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='讨论表';

-- ====================================================
-- 3. 评论表 (comment)
-- ====================================================
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `targetType` VARCHAR(20) NOT NULL COMMENT '目标类型：solution-题解 discussion-讨论 comment-评论',
    `targetId` BIGINT NOT NULL COMMENT '目标 ID',
    `userId` BIGINT NOT NULL COMMENT '评论者用户 ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `parentId` BIGINT DEFAULT NULL COMMENT '父评论 ID（用于回复评论）',
    `rootId` BIGINT DEFAULT NULL COMMENT '根评论 ID（用于查询整条评论链）',
    `replyToUserId` BIGINT DEFAULT NULL COMMENT '回复给谁（用户 ID）',
    `likeCount` INT DEFAULT 0 COMMENT '点赞数',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `isDelete` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_target` (`targetType`, `targetId`),
    INDEX `idx_userId` (`userId`),
    INDEX `idx_rootId` (`rootId`),
    INDEX `idx_parentId` (`parentId`),
    INDEX `idx_createTime` (`createTime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- ====================================================
-- 4. 点赞表 (thumbs_up)
-- ====================================================
CREATE TABLE IF NOT EXISTS `thumbs_up` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `userId` BIGINT NOT NULL COMMENT '用户 ID',
    `targetType` VARCHAR(20) NOT NULL COMMENT '目标类型：solution-题解 discussion-讨论 comment-评论',
    `targetId` BIGINT NOT NULL COMMENT '目标 ID',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`userId`, `targetType`, `targetId`),
    INDEX `idx_target` (`targetType`, `targetId`),
    INDEX `idx_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- ====================================================
-- 5. 收藏表 (favorite)
-- ====================================================
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `userId` BIGINT NOT NULL COMMENT '用户 ID',
    `targetType` VARCHAR(20) NOT NULL COMMENT '目标类型：solution-题解 discussion-讨论',
    `targetId` BIGINT NOT NULL COMMENT '目标 ID',
    `folderId` BIGINT DEFAULT NULL COMMENT '收藏夹 ID（可选，用于分类）',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_target` (`userId`, `targetType`, `targetId`),
    INDEX `idx_target` (`targetType`, `targetId`),
    INDEX `idx_userId` (`userId`),
    INDEX `idx_folderId` (`folderId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ====================================================
-- 6. 收藏夹表 (favorite_folder) - 可选
-- ====================================================
CREATE TABLE IF NOT EXISTS `favorite_folder` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `userId` BIGINT NOT NULL COMMENT '用户 ID',
    `name` VARCHAR(100) NOT NULL COMMENT '收藏夹名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '收藏夹描述',
    `itemCount` INT DEFAULT 0 COMMENT '收藏项数量',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `isDelete` TINYINT DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    INDEX `idx_userId` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏夹表';

-- ====================================================
-- 7. 消息通知表 (notification) - 可选
-- ====================================================
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `userId` BIGINT NOT NULL COMMENT '接收通知的用户 ID',
    `fromUserId` BIGINT DEFAULT NULL COMMENT '触发通知的用户 ID',
    `type` VARCHAR(20) NOT NULL COMMENT '通知类型：like-点赞 comment-评论 reply-回复 system-系统通知',
    `targetType` VARCHAR(20) DEFAULT NULL COMMENT '目标类型',
    `targetId` BIGINT DEFAULT NULL COMMENT '目标 ID',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '通知内容',
    `isRead` TINYINT DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    `createTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_read` (`userId`, `isRead`),
    INDEX `idx_createTime` (`createTime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- ====================================================
-- 测试数据插入示例
-- ====================================================

-- 插入示例题解（假设已有题目 ID 为 1，用户 ID 为 1）
INSERT INTO `solution` (`questionId`, `userId`, `title`, `content`, `language`, `code`, `timeComplexity`, `spaceComplexity`, `status`)
VALUES 
(1, 1, '双指针法解决两数之和', '## 解题思路\n\n使用双指针可以在 O(n) 时间内解决此问题...\n\n## 代码实现\n\n```java\nclass Solution {\n    public int[] twoSum(int[] nums, int target) {\n        // 实现代码\n    }\n}\n```', 'Java', 'class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int complement = target - nums[i];\n            if (map.containsKey(complement)) {\n                return new int[] { map.get(complement), i };\n            }\n            map.put(nums[i], i);\n        }\n        throw new IllegalArgumentException("No solution");\n    }\n}', 'O(n)', 'O(n)', 1);

-- 插入示例讨论
INSERT INTO `discussion` (`questionId`, `userId`, `title`, `content`, `type`, `status`)
VALUES 
(1, 1, '这道题有没有更优的解法？', '我用暴力法做出来了，但时间复杂度是 O(n²)，有没有更好的方法？', 1, 1);

-- 插入示例评论
INSERT INTO `comment` (`targetType`, `targetId`, `userId`, `content`)
VALUES 
('solution', 1, 2, '这个解法太棒了！学到了！'),
('discussion', 1, 3, '可以用哈希表优化到 O(n)');

-- 插入示例点赞
INSERT INTO `thumbs_up` (`userId`, `targetType`, `targetId`)
VALUES 
(2, 'solution', 1),
(3, 'solution', 1);

-- 插入示例收藏
INSERT INTO `favorite` (`userId`, `targetType`, `targetId`)
VALUES 
(2, 'solution', 1);

-- ====================================================
-- 统计查询示例
-- ====================================================

-- 查询某道题目的题解数量
-- SELECT COUNT(*) FROM solution WHERE questionId = 1 AND status = 1 AND isDelete = 0;

-- 查询某个题解的点赞数
-- SELECT COUNT(*) FROM thumbs_up WHERE targetType = 'solution' AND targetId = 1;

-- 查询用户是否已点赞某个题解
-- SELECT COUNT(*) > 0 FROM thumbs_up WHERE userId = 1 AND targetType = 'solution' AND targetId = 1;

-- 查询某个题解的所有评论（包含用户信息）
-- SELECT c.*, u.userName, u.userAvatar 
-- FROM comment c 
-- LEFT JOIN user u ON c.userId = u.id 
-- WHERE c.targetType = 'solution' AND c.targetId = 1 AND c.isDelete = 0 
-- ORDER BY c.createTime DESC;

-- 查询热门题解（按点赞数排序）
-- SELECT * FROM solution WHERE status = 1 AND isDelete = 0 ORDER BY likeCount DESC LIMIT 10;

-- ====================================================
-- 性能优化建议
-- ====================================================
-- 1. 对于高并发点赞场景，可以考虑使用 Redis 缓存点赞状态
-- 2. 对于评论数、点赞数等计数字段，可以通过定时任务或消息队列异步更新
-- 3. 对于热门题解列表，可以使用 Redis 缓存，设置合理的过期时间
-- 4. 考虑对 content 字段使用全文索引（如 ElasticSearch）以支持内容搜索

-- ====================================================
-- 注意事项
-- ====================================================
-- 1. 在实际使用前，请根据 Question 和 User 表的 ID 类型调整外键设计
-- 2. 建议在应用层实现事务控制，确保数据一致性
-- 3. 点赞和收藏表的唯一索引可以防止重复操作
-- 4. 评论的多级回复建议限制在 2-3 层，避免查询复杂度过高

-- ====================================================
-- END
-- ====================================================
