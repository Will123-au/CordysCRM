-- 自定义模块：设备库存（不是官方迁移）
-- 序号用 90 起步，避开官方 1.9.7 的序号；官方以后的 1.9.8 / 2.x 迁移仍会正常执行
SET SESSION innodb_lock_wait_timeout = 7200;

CREATE TABLE IF NOT EXISTS inventory_device
(
    `id`              VARCHAR(32)    NOT NULL COMMENT 'ID',
    `organization_id` VARCHAR(32)    NOT NULL COMMENT '组织ID',
    `device_no`       VARCHAR(64)             DEFAULT NULL COMMENT '设备编号',
    `category`        VARCHAR(32)    NOT NULL COMMENT '类别',
    `brand`           VARCHAR(64)             DEFAULT NULL COMMENT '品牌',
    `model`           VARCHAR(128)   NOT NULL COMMENT '型号',
    `serial_number`   VARCHAR(128)            DEFAULT NULL COMMENT '序列号',
    `spec`            VARCHAR(500)            DEFAULT NULL COMMENT '配置',
    `condition_grade` VARCHAR(8)              DEFAULT NULL COMMENT '成色',
    `battery_health`  INT                     DEFAULT NULL COMMENT '电池健康%',
    `test_notes`      TEXT COMMENT '测试记录',
    `status`          VARCHAR(32)    NOT NULL COMMENT '状态',
    `currency`        VARCHAR(8)     NOT NULL DEFAULT 'AUD' COMMENT '币种',
    `purchase_source` VARCHAR(64)             DEFAULT NULL COMMENT '进货来源',
    `purchase_date`   BIGINT                  DEFAULT NULL COMMENT '进货日期',
    `purchase_price`  DECIMAL(20, 2) NOT NULL DEFAULT 0 COMMENT '买价',
    `parts_cost`      DECIMAL(20, 2) NOT NULL DEFAULT 0 COMMENT '配件成本',
    `other_cost`      DECIMAL(20, 2) NOT NULL DEFAULT 0 COMMENT '其他成本',
    `list_price`      DECIMAL(20, 2)          DEFAULT NULL COMMENT '挂牌价',
    `listing_url`     VARCHAR(500)            DEFAULT NULL COMMENT '帖子链接',
    `sale_date`       BIGINT                  DEFAULT NULL COMMENT '卖出日期',
    `sale_price`      DECIMAL(20, 2)          DEFAULT NULL COMMENT '成交价',
    `sale_channel`    VARCHAR(64)             DEFAULT NULL COMMENT '卖出渠道',
    `customer_id`     VARCHAR(32)             DEFAULT NULL COMMENT '关联客户',
    `buyer_name`      VARCHAR(128)            DEFAULT NULL COMMENT '买家名称',
    `hours_spent`     DECIMAL(10, 2)          DEFAULT NULL COMMENT '花的小时',
    `remark`          TEXT COMMENT '备注',
    `create_time`     BIGINT         NOT NULL COMMENT '创建时间',
    `update_time`     BIGINT         NOT NULL COMMENT '更新时间',
    `create_user`     VARCHAR(32)    NOT NULL COMMENT '创建人',
    `update_user`     VARCHAR(32)    NOT NULL COMMENT '更新人',
    PRIMARY KEY (id),
    INDEX idx_org_status (organization_id, status),
    INDEX idx_org_currency (organization_id, currency),
    INDEX idx_customer_id (customer_id)
) COMMENT = '设备库存（单台）'
    ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_general_ci;

SET SESSION innodb_lock_wait_timeout = DEFAULT;
