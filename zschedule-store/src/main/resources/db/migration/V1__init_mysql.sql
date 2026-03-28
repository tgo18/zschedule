-- ZSchedule MySQL 初始化 DDL
-- Version: 1.0.0
-- Description: 创建所有核心表结构

-- =============================================
-- 任务定义表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_job` (
    `job_id`              BIGINT       NOT NULL COMMENT '任务ID（雪花算法）',
    `app_name`            VARCHAR(128) NOT NULL COMMENT '所属应用名',
    `job_name`            VARCHAR(256) NOT NULL COMMENT '任务名称',
    `description`         VARCHAR(512) DEFAULT NULL COMMENT '任务描述',
    `handler_name`        VARCHAR(256) NOT NULL COMMENT '处理器名称（@ZJob value）',
    `trigger_type`        TINYINT      NOT NULL DEFAULT 1 COMMENT '触发类型: 1=CRON 2=FIXED_RATE 3=FIXED_DELAY 4=ONE_TIME 5=API',
    `trigger_expr`        VARCHAR(128) DEFAULT NULL COMMENT '触发表达式',
    `misfire_policy`      TINYINT      NOT NULL DEFAULT 2 COMMENT '错过策略: 1=立即触发 2=等下次 3=忽略 4=全补偿',
    `route_strategy`      TINYINT      NOT NULL DEFAULT 3 COMMENT '路由策略: 1=轮询 2=随机 3=最低负载 4=一致哈希 5=故障转移 6=广播 7=分片广播',
    `job_param`           TEXT         DEFAULT NULL COMMENT '任务参数（JSON）',
    `max_retry_count`     INT          NOT NULL DEFAULT 0 COMMENT '最大重试次数',
    `retry_interval_ms`   BIGINT       NOT NULL DEFAULT 3000 COMMENT '重试间隔（毫秒）',
    `timeout_ms`          BIGINT       NOT NULL DEFAULT 0 COMMENT '超时时间（毫秒，0=不限制）',
    `log_policy`          TINYINT      NOT NULL DEFAULT 1 COMMENT '日志策略: 1=全量 2=仅失败 3=采样 4=不记录',
    `log_sample_rate`     INT          NOT NULL DEFAULT 1 COMMENT '日志采样率（log_policy=3 时生效）',
    `status`              TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=正常 2=暂停 3=禁用',
    `next_trigger_time`   BIGINT       NOT NULL DEFAULT 0 COMMENT '下次触发时间（毫秒时间戳）',
    `last_trigger_time`   BIGINT       NOT NULL DEFAULT 0 COMMENT '上次触发时间（毫秒时间戳）',
    `assigned_slot`       INT          NOT NULL DEFAULT -1 COMMENT '分配的服务节点槽位（-1=未分配）',
    `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`job_id`),
    INDEX `idx_app_status` (`app_name`, `status`),
    INDEX `idx_slot_next_trigger` (`assigned_slot`, `status`, `next_trigger_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '任务定义表';

-- =============================================
-- 任务执行日志表（按月分区）
-- =============================================
CREATE TABLE IF NOT EXISTS `z_execution_log` (
    `log_id`                BIGINT       NOT NULL COMMENT '日志ID（雪花算法）',
    `job_id`                BIGINT       NOT NULL COMMENT '任务ID',
    `workflow_instance_id`  BIGINT       NOT NULL DEFAULT 0 COMMENT '工作流实例ID（0=非工作流）',
    `worker_address`        VARCHAR(64)  DEFAULT NULL COMMENT 'Worker地址（ip:port）',
    `status`                TINYINT      NOT NULL DEFAULT 0 COMMENT '执行状态: 0=等待 1=分发中 2=运行中 3=成功 4=失败 5=超时 6=取消 7=分发失败',
    `job_param`             TEXT         DEFAULT NULL COMMENT '执行时任务参数快照',
    `trigger_time`          BIGINT       NOT NULL DEFAULT 0 COMMENT '触发时间（毫秒时间戳）',
    `start_time`            BIGINT       NOT NULL DEFAULT 0 COMMENT '开始执行时间（毫秒时间戳）',
    `end_time`              BIGINT       NOT NULL DEFAULT 0 COMMENT '执行结束时间（毫秒时间戳）',
    `result`                VARCHAR(2048) DEFAULT NULL COMMENT '执行结果摘要',
    `retry_attempt`         INT          NOT NULL DEFAULT 0 COMMENT '当前重试次数',
    `create_time`           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`log_id`, `create_time`),
    INDEX `idx_job_trigger` (`job_id`, `trigger_time`),
    INDEX `idx_status_time` (`status`, `create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '任务执行日志表'
    PARTITION BY RANGE (TO_DAYS(`create_time`)) (
    PARTITION `p_init` VALUES LESS THAN (TO_DAYS('2026-01-01')),
    PARTITION `p202601` VALUES LESS THAN (TO_DAYS('2026-02-01')),
    PARTITION `p202602` VALUES LESS THAN (TO_DAYS('2026-03-01')),
    PARTITION `p202603` VALUES LESS THAN (TO_DAYS('2026-04-01')),
    PARTITION `p202604` VALUES LESS THAN (TO_DAYS('2026-05-01')),
    PARTITION `p202605` VALUES LESS THAN (TO_DAYS('2026-06-01')),
    PARTITION `p202606` VALUES LESS THAN (TO_DAYS('2026-07-01')),
    PARTITION `p202607` VALUES LESS THAN (TO_DAYS('2026-08-01')),
    PARTITION `p202608` VALUES LESS THAN (TO_DAYS('2026-09-01')),
    PARTITION `p202609` VALUES LESS THAN (TO_DAYS('2026-10-01')),
    PARTITION `p202610` VALUES LESS THAN (TO_DAYS('2026-11-01')),
    PARTITION `p202611` VALUES LESS THAN (TO_DAYS('2026-12-01')),
    PARTITION `p202612` VALUES LESS THAN (TO_DAYS('2027-01-01')),
    PARTITION `p_future` VALUES LESS THAN MAXVALUE
    );

-- =============================================
-- 执行日志详情表（内容与元数据分离，避免污染主表）
-- =============================================
CREATE TABLE IF NOT EXISTS `z_execution_log_content` (
    `log_id`       BIGINT   NOT NULL COMMENT '日志ID（与 z_execution_log.log_id 关联）',
    `log_content`  MEDIUMTEXT DEFAULT NULL COMMENT '完整执行输出内容',
    `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`log_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '执行日志详情表';

-- =============================================
-- Worker 节点表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_worker_node` (
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `app_name`            VARCHAR(128) NOT NULL COMMENT '应用名',
    `address`             VARCHAR(64)  NOT NULL COMMENT 'Worker地址（ip:port）',
    `handler_names`       TEXT         DEFAULT NULL COMMENT '处理器名称列表（逗号分隔）',
    `status`              TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=在线 2=疑似离线 3=离线',
    `cpu_usage`           DOUBLE       NOT NULL DEFAULT 0 COMMENT 'CPU使用率',
    `memory_usage`        DOUBLE       NOT NULL DEFAULT 0 COMMENT '内存使用率',
    `running_task_count`  INT          NOT NULL DEFAULT 0 COMMENT '运行中任务数',
    `queued_task_count`   INT          NOT NULL DEFAULT 0 COMMENT '队列任务数',
    `version`             VARCHAR(32)  DEFAULT NULL COMMENT 'Worker版本',
    `last_heartbeat_time` DATETIME     DEFAULT NULL COMMENT '最后心跳时间',
    `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_address` (`address`),
    INDEX `idx_app_status` (`app_name`, `status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = 'Worker节点表';

-- =============================================
-- 分布式锁表（用于 Leader 选举）
-- =============================================
CREATE TABLE IF NOT EXISTS `z_distributed_lock` (
    `lock_name`   VARCHAR(64)  NOT NULL COMMENT '锁名称',
    `owner`       VARCHAR(128) NOT NULL COMMENT '锁持有者（serverNodeId）',
    `expire_time` DATETIME     NOT NULL COMMENT '过期时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`lock_name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '分布式锁表';

-- =============================================
-- 工作流定义表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_workflow` (
    `workflow_id`       BIGINT       NOT NULL COMMENT '工作流ID（雪花算法）',
    `app_name`          VARCHAR(128) NOT NULL COMMENT '所属应用名',
    `name`              VARCHAR(256) NOT NULL COMMENT '工作流名称',
    `description`       VARCHAR(512) DEFAULT NULL COMMENT '描述',
    `dag_json`          MEDIUMTEXT   NOT NULL COMMENT 'DAG 定义（JSON，包含 nodes 和 edges）',
    `trigger_type`      TINYINT      DEFAULT 5 COMMENT '触发类型（同任务表）',
    `trigger_expr`      VARCHAR(128) DEFAULT NULL COMMENT '触发表达式',
    `status`            TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1=启用 2=禁用',
    `next_trigger_time` BIGINT       NOT NULL DEFAULT 0 COMMENT '下次触发时间',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`workflow_id`),
    INDEX `idx_app_status` (`app_name`, `status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '工作流定义表';

-- =============================================
-- 工作流执行实例表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_workflow_instance` (
    `instance_id`   BIGINT    NOT NULL COMMENT '实例ID（雪花算法）',
    `workflow_id`   BIGINT    NOT NULL COMMENT '工作流ID',
    `status`        TINYINT   NOT NULL DEFAULT 0 COMMENT '状态: 0=运行中 1=成功 2=失败 3=取消',
    `dag_snapshot`  MEDIUMTEXT NOT NULL COMMENT '触发时的 DAG 快照（JSON）',
    `node_states`   MEDIUMTEXT DEFAULT NULL COMMENT '各节点执行状态（JSON: nodeId -> {status, logId, result}）',
    `trigger_time`  BIGINT    NOT NULL COMMENT '触发时间（毫秒时间戳）',
    `start_time`    BIGINT    NOT NULL DEFAULT 0 COMMENT '开始时间（毫秒时间戳）',
    `end_time`      BIGINT    NOT NULL DEFAULT 0 COMMENT '结束时间（毫秒时间戳）',
    `create_time`   DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`instance_id`),
    INDEX `idx_workflow_trigger` (`workflow_id`, `trigger_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '工作流执行实例表';

-- =============================================
-- 管理员用户表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_user` (
    `user_id`       BIGINT       NOT NULL COMMENT '用户ID（雪花算法）',
    `username`      VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password_hash` VARCHAR(256) NOT NULL COMMENT '密码哈希（BCrypt）',
    `role`          VARCHAR(32)  NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN=超级管理员, USER=普通用户',
    `enabled`       TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE INDEX `uk_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '管理员用户表';

-- =============================================
-- 告警规则表
-- =============================================
CREATE TABLE IF NOT EXISTS `z_alert_rule` (
    `rule_id`         BIGINT       NOT NULL COMMENT '规则ID（雪花算法）',
    `name`            VARCHAR(128) NOT NULL COMMENT '规则名称',
    `app_name`        VARCHAR(128) DEFAULT NULL COMMENT '监控应用（null=全局）',
    `job_id`          BIGINT       DEFAULT 0 COMMENT '监控任务（0=不限具体任务）',
    `condition_type`  TINYINT      NOT NULL COMMENT '告警条件: 1=连续失败N次 2=执行超时 3=Worker离线',
    `threshold`       INT          NOT NULL DEFAULT 1 COMMENT '触发阈值',
    `channel`         VARCHAR(32)  NOT NULL COMMENT '告警渠道: WEBHOOK EMAIL DINGTALK SLACK',
    `channel_config`  TEXT         DEFAULT NULL COMMENT '渠道配置（JSON）',
    `enabled`         TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`rule_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = '告警规则表';

-- =============================================
-- 初始数据：默认管理员账号（密码: zschedule123）
-- =============================================
INSERT IGNORE INTO `z_user` (`user_id`, `username`, `password_hash`, `role`, `enabled`)
VALUES (1, 'admin',
        '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2',
        'ADMIN', 1);

-- 初始化 Leader 锁记录
INSERT IGNORE INTO `z_distributed_lock` (`lock_name`, `owner`, `expire_time`)
VALUES ('zschedule:leader', 'none', '2020-01-01 00:00:00');
