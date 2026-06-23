# SCM 供应链协同管理平台

[![JDK](https://img.shields.io/badge/JDK-17-blue.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)]()
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2022.0.4-blueviolet.svg)]()
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.4.1-orange.svg)]()
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)]()

基于微服务架构的供应链协同管理平台，实现采购订单从需求汇总、询比价、订单生成、审批流转、供应商协同到入库结算的全生命周期管理。

## 项目介绍

本项目采用 Spring Cloud Alibaba 微服务架构，聚焦采购订单管理为核心业务场景，打通企业内部采购部门与外部供应商之间的信息壁垒，实现供应链业务的数字化、自动化和透明化。

当前已完成基础架构搭建和采购订单核心业务模块的开发，覆盖订单 CRUD、状态流转、审批、询比价、供应商门户、收货入库等完整链路。

## 功能特性

- **采购订单全生命周期管理** — 从草稿创建、提交审批、供应商确认、发货跟踪到收货入库的完整闭环
- **多级审批流** — 基于金额和物料类型的动态审批规则配置
- **询比价管理** — 创建询价单、供应商报价、在线定标、询价转采购单
- **供应商协同门户** — 供应商可在线查看订单、确认、发货通知
- **服务间解耦** — 通过 RabbitMQ 异步消息实现订单状态变更通知、库存协同、财务对账
- **分布式锁与幂等** — Redisson 分布式锁 + Redis 消息 ID 去重，防止重复提交和重复消费
- **统一异常处理** — 全局异常拦截 + 模块级业务异常，统一响应格式
- **接口文档自动生成** — Knife4j (Swagger/OpenAPI 3) 在线文档

## 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 运行时 | JDK | 17 |
| 框架 | Spring Boot / Spring Cloud / Spring Cloud Alibaba | 3.1.5 / 2022.0.4 / 2022.0.0.0 |
| 注册中心 | Nacos | 2.2.3 |
| 网关 | Spring Cloud Gateway | — |
| ORM | MyBatis-Plus | 3.5.4.1 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis / Redisson | — / 3.24.3 |
| 消息队列 | RabbitMQ | 3.12 |
| 服务调用 | OpenFeign | — |
| 认证 | JWT (jjwt) | 0.12.3 |
| 文档 | Knife4j (OpenAPI 3) | 4.3.0 |
| 工具 | Lombok / Hutool / FastJSON | — / 5.8.22 / 2.0.40 |
| 部署 | Docker | — |

## 系统架构

```
┌──────────────────────────────────────────────────────────┐
│                      客户端 / 前端                         │
└────────────────────────┬─────────────────────────────────┘
                         │
┌────────────────────────▼─────────────────────────────────┐
│              Spring Cloud Gateway (网关层)                  │
│         路由转发 · JWT 鉴权 · 请求限流                     │
└────┬──────┬──────┬──────┬──────┬──────┬──────┬───────────┘
     │      │      │      │      │      │      │
┌────▼──┐ ┌▼─────┐ ┌▼────┐ ┌▼───┐ ┌▼────┐ ┌▼────┐ ┌▼──────┐
│ 采购  │ │ 供应商 │ │ 库存 │ │ 审批 │ │ 财务 │ │ 通知 │ │ 基础  │
│ 订单  │ │ 服务   │ │ 服务 │ │ 服务 │ │ 服务 │ │ 服务 │ │ 服务  │
└────┬──┘ └────┬───┘ └──┬──┘ └──┬──┘ └──┬──┘ └──┬──┘ └──┬───┘
     │         │        │       │       │       │       │
┌────▼─────────▼────────▼───────▼───────▼───────▼───────▼───┐
│                    Nacos 注册中心 + 配置中心                 │
└──────────────────────────────────────────────────────────┘
┌──────────────────────────────────────────────────────────┐
│              基础设施层                                    │
│  MySQL  │  Redis  │  RabbitMQ  │  MinIO                   │
└──────────────────────────────────────────────────────────┘
```

## 模块结构

| 模块 | 端口 | 说明 | 状态 |
|------|------|------|------|
| `scm-common` | - | 公共模块（统一响应、异常处理、基础实体、工具类） | ✅ 已完成 |
| `scm-gateway` | 8080 | 网关服务（路由转发 + JWT 鉴权过滤器） | ✅ 已完成 |
| `scm-auth` | 8081 | 认证授权服务（用户登录 + JWT 签发） | ✅ 已完成 |
| `scm-purchase-order` | 8083 | 采购订单服务（核心业务模块） | ✅ 已完成 |
| `scm-supplier` | 8084 | 供应商服务 | 📋 规划中 |
| `scm-inventory` | 8085 | 库存服务 | 📋 规划中 |
| `scm-approval` | 8086 | 审批流服务 | 📋 规划中 |
| `scm-finance` | 8087 | 财务服务 | 📋 规划中 |
| `scm-notification` | 8088 | 通知服务 | 📋 规划中 |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0
- Redis 7.0
- RabbitMQ 3.12
- Nacos 2.2.3

### 启动基础设施

```bash
docker-compose up -d
```

### 编译项目

```bash
mvn clean compile
```

### 初始化数据库

执行 `scm-purchase-order/src/main/resources/db/init.sql` 创建数据库及表结构。

### 配置 Nacos

在 Nacos 配置中心创建以下配置项（namespace: `scm-dev`）：

- `scm-purchase-order.yaml` — 采购订单服务配置
- `scm-auth.yaml` — 认证服务配置
- `scm-gateway.yaml` — 网关配置
- `common-database.yaml` — 数据库公共配置
- `common-redis.yaml` — Redis 公共配置
- `common-rabbitmq.yaml` — RabbitMQ 公共配置

### 启动服务

```bash
# 按依赖顺序启动
mvn -pl scm-gateway spring-boot:run        # 端口 8080
mvn -pl scm-auth spring-boot:run           # 端口 8081
mvn -pl scm-purchase-order spring-boot:run # 端口 8083
```

## 目录结构

```
scm-platform/
├── pom.xml                           # 父工程 POM
├── Dockerfile                        # 采购订单服务容器化
├── docs/
│   └── 采购订单模块详细设计.md          # 详细设计文档
├── scm-common/                       # 公共模块
│   └── src/main/java/com/scm/common/
│       ├── config/MyMetaObjectHandler.java  # MyBatis-Plus 自动填充
│       ├── constant/OrderConstants.java     # 订单常量
│       ├── exception/BusinessException.java # 业务异常
│       ├── handler/GlobalExceptionHandler.java # 全局异常处理
│       ├── model/BaseEntity.java            # 基础实体
│       ├── result/
│       │   ├── Result.java                  # 统一响应体
│       │   ├── PageResult.java              # 分页响应
│       │   └── ErrorCode.java               # 错误码枚举
│       └── utils/OrderNoGenerator.java      # 订单号生成器
├── scm-gateway/                      # 网关服务
│   └── src/main/java/com/scm/gateway/
│       ├── GatewayApplication.java
│       ├── config/AuthProperties.java
│       └── filter/AuthGlobalFilter.java     # JWT 鉴权全局过滤器
├── scm-auth/                         # 认证服务
│   └── src/main/java/com/scm/auth/
│       ├── AuthApplication.java
│       ├── controller/AuthController.java
│       ├── service/AuthService.java
│       ├── entity/SysUser.java
│       ├── mapper/SysUserMapper.java
│       ├── dto/LoginRequest.java
│       ├── config/JwtProperties.java
│       └── utils/JwtUtils.java
└── scm-purchase-order/               # 采购订单服务（核心）
    └── src/main/java/com/scm/purchaseorder/
        ├── PurchaseOrderApplication.java
        ├── config/       # MyBatis-Plus / RabbitMQ / Feign / Knife4j 配置
        ├── controller/   # 订单 CRUD / 审批 / 供应商门户 / 询比价
        ├── service/      # 业务逻辑（CRUD / 状态流转 / 异步 / 询比价 / 日志）
        ├── mapper/       # 7 个数据访问接口
        ├── entity/       # 7 个数据实体
        ├── dto/request/  # 6 个请求 DTO
        ├── dto/response/ # 4 个响应 VO
        ├── feign/        # 4 个 Feign 客户端
        ├── enums/        # 订单状态 / 类型 / 审批状态 / 操作动作
        ├── listener/     # RabbitMQ 监听器
        ├── handler/      # 分布式锁 / 幂等处理 / 订单号生成
        └── exception/    # 模块异常处理
```

## API 概览

### 采购订单 CRUD

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/purchase-order/create` | 创建订单（草稿） |
| PUT | `/api/purchase-order/update` | 更新订单 |
| GET | `/api/purchase-order/detail/{id}` | 查询订单详情 |
| POST | `/api/purchase-order/page` | 分页多条件查询 |
| DELETE | `/api/purchase-order/delete/{id}` | 删除订单 |

### 订单流转

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/purchase-order/submit` | 提交审批 |
| POST | `/api/purchase-order/approve` | 审批通过 |
| POST | `/api/purchase-order/reject` | 审批驳回 |
| POST | `/api/purchase-order/cancel` | 取消订单 |
| POST | `/api/purchase-order/confirm` | 供应商确认 |
| POST | `/api/purchase-order/receive` | 收货确认 |

### 供应商门户

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/supplier-portal/order/list` | 供应商查询订单 |
| GET | `/api/supplier-portal/order/detail/{id}` | 查看订单详情 |
| POST | `/api/supplier-portal/order/confirm` | 确认订单 |
| POST | `/api/supplier-portal/inquiry/quote` | 供应商报价 |

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/your-feature`)
3. 提交变更 (`git commit -m 'Add your feature'`)
4. 推送到分支 (`git push origin feature/your-feature`)
5. 提交 Pull Request

## 许可证

[MIT License](LICENSE)
