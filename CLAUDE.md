# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

SCM 供应链协同管理平台 — 基于 Spring Cloud Alibaba 微服务架构的采购订单管理系统。

## Build Commands

```bash
# 编译全部模块
mvn clean compile

# 打包全部模块
mvn clean package -DskipTests

# 打包单个模块
mvn clean package -pl scm-purchase-order -DskipTests -am

# 运行单个服务（每个服务独立启动）
mvn -pl scm-purchase-order spring-boot:run

# 数据库初始化
# 执行 scm-purchase-order/src/main/resources/db/init.sql
```

## Tech Stack

- **Java 17**, Spring Boot 3.1.5, Spring Cloud 2022.0.4, Spring Cloud Alibaba 2022.0.0.0
- **Nacos** — 注册中心 + 配置中心
- **Spring Cloud Gateway** — 网关路由 + JWT 鉴权过滤器
- **OpenFeign** — 服务间调用（5s 连接超时 + 30s 读取超时 + 1 次重试）
- **MyBatis-Plus 3.5.4.1** — ORM 层（自动填充、乐观锁、逻辑删除、分页）
- **MySQL 8.0**, **Redis / Redisson 3.24.3**, **RabbitMQ 3.12**
- **Knife4j 4.3.0** (OpenAPI 3) — API 文档
- **JWT (jjwt 0.12.3)** — 认证令牌
- **Lombok** — 简化 POJO
- **Hutool 5.8.22**, **FastJSON 2.0.40** — 工具包

## Module Architecture

```
scm-platform (父工程)
├── scm-common          公共模块（Result / ErrorCode / BaseEntity / 异常处理）
├── scm-gateway :8080   网关（路由转发 + JWT 鉴权）
├── scm-auth :8081      认证服务（登录 + JWT 签发）
├── scm-purchase-order :8083   采购订单服务（核心模块）
├── scm-supplier :8084  供应商服务（其他同事）
├── scm-inventory :8085 库存服务（其他同事）
├── scm-approval :8086  审批流服务（其他同事）
├── scm-finance :8087   财务服务（其他同事）
└── scm-notification :8088  通知服务（其他同事）
```

## Package Structure (scm-purchase-order)

```
controller/   接口层 — PurchaseOrderController, ApprovalController, SupplierPortalController, InquiryController
service/      业务逻辑 — PurchaseOrderService (CRUD), PurchaseOrderFlowService (状态流转), InquiryService, OrderLogService, PurchaseOrderAsyncService
mapper/       MyBatis-Plus Mapper 接口
entity/       PO 实体 — PurchaseOrder, PurchaseOrderItem, ApprovalRecord, PurchaseOrderLog, ReceiptRecord, InquirySheet, InquiryQuote
dto/request/  请求DTO — OrderCreateRequest, OrderUpdateRequest, OrderQueryRequest, ApprovalRequest, ReceiptRequest, ShipRequest, InquiryCreateRequest
dto/response/ 响应VO — OrderVO, OrderDetailVO, OrderItemVO, ApprovalRecordVO
feign/        Feign 客户端 — SupplierFeignClient, InventoryFeignClient, FinanceFeignClient, ApprovalFeignClient
feign/fallback/  Feign Fallback 工厂（SupplierFeignFallbackFactory 等）
config/       配置 — MyBatisPlusConfig, RabbitMqConfig, FeignConfig, Knife4jConfig
listener/     RabbitMQ 监听 — OrderStatusListener
handler/      工具 — DistributedLockHandler, IdempotentHandler, OrderNoGenerator
enums/        枚举 — OrderStatusEnum (0-9 状态), OrderTypeEnum (1-4), ApprovalStatusEnum, OrderActionEnum
exception/    异常 — OrderExceptionHandler
```

## Key Conventions

- **统一响应**: 所有接口返回 `com.scm.common.result.Result<T>` (code/message/data/timestamp)
- **分页响应**: `PageResult<T>` (total/pages/pageNum/pageSize/records)
- **错误码**: `ErrorCode` 枚举按模块分段: 通用 4xx/5xx, 订单 300x, 审批 310x, 库存 320x, 供应商 330x, 财务 340x, 收货 350x
- **异常处理**: `GlobalExceptionHandler` (全局) + `OrderExceptionHandler` (模块)。业务异常统一抛 `BusinessException`
- **用户信息**: Gateway 鉴权通过后将 userId 和 userName 设置到请求头 `X-User-Id`, `X-User-Name`
- **乐观锁**: 所有实体含 `version` 字段 + `@Version` 注解，MyBatis-Plus 自动处理
- **逻辑删除**: `deleted` 字段, 全局配置 `logic-delete-field: deleted`
- **自动填充**: `MyMetaObjectHandler` 自动填充 `create_time`, `update_time`, `create_by`, `update_by`
- **RabbitMQ**: 手动 ACK (`AcknowledgeMode.MANUAL`), JSON 序列化, prefetch=10
- **分布式锁**: Redisson + `DistributedLockHandler` 抽象工具类
- **幂等处理**: `IdempotentHandler` 基于 Redis 消息 ID 去重

## Order Status Flow

```
草稿(0) → 审批中(1) → 待供应商确认(2) → 待发货(3) → 发货中(4) → 已收货(5) → 已入库(6) → 已完成(7)
                                                                                             
     ↑                                   审批驳回/取消: 已取消(8)/已驳回(9)
```

## External Dependencies (开发环境)

```bash
# 需要启动的基础设施
docker-compose up -d  # MySQL:3306 + Redis:6379 + RabbitMQ:5672 + Nacos:8848
```

Nacos 配置中心需要创建以下配置:
- `scm-purchase-order.yaml` / `scm-auth.yaml` / `scm-gateway.yaml`
- `common-database.yaml` / `common-redis.yaml` / `common-rabbitmq.yaml`

## API Endpoints (采购订单服务)

| 模块 | 前缀 |
|------|------|
| 订单 CRUD | `/api/purchase-order/**` |
| 订单流转 | `/api/purchase-order/submit\|approve\|reject\|cancel\|confirm\|ship\|receive` |
| 审批 | `/api/purchase-order/approval/**` |
| 供应商门户 | `/api/supplier-portal/**` |
| 询比价 | `/api/inquiry/**` |
