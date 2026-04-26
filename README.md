# observability-spring-boot

`observability-spring-boot` 是一个独立的 Spring Boot 可观测性 SDK，提供：

- `observability-spring-boot-starter`：业务应用直接引入
- `observability-spring-boot-autoconfigure`：自动装配实现（由 starter 间接引入）

核心能力：

- HTTP 请求日志过滤与结构化输出
- `Spring Boot Actuator` 指标与健康检查
- Prometheus 指标暴露
- OpenTelemetry 链路追踪导出
- Feign 调用指标采集

## Maven 坐标

```xml
<dependency>
    <groupId>io.github.xbingbo</groupId>
    <artifactId>observability-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```

## 本地构建

```bash
mvn clean compile
```

## 发布到 Central

```bash
export GPG_TTY=$(tty)
export MAVEN_GPG_PASSPHRASE=******
mvn clean deploy -DskipTests -Dgpg.keyname=<YOUR_GPG_KEY_ID>
```
