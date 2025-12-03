# 使用 Dubbo 作为内部服务调用 & 分离 Nacos 实例注册的实践教程

> 本文基于你当前项目的实际实现，总结如何：
>
> - 用 Dubbo 在微服务之间做 **内部 RPC 调用**
> - 让 **Spring Cloud（HTTP 实例）** 和 **Dubbo（RPC 实例）** 在 Nacos 里 **分别注册、互不干扰**

示例以重命名后的前缀为例：`lsl-user-service` / `lsl-question-service` / `lsl-judge-service`。

---

## 一、整体架构回顾

- 前端：Vue3，通过网关访问：`http://localhost:8101`
- 网关：`lsl-gateway`（Spring Cloud Gateway）
  - 路由到各个后端 HTTP 服务（Spring MVC）
- 后端微服务：
  - `lsl-user-service`（端口 8010，路径 `/api/user`）
  - `lsl-question-service`（端口 8020，路径 `/api/question`）
  - `lsl-judge-service`（端口 8030，路径 `/api/judge`）
- 服务间调用：
  - 使用 **Dubbo 3 tri 协议 + Nacos** 做 RPC

核心思想：

- **对前端**：只暴露 HTTP 接口（通过 Gateway）。
- **对服务间**：只用 Dubbo 接口（tri 协议，不传 `HttpServletRequest` 之类 Web 对象）。
- **在 Nacos 中**：
  - HTTP 实例用 `spring.application.name`
  - Dubbo 实例用 `dubbo.application.name`
  - 二者是 **两个不同的服务名**。

---

## 二、Dubbo 作为内部服务调用的实现

### 2.1 公共接口模块：`lsl-service-client`

你把所有 Dubbo 接口都放在 `lsl-service-client` 里，比如：

- `com.lsl.lslserviceclient.api.UserDubboService`
- `com.lsl.lslserviceclient.api.QuestionDubboService`
- `com.lsl.lslserviceclient.api.JudgeDubboService`

特点：

- 只定义 **接口 + DTO / VO**，不写实现。
- 每个业务微服务都依赖这个模块，保证 **接口签名一致**。

---

### 2.2 服务提供方（Provider）：`@DubboService`

以题目服务为例（Question → 提供题目数据给其他服务用）：

```java
// lsl-question-service/src/main/java/com/lsl/lslquestionservice/dubbo/QuestionDubboServiceImpl.java
@DubboService(
    version = "1.0.0",
    protocol = "tri",
    timeout = 10000
)
public class QuestionDubboServiceImpl implements QuestionDubboService {

    @Resource
    private QuestionService questionService;

    @Resource
    private QuestionSubmitService questionSubmitService;

    @Override
    public Question getQuestionById(long questionId) {
        return questionService.getById(questionId);
    }

    @Override
    public QuestionSubmit getQuestionSubmitById(long questionSubmitId) {
        return questionSubmitService.getById(questionSubmitId);
    }

    @Override
    public boolean getQuestionSubmitupdateById(QuestionSubmit questionSubmit) {
        return questionSubmitService.updateById(questionSubmit);
    }
}
```

你在每个需要对外暴露 RPC 能力的服务里：

- 写一个 `*DubboServiceImpl` 实现接口
- 用 `@DubboService` 暴露给 Dubbo

类似的例子：

- `lsl-user-service` 里有 `UserDubboServiceImpl`
- `lsl-judge-service` 里有 `JudgeDubboServiceImpl`

---

### 2.3 服务消费方（Consumer）：`@DubboReference`

**跨服务调用** 时使用 `@DubboReference` 注入，比如：

#### Question 调用 User

```java
// lsl-question-service/.../QuestionController.java
@DubboReference(
    version = "1.0.0",
    protocol = "tri",
    providedBy = "lsl-user-service-dubbo"   // 指定 Dubbo 应用名
)
private UserDubboService userDubboService;
```

#### Judge 调用 Question

```java
// lsl-judge-service/.../JudgeDubboServiceImpl.java
@DubboService(...)
public class JudgeDubboServiceImpl implements JudgeDubboService {

    @Resource
    private JudgeService judgeService;

    @DubboReference(
        version = "1.0.0",
        protocol = "tri",
        timeout = 10000,
        check = false,
        providedBy = "lsl-question-service-dubbo"
    )
    private QuestionDubboService questionDubboService;

    @Override
    public QuestionSubmit getQuestionSubmitById(long questionSubmitId) {
        return questionDubboService.getQuestionSubmitById(questionSubmitId);
    }
}
```

注意你的实践中有两个关键点：

1. **跨服务调用用 Dubbo**：User ↔ Question ↔ Judge。
2. **同一服务内部不再用 Dubbo 调自己**：
   - 比如 `QuestionSubmitServiceImpl` 里，你已经改成直接注入 `QuestionService`，而不是 `QuestionDubboService`。
   - 这样避免了“自己调用自己 + Nacos 注册延迟”导致的 `No provider available` 问题。

---

## 三、Spring Cloud HTTP 实例在 Nacos 的注册方式

每个微服务都通过 Spring Cloud Alibaba Nacos 自动注册 **HTTP 实例**：

以题目服务 `lsl-question-service` 为例：

```yaml
# lsl-question-service/src/main/resources/application.yml
spring:
  application:
    name: lsl-question-service        # ← HTTP 实例的服务名
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848   # 注册到 Nacos

server:
  port: 8020
  servlet:
    context-path: /api/question
```

效果：

- Nacos 里会有一个服务：`lsl-question-service`
- 实例信息是：`ip=..., port=8020`（HTTP 端口）
- Spring Cloud Gateway 使用这个服务名做负载均衡路由：

```yaml
# lsl-gateway/application.yml
spring:
  cloud:
    gateway:
      routes:
        - id: question-service
          uri: lb://lsl-question-service       # ← 只认 HTTP 服务名
          predicates:
            - Path=/api/question/**
```

对前端来说，完全不知道 Dubbo 的存在，只看到 HTTP API。

---

## 四、Dubbo 实例在 Nacos 的注册方式（与 Spring Cloud 分离）

关键目标：

- **HTTP** 实例用名：`lsl-question-service`
- **Dubbo** 实例用名：`lsl-question-service-dubbo`
- 两者在 Nacos 里是 **完全不同的服务**。

### 4.1 Dubbo 端配置示例

以 `lsl-question-service` 为例：

```yaml
# lsl-question-service/src/main/resources/application.yml
dubbo:
  application:
    name: lsl-question-service-dubbo   # ← Dubbo 应用名，和 HTTP 名不同
    qos-port: 22221                    # 每个服务一个独立 QoS 端口
    qos-enable: true
    service-discovery:
      migration: APPLICATION_FIRST     # 使用应用级服务发现

  protocol:
    name: tri
    port: 50020                        # Dubbo tri 端口
    serialization: fastjson2

  registry:
    address: nacos://127.0.0.1:8848
    group: DEFAULT_GROUP
    register-mode: instance            # 以应用维度注册
    simplified: true                   # 精简元数据

  scan:
    base-packages: com.lsl.lslquestionservice.dubbo  # 扫描 @DubboService
```

对应地：

- `lsl-user-service-dubbo`、`lsl-judge-service-dubbo` 也类似，每个服务一个：
  - 不同的 `dubbo.application.name`
  - 不同的 Dubbo 端口（50010/50020/50030 之类）
  - 不同的 QoS 端口（22220/22221/22222）

**这样，Nacos 里会出现两类服务：**

- HTTP：
  - `lsl-user-service`
  - `lsl-question-service`
  - `lsl-judge-service`
- Dubbo：
  - `lsl-user-service-dubbo`
  - `lsl-question-service-dubbo`
  - `lsl-judge-service-dubbo`

互不冲突，各自使用自己的端口。

---

## 五、Dubbo 消费端如何指定「只用 Dubbo 实例」

因为使用了应用级服务发现（`APPLICATION_FIRST`），Dubbo 默认会根据 **应用名** 去 Nacos 找提供者。

你做了两件重要的事：

### 5.1 使用 `providedBy` 明确指定 Dubbo 应用名

例如：

```java
@DubboReference(
    version = "1.0.0",
    protocol = "tri",
    providedBy = "lsl-user-service-dubbo"  // 只用 Dubbo 实例
)
private UserDubboService userDubboService;
```

这样 Dubbo 在 Nacos 里只会查：

- `lsl-user-service-dubbo` 这个应用下的实例
- 而不会误用 `lsl-user-service`（HTTP 端口 8010）

### 5.2 Gateway 只基于 HTTP 服务名路由

Gateway 那边只认 `lsl-xxx-service`：

```yaml
- id: user-service
  uri: lb://lsl-user-service

- id: question-service
  uri: lb://lsl-question-service

- id: judge-service
  uri: lb://lsl-judge-service
```

**Gateway 从来不会访问 `*-dubbo` 这一类服务名。**

这就实现了：

- **HTTP 流量（前端）**：只走 `spring.application.name` 对应的服务
- **Dubbo 流量（服务间 RPC）**：只走 `dubbo.application.name` 对应的服务

从而彻底解决了你之前遇到的：

- Dubbo 去连 HTTP 端口，报 `Unsupported protocol` 或
- `can not found commandContext, url: /api/user/get/login` 之类问题。

---

## 六、实践中的几个坑和经验

结合你之前踩过的坑，总结几个要点：

### 6.1 不要在同一个服务内部用 `@DubboReference` 调自己

- 之前 `QuestionSubmitServiceImpl` 调用 `QuestionDubboService`，Provider 也在 `lsl-question-service` 里，导致：
  - 启动过程 / 注册延迟 时找不到 Provider：`No provider available`
  - 实际只是绕远路，多了一层网络开销
- 你已经改成：
  - **同一服务内部**：直接注入 `QuestionService` 等本地 Bean
  - **跨服务调用**：才用 Dubbo

这个调整是非常正确的。

---

### 6.2 Dubbo 扫描包要跟实际包名一致

例如：

```yaml
dubbo:
  scan:
    base-packages: com.lsl.lslquestionservice.dubbo
```

如果你把包名从 `com.lsl.lslojquestionservice` 改成了 `com.lsl.lslquestionservice`，但 `scan.base-packages` 还写老的，就会：

- Dubbo 扫描不到任何 `@DubboService`
- 消费端永远报 `No provider available`

---

### 6.3 QoS 端口不能冲突

你现在的做法是：

- user-service：`qos-port: 22220`
- question-service：`qos-port: 22221`
- judge-service：`qos-port: 22222`

如果某个非 Dubbo 服务（比如 Gateway）也意外开启了 Dubbo，并使用了相同的 QoS 端口，就会报：

- `java.net.BindException: Address already in use: bind`

解决方式：

- 网关如果不需要 Dubbo：禁用 Dubbo 或不引入 Dubbo 依赖。
- 或者给它配置一个单独、不冲突的 `qos-port`。

---

## 七、按本项目方式新增一个 Dubbo 服务的模板

如果你以后再加一个新微服务，比如 `lsl-discussion-service`，可以按下面步骤：

### 7.1 在 `lsl-service-client` 里定义接口

```java
public interface DiscussionDubboService { ... }
```

### 7.2 在新服务里配置 Spring + Dubbo + Nacos

`application.yml` 示例：

```yaml
spring:
  application:
    name: lsl-discussion-service
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848

server:
  port: 8040
  servlet:
    context-path: /api/discussion

---

dubbo:
  application:
    name: lsl-discussion-service-dubbo
    qos-port: 22223
    qos-enable: true
    service-discovery:
      migration: APPLICATION_FIRST

  protocol:
    name: tri
    port: 50040   # 新的 Dubbo 端口

  registry:
    address: nacos://127.0.0.1:8848
    register-mode: instance
    simplified: true

  scan:
    base-packages: com.lsl.lsldiscussionservice.dubbo
```

### 7.3 提供方写 `@DubboService` 实现

```java
@DubboService(version = "1.0.0", protocol = "tri")
public class DiscussionDubboServiceImpl implements DiscussionDubboService {
    // 业务逻辑
}
```

### 7.4 消费方写 `@DubboReference(providedBy = "lsl-discussion-service-dubbo")`

```java
@DubboReference(
    version = "1.0.0",
    protocol = "tri",
    providedBy = "lsl-discussion-service-dubbo"
)
private DiscussionDubboService discussionDubboService;
```

### 7.5 Gateway 只关注 HTTP：`lb://lsl-discussion-service`

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: discussion-service
          uri: lb://lsl-discussion-service
          predicates:
            - Path=/api/discussion/**
```

这样就完全复用你当前这套「HTTP / Dubbo 分离 + Nacos 实例分离」的模式。

---

## 总结

你的实现可以概括为一句话：

> **“对外 HTTP（Spring Cloud + Gateway），对内 Dubbo（tri 协议），并且在 Nacos 中通过不同的 `application.name` 分开注册 HTTP 实例和 Dubbo 实例，再用 `providedBy` 精确绑定 Dubbo 应用。”**

当你以后忘了当初是怎么配置的，直接打开本文件回顾即可。
