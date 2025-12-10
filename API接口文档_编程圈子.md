# 编程圈子功能 - API 接口文档

## 概述

本文档定义了编程圈子功能的所有后端 API 接口，包括题解、讨论、评论、点赞、收藏等模块。

**基础信息：**
- 服务名：lsl-community-service
- 服务端口：8040
- 上下文路径：/api/community
- 网关地址：http://localhost:8101/api/community

**通用规范：**
- 所有接口均返回统一格式：`{ code, data, message }`
- 需要登录的接口需在 Header 中携带 Session Cookie
- 分页参数：`current`（当前页，默认1）、`pageSize`（每页大小，默认10）
- 时间格式：`yyyy-MM-dd HH:mm:ss`

---

## 一、题解相关接口

### 1.1 发布题解

**接口地址：** `POST /api/community/solution/add`

**请求参数：**
```json
{
  "questionId": 1,
  "title": "双指针法解决两数之和",
  "content": "## 解题思路\n\n使用双指针...",
  "language": "Java",
  "code": "class Solution { ... }",
  "timeComplexity": "O(n)",
  "spaceComplexity": "O(n)",
  "status": 1
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| questionId | Long | 是 | 题目 ID |
| title | String | 是 | 题解标题，最大255字符 |
| content | String | 是 | 题解内容（Markdown） |
| language | String | 否 | 编程语言 |
| code | String | 否 | 代码示例 |
| timeComplexity | String | 否 | 时间复杂度 |
| spaceComplexity | String | 否 | 空间复杂度 |
| status | Integer | 否 | 状态：0-草稿 1-发布（默认1） |

**响应示例：**
```json
{
  "code": 0,
  "data": 1234567890,
  "message": "发布成功"
}
```

**权限要求：** 需要登录

---

### 1.2 更新题解

**接口地址：** `PUT /api/community/solution/update`

**请求参数：**
```json
{
  "id": 1234567890,
  "title": "优化后的双指针法",
  "content": "...",
  "language": "Java",
  "code": "...",
  "timeComplexity": "O(n)",
  "spaceComplexity": "O(1)",
  "status": 1
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 题解 ID |
| 其他字段 | - | 否 | 同"发布题解"接口 |

**响应示例：**
```json
{
  "code": 0,
  "data": true,
  "message": "更新成功"
}
```

**权限要求：** 需要登录，且只能修改自己的题解

---

### 1.3 删除题解

**接口地址：** `DELETE /api/community/solution/delete`

**请求参数：**
```json
{
  "id": 1234567890
}
```

**响应示例：**
```json
{
  "code": 0,
  "data": true,
  "message": "删除成功"
}
```

**权限要求：** 需要登录，且只能删除自己的题解（管理员可删除任何题解）

---

### 1.4 查看题解详情

**接口地址：** `GET /api/community/solution/{id}`

**路径参数：**
- `id`：题解 ID

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "id": 1234567890,
    "questionId": 1,
    "userId": 100,
    "title": "双指针法解决两数之和",
    "content": "...",
    "language": "Java",
    "code": "...",
    "timeComplexity": "O(n)",
    "spaceComplexity": "O(n)",
    "viewCount": 523,
    "likeCount": 45,
    "collectCount": 12,
    "commentCount": 8,
    "status": 1,
    "createTime": "2024-12-01 14:30:00",
    "updateTime": "2024-12-02 10:15:00",
    "author": {
      "id": 100,
      "userName": "算法爱好者",
      "userAvatar": "https://..."
    },
    "isLiked": false,
    "isCollected": false
  },
  "message": "success"
}
```

**权限要求：** 无（公开接口，但会更新浏览量）

**说明：**
- `isLiked`：当前用户是否已点赞（需登录）
- `isCollected`：当前用户是否已收藏（需登录）

---

### 1.5 题解列表（分页）

**接口地址：** `POST /api/community/solution/list`

**请求参数：**
```json
{
  "questionId": 1,
  "userId": null,
  "language": null,
  "sortField": "likeCount",
  "sortOrder": "descend",
  "current": 1,
  "pageSize": 10
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| questionId | Long | 否 | 题目 ID，查询某题目的题解 |
| userId | Long | 否 | 用户 ID，查询某用户的题解 |
| language | String | 否 | 编程语言筛选 |
| sortField | String | 否 | 排序字段：createTime/likeCount/collectCount（默认 createTime） |
| sortOrder | String | 否 | 排序方式：ascend/descend（默认 descend） |
| current | Integer | 否 | 当前页，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10，最大100 |

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "total": 45,
    "records": [
      {
        "id": 1234567890,
        "questionId": 1,
        "title": "双指针法解决两数之和",
        "language": "Java",
        "viewCount": 523,
        "likeCount": 45,
        "collectCount": 12,
        "commentCount": 8,
        "createTime": "2024-12-01 14:30:00",
        "author": {
          "id": 100,
          "userName": "算法爱好者",
          "userAvatar": "https://..."
        }
      }
    ]
  },
  "message": "success"
}
```

**权限要求：** 无

---

### 1.6 获取题目的题解数量

**接口地址：** `GET /api/community/solution/count/{questionId}`

**路径参数：**
- `questionId`：题目 ID

**响应示例：**
```json
{
  "code": 0,
  "data": 12,
  "message": "success"
}
```

**权限要求：** 无

---

## 二、讨论相关接口

### 2.1 发起讨论

**接口地址：** `POST /api/community/discussion/add`

**请求参数：**
```json
{
  "questionId": 1,
  "title": "这道题有没有更优的解法？",
  "content": "我用暴力法做出来了，但时间复杂度是 O(n²)...",
  "type": 1
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| questionId | Long | 否 | 题目 ID，可为空（全站讨论） |
| title | String | 是 | 讨论标题 |
| content | String | 是 | 讨论内容 |
| type | Integer | 否 | 讨论类型：1-提问 2-分享 3-求助 4-其他（默认1） |

**响应示例：**
```json
{
  "code": 0,
  "data": 9876543210,
  "message": "发起成功"
}
```

**权限要求：** 需要登录

---

### 2.2 查看讨论详情

**接口地址：** `GET /api/community/discussion/{id}`

**路径参数：**
- `id`：讨论 ID

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "id": 9876543210,
    "questionId": 1,
    "title": "这道题有没有更优的解法？",
    "content": "...",
    "type": 1,
    "replyCount": 5,
    "viewCount": 123,
    "likeCount": 8,
    "createTime": "2024-12-01 16:00:00",
    "author": {
      "id": 200,
      "userName": "编程新手",
      "userAvatar": "https://..."
    }
  },
  "message": "success"
}
```

**权限要求：** 无

---

### 2.3 讨论列表（分页）

**接口地址：** `POST /api/community/discussion/list`

**请求参数：**
```json
{
  "questionId": 1,
  "type": null,
  "sortField": "createTime",
  "sortOrder": "descend",
  "current": 1,
  "pageSize": 10
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| questionId | Long | 否 | 题目 ID，查询某题目的讨论 |
| type | Integer | 否 | 讨论类型筛选 |
| sortField | String | 否 | 排序字段：createTime/replyCount/viewCount |
| sortOrder | String | 否 | 排序方式：ascend/descend |
| current | Integer | 否 | 当前页 |
| pageSize | Integer | 否 | 每页大小 |

**响应示例：** 同题解列表结构

**权限要求：** 无

---

## 三、评论相关接口

### 3.1 发表评论

**接口地址：** `POST /api/community/comment/add`

**请求参数：**
```json
{
  "targetType": "solution",
  "targetId": 1234567890,
  "content": "这个解法太棒了！",
  "parentId": null,
  "replyToUserId": null
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetType | String | 是 | 目标类型：solution/discussion/comment |
| targetId | Long | 是 | 目标 ID |
| content | String | 是 | 评论内容，最大1000字符 |
| parentId | Long | 否 | 父评论 ID（用于回复评论） |
| replyToUserId | Long | 否 | 回复给谁（用户 ID） |

**响应示例：**
```json
{
  "code": 0,
  "data": 5555555555,
  "message": "评论成功"
}
```

**权限要求：** 需要登录

---

### 3.2 评论列表（树形结构）

**接口地址：** `POST /api/community/comment/list`

**请求参数：**
```json
{
  "targetType": "solution",
  "targetId": 1234567890,
  "current": 1,
  "pageSize": 10
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetType | String | 是 | 目标类型 |
| targetId | Long | 是 | 目标 ID |
| current | Integer | 否 | 当前页 |
| pageSize | Integer | 否 | 每页大小（只分页顶层评论） |

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "total": 8,
    "records": [
      {
        "id": 5555555555,
        "content": "这个解法太棒了！",
        "likeCount": 3,
        "createTime": "2024-12-01 17:00:00",
        "author": {
          "id": 300,
          "userName": "学习者",
          "userAvatar": "https://..."
        },
        "children": [
          {
            "id": 6666666666,
            "content": "确实很巧妙",
            "parentId": 5555555555,
            "replyToUser": {
              "id": 300,
              "userName": "学习者"
            },
            "likeCount": 1,
            "createTime": "2024-12-01 17:30:00",
            "author": {
              "id": 400,
              "userName": "路人甲"
            },
            "children": []
          }
        ]
      }
    ]
  },
  "message": "success"
}
```

**权限要求：** 无

**说明：**
- 返回树形结构，最多展示 2 层嵌套
- 超过 2 层的回复会平铺展示

---

### 3.3 删除评论

**接口地址：** `DELETE /api/community/comment/delete`

**请求参数：**
```json
{
  "id": 5555555555
}
```

**响应示例：**
```json
{
  "code": 0,
  "data": true,
  "message": "删除成功"
}
```

**权限要求：** 需要登录，且只能删除自己的评论（管理员可删除任何评论）

---

## 四、点赞相关接口

### 4.1 点赞/取消点赞

**接口地址：** `POST /api/community/like`

**请求参数：**
```json
{
  "targetType": "solution",
  "targetId": 1234567890
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetType | String | 是 | 目标类型：solution/discussion/comment |
| targetId | Long | 是 | 目标 ID |

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "isLiked": true,
    "likeCount": 46
  },
  "message": "点赞成功"
}
```

**权限要求：** 需要登录

**说明：**
- 首次调用为点赞，再次调用为取消点赞
- 返回当前点赞状态和最新点赞数

---

### 4.2 批量查询点赞状态

**接口地址：** `POST /api/community/like/batch`

**请求参数：**
```json
{
  "targetType": "solution",
  "targetIds": [1234567890, 1234567891, 1234567892]
}
```

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "1234567890": true,
    "1234567891": false,
    "1234567892": true
  },
  "message": "success"
}
```

**权限要求：** 需要登录

**说明：**
- 用于列表页批量查询当前用户的点赞状态
- 返回 Map<targetId, isLiked>

---

## 五、收藏相关接口

### 5.1 收藏/取消收藏

**接口地址：** `POST /api/community/favorite`

**请求参数：**
```json
{
  "targetType": "solution",
  "targetId": 1234567890,
  "folderId": null
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetType | String | 是 | 目标类型：solution/discussion |
| targetId | Long | 是 | 目标 ID |
| folderId | Long | 否 | 收藏夹 ID（可选） |

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "isCollected": true,
    "collectCount": 13
  },
  "message": "收藏成功"
}
```

**权限要求：** 需要登录

---

### 5.2 我的收藏列表

**接口地址：** `POST /api/community/favorite/list`

**请求参数：**
```json
{
  "targetType": "solution",
  "folderId": null,
  "current": 1,
  "pageSize": 10
}
```

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "total": 5,
    "records": [
      {
        "id": 7777777777,
        "targetType": "solution",
        "targetId": 1234567890,
        "createTime": "2024-12-01 18:00:00",
        "solution": {
          "id": 1234567890,
          "title": "双指针法解决两数之和",
          "likeCount": 45,
          "author": { ... }
        }
      }
    ]
  },
  "message": "success"
}
```

**权限要求：** 需要登录

---

## 六、统计相关接口

### 6.1 用户统计信息

**接口地址：** `GET /api/community/statistics/user/{userId}`

**路径参数：**
- `userId`：用户 ID

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "solutionCount": 12,
    "discussionCount": 5,
    "totalLikeCount": 234,
    "totalCollectCount": 67,
    "totalCommentCount": 89
  },
  "message": "success"
}
```

**权限要求：** 无

---

### 6.2 题目统计信息

**接口地址：** `GET /api/community/statistics/question/{questionId}`

**路径参数：**
- `questionId`：题目 ID

**响应示例：**
```json
{
  "code": 0,
  "data": {
    "solutionCount": 23,
    "discussionCount": 8
  },
  "message": "success"
}
```

**权限要求：** 无

---

## 七、推荐相关接口

### 7.1 热门题解推荐

**接口地址：** `GET /api/community/recommend/hot`

**请求参数：**
```
?limit=10
```

**响应示例：**
```json
{
  "code": 0,
  "data": [
    {
      "id": 1234567890,
      "title": "双指针法解决两数之和",
      "likeCount": 523,
      "questionId": 1,
      "questionTitle": "两数之和",
      "author": { ... }
    }
  ],
  "message": "success"
}
```

**权限要求：** 无

---

### 7.2 最新题解列表

**接口地址：** `GET /api/community/recommend/latest`

**请求参数：**
```
?limit=10
```

**响应示例：** 同热门题解

**权限要求：** 无

---

## 八、错误码说明

| 错误码 | 说明 |
|--------|------|
| 0 | 成功 |
| 40000 | 请求参数错误 |
| 40001 | 未登录 |
| 40100 | 无权限 |
| 40400 | 资源不存在 |
| 50000 | 系统内部错误 |
| 50001 | 数据库操作失败 |

---

## 九、接口调用示例

### 示例 1：用户浏览题解列表并点赞

```javascript
// 1. 获取题目的题解列表
const response1 = await fetch('http://localhost:8101/api/community/solution/list', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    questionId: 1,
    sortField: 'likeCount',
    sortOrder: 'descend',
    current: 1,
    pageSize: 10
  })
});

const data1 = await response1.json();
console.log('题解列表:', data1.data.records);

// 2. 点赞某个题解
const response2 = await fetch('http://localhost:8101/api/community/like', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  credentials: 'include', // 携带 Cookie
  body: JSON.stringify({
    targetType: 'solution',
    targetId: 1234567890
  })
});

const data2 = await response2.json();
console.log('点赞结果:', data2);
```

---

### 示例 2：发布题解并发表评论

```javascript
// 1. 发布题解
const response1 = await fetch('http://localhost:8101/api/community/solution/add', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  credentials: 'include',
  body: JSON.stringify({
    questionId: 1,
    title: '哈希表优化解法',
    content: '## 解题思路\n...',
    language: 'Python',
    code: 'def twoSum(nums, target): ...'
  })
});

const data1 = await response1.json();
const solutionId = data1.data;

// 2. 对自己的题解发表评论
const response2 = await fetch('http://localhost:8101/api/community/comment/add', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  credentials: 'include',
  body: JSON.stringify({
    targetType: 'solution',
    targetId: solutionId,
    content: '欢迎大家讨论！'
  })
});
```

---

## 十、Dubbo 内部接口

这些接口仅供微服务之间通过 Dubbo 调用，不对外暴露。

### CommunityDubboService 接口定义

```java
package com.lsl.lslserviceclient.api;

import java.util.List;
import java.util.Map;

public interface CommunityDubboService {
    
    /**
     * 获取题目的题解数量
     */
    Long getSolutionCountByQuestionId(Long questionId);
    
    /**
     * 获取题目的讨论数量
     */
    Long getDiscussionCountByQuestionId(Long questionId);
    
    /**
     * 批量查询点赞状态
     */
    Map<Long, Boolean> batchCheckLikeStatus(Long userId, String targetType, List<Long> targetIds);
    
    /**
     * 批量查询收藏状态
     */
    Map<Long, Boolean> batchCheckCollectStatus(Long userId, String targetType, List<Long> targetIds);
}
```

---

## 总结

本文档共定义了 **20+ 个 RESTful API 接口**，涵盖题解、讨论、评论、点赞、收藏等核心功能。

**后续补充：**
- 接口限流策略
- 接口监控与日志
- 接口性能优化方案

**您可以基于此文档进行后端开发，我随时可以提供代码示例和技术指导！**
