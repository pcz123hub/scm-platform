-- SCM 采购订单模块数据库初始化脚本
-- 数据库: scm_purchase_order

CREATE DATABASE IF NOT EXISTS `scm_purchase_order` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `scm_purchase_order`;

-- 采购订单主表
CREATE TABLE IF NOT EXISTS `scm_purchase_order` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no`        VARCHAR(32)  NOT NULL COMMENT '订单编号',
  `order_type`      TINYINT      NOT NULL COMMENT '采购类型：1-标准采购 2-紧急采购 3-寄售采购 4-跨公司采购',
  `title`           VARCHAR(200) NOT NULL COMMENT '订单标题',
  `supplier_id`     BIGINT       NOT NULL COMMENT '供应商ID',
  `supplier_name`   VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `buyer_id`        BIGINT       NOT NULL COMMENT '采购员用户ID',
  `buyer_name`      VARCHAR(50)  NOT NULL COMMENT '采购员姓名',
  `department_id`   BIGINT       NOT NULL COMMENT '部门ID',
  `department_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `total_amount`    DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  `tax_amount`      DECIMAL(18,2) NOT NULL DEFAULT 0.00 COMMENT '税额',
  `currency`        VARCHAR(10)  NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `payment_terms`   VARCHAR(100)          DEFAULT NULL COMMENT '付款条款',
  `expected_delivery_date` DATETIME       DEFAULT NULL COMMENT '期望交货日期',
  `delivery_address`       VARCHAR(500)   DEFAULT NULL COMMENT '收货地址',
  `remark`          VARCHAR(500)          DEFAULT NULL COMMENT '备注',
  `status`          TINYINT      NOT NULL DEFAULT 0 COMMENT '订单状态',
  `approval_status` TINYINT      NOT NULL DEFAULT 0 COMMENT '审批状态',
  `current_approval_node` VARCHAR(50)     DEFAULT NULL COMMENT '当前审批节点',
  `source_type`     TINYINT      DEFAULT 0 COMMENT '来源',
  `source_no`       VARCHAR(64)           DEFAULT NULL COMMENT '来源单号',
  `version`         INT          NOT NULL DEFAULT 1 COMMENT '乐观锁版本号',
  `deleted`         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  `create_by`       VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '创建人',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by`       VARCHAR(50)           DEFAULT NULL COMMENT '更新人',
  `update_time`     DATETIME              DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_department_id` (`department_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单主表';

-- 采购订单明细表
CREATE TABLE IF NOT EXISTS `scm_purchase_order_item` (
  `id`                BIGINT        NOT NULL AUTO_INCREMENT,
  `order_id`          BIGINT        NOT NULL COMMENT '订单ID',
  `line_no`           INT           NOT NULL COMMENT '行号',
  `material_id`       BIGINT        NOT NULL COMMENT '物料ID',
  `material_code`     VARCHAR(64)   NOT NULL COMMENT '物料编码',
  `material_name`     VARCHAR(200)  NOT NULL COMMENT '物料名称',
  `specification`     VARCHAR(200)           DEFAULT NULL COMMENT '规格型号',
  `unit`              VARCHAR(20)   NOT NULL COMMENT '单位',
  `quantity`          DECIMAL(18,4) NOT NULL COMMENT '采购数量',
  `received_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '已收货数量',
  `qualified_quantity` DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '合格数量',
  `unit_price`        DECIMAL(18,4) NOT NULL COMMENT '单价',
  `tax_rate`          DECIMAL(5,2)  NOT NULL DEFAULT 13.00 COMMENT '税率',
  `line_total`        DECIMAL(18,2) NOT NULL COMMENT '行总金额',
  `expected_date`     DATETIME               DEFAULT NULL COMMENT '期望到货日期',
  `remark`            VARCHAR(200)           DEFAULT NULL,
  `version`           INT           NOT NULL DEFAULT 1,
  `deleted`           TINYINT       NOT NULL DEFAULT 0,
  `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`       DATETIME               DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 审批记录表
CREATE TABLE IF NOT EXISTS `scm_approval_record` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT,
  `business_type`   VARCHAR(32)  NOT NULL COMMENT '业务类型',
  `business_id`     BIGINT       NOT NULL COMMENT '业务ID',
  `business_no`     VARCHAR(32)  NOT NULL COMMENT '业务单号',
  `node_name`       VARCHAR(50)  NOT NULL COMMENT '审批节点',
  `node_order`      INT          NOT NULL COMMENT '节点顺序',
  `approver_id`     BIGINT       NOT NULL COMMENT '审批人ID',
  `approver_name`   VARCHAR(50)  NOT NULL COMMENT '审批人姓名',
  `approval_status` TINYINT      NOT NULL DEFAULT 0 COMMENT '审批状态',
  `approval_comment` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
  `assigned_by`     VARCHAR(50)  DEFAULT NULL COMMENT '转交人',
  `operated_at`     DATETIME     DEFAULT NULL COMMENT '操作时间',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_business` (`business_type`, `business_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `scm_order_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`    BIGINT       NOT NULL COMMENT '订单ID',
  `action`      VARCHAR(32)  NOT NULL COMMENT '操作类型',
  `operator`    VARCHAR(50)  NOT NULL COMMENT '操作人',
  `operator_id` BIGINT       NOT NULL COMMENT '操作人ID',
  `content`     VARCHAR(500) NOT NULL COMMENT '操作内容',
  `detail`      JSON         DEFAULT NULL COMMENT '变更详情',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单操作日志表';

-- 收货记录表
CREATE TABLE IF NOT EXISTS `scm_receipt_record` (
  `id`                BIGINT        NOT NULL AUTO_INCREMENT,
  `receipt_no`        VARCHAR(32)   NOT NULL COMMENT '收货单号',
  `order_id`          BIGINT        NOT NULL COMMENT '订单ID',
  `order_item_id`     BIGINT        NOT NULL COMMENT '订单明细ID',
  `supplier_id`       BIGINT        NOT NULL COMMENT '供应商ID',
  `material_id`       BIGINT        NOT NULL COMMENT '物料ID',
  `receipt_quantity`  DECIMAL(18,4) NOT NULL COMMENT '收货数量',
  `qualified_quantity` DECIMAL(18,4) DEFAULT NULL COMMENT '合格数量',
  `rejected_quantity` DECIMAL(18,4) DEFAULT NULL COMMENT '不合格数量',
  `warehouse_id`      BIGINT        DEFAULT NULL COMMENT '仓库ID',
  `warehouse_name`    VARCHAR(100)  DEFAULT NULL COMMENT '仓库名称',
  `status`            TINYINT       NOT NULL DEFAULT 0 COMMENT '状态',
  `received_by`       VARCHAR(50)   NOT NULL COMMENT '收货人',
  `receive_time`      DATETIME      NOT NULL COMMENT '收货时间',
  `create_time`       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_receipt_no` (`receipt_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货记录表';

-- 询比价表
CREATE TABLE IF NOT EXISTS `scm_inquiry_sheet` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `inquiry_no`      VARCHAR(32)   NOT NULL COMMENT '询价单号',
  `title`           VARCHAR(200)  NOT NULL COMMENT '询价标题',
  `status`          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态',
  `buyer_id`        BIGINT        NOT NULL COMMENT '采购员ID',
  `bid_supplier_id` BIGINT        DEFAULT NULL COMMENT '中标供应商ID',
  `bid_amount`      DECIMAL(18,2) DEFAULT NULL COMMENT '中标金额',
  `bid_reason`      VARCHAR(500)  DEFAULT NULL COMMENT '定标理由',
  `order_id`        BIGINT        DEFAULT NULL COMMENT '关联订单ID',
  `deadline`        DATETIME      NOT NULL COMMENT '报价截止时间',
  `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inquiry_no` (`inquiry_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='询比价表';

-- 供应商报价表
CREATE TABLE IF NOT EXISTS `scm_inquiry_quote` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `inquiry_id`    BIGINT        NOT NULL COMMENT '询价单ID',
  `supplier_id`   BIGINT        NOT NULL COMMENT '供应商ID',
  `supplier_name` VARCHAR(100)  NOT NULL,
  `quote_amount`  DECIMAL(18,2) NOT NULL COMMENT '报价总金额',
  `delivery_days` INT           DEFAULT NULL COMMENT '交货天数',
  `payment_terms` VARCHAR(100)  DEFAULT NULL COMMENT '付款条件',
  `valid_until`   DATETIME      DEFAULT NULL COMMENT '报价有效期',
  `remark`        VARCHAR(500)  DEFAULT NULL,
  `status`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0-待评估 1-入围 2-淘汰',
  `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_inquiry_id` (`inquiry_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价表';

-- 用户表（认证服务用，此处简化）
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT,
  `username`        VARCHAR(50)  NOT NULL COMMENT '用户名',
  `password`        VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
  `real_name`       VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `phone`           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `department_id`   BIGINT       DEFAULT NULL COMMENT '部门ID',
  `department_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
  `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `deleted`         TINYINT      NOT NULL DEFAULT 0,
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入测试用户（密码: admin123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `department_id`, `department_name`, `status`)
VALUES ('admin', '$2a$10$N.ZOn9G6/YOk9IP2vCrIUOEGt8tE9OqPbBJvQ0lW8nw3pHq0D5Vam', '管理员', 1, '采购部', 1);
