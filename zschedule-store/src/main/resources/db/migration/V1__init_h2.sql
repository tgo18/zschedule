-- ZSchedule H2 初始化 DDL（用于开发测试，语法与 MySQL 有差异）
-- Version: 1.0.0

CREATE TABLE IF NOT EXISTS z_job (
    job_id              BIGINT       NOT NULL,
    app_name            VARCHAR(128) NOT NULL,
    job_name            VARCHAR(256) NOT NULL,
    description         VARCHAR(512),
    handler_name        VARCHAR(256) NOT NULL,
    trigger_type        TINYINT      NOT NULL DEFAULT 1,
    trigger_expr        VARCHAR(128),
    misfire_policy      TINYINT      NOT NULL DEFAULT 2,
    route_strategy      TINYINT      NOT NULL DEFAULT 3,
    job_param           CLOB,
    max_retry_count     INT          NOT NULL DEFAULT 0,
    retry_interval_ms   BIGINT       NOT NULL DEFAULT 3000,
    timeout_ms          BIGINT       NOT NULL DEFAULT 0,
    log_policy          TINYINT      NOT NULL DEFAULT 1,
    log_sample_rate     INT          NOT NULL DEFAULT 1,
    status              TINYINT      NOT NULL DEFAULT 1,
    next_trigger_time   BIGINT       NOT NULL DEFAULT 0,
    last_trigger_time   BIGINT       NOT NULL DEFAULT 0,
    assigned_slot       INT          NOT NULL DEFAULT -1,
    create_time         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (job_id)
);
CREATE INDEX IF NOT EXISTS idx_job_app_status ON z_job (app_name, status);
CREATE INDEX IF NOT EXISTS idx_job_slot_trigger ON z_job (assigned_slot, status, next_trigger_time);

CREATE TABLE IF NOT EXISTS z_execution_log (
    log_id                BIGINT      NOT NULL,
    job_id                BIGINT      NOT NULL,
    workflow_instance_id  BIGINT      NOT NULL DEFAULT 0,
    worker_address        VARCHAR(64),
    status                TINYINT     NOT NULL DEFAULT 0,
    job_param             CLOB,
    trigger_time          BIGINT      NOT NULL DEFAULT 0,
    start_time            BIGINT      NOT NULL DEFAULT 0,
    end_time              BIGINT      NOT NULL DEFAULT 0,
    result                VARCHAR(2048),
    retry_attempt         INT         NOT NULL DEFAULT 0,
    create_time           TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id)
);
CREATE INDEX IF NOT EXISTS idx_log_job_trigger ON z_execution_log (job_id, trigger_time);
CREATE INDEX IF NOT EXISTS idx_log_status ON z_execution_log (status, create_time);

CREATE TABLE IF NOT EXISTS z_execution_log_content (
    log_id      BIGINT    NOT NULL,
    log_content CLOB,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id)
);

CREATE TABLE IF NOT EXISTS z_worker_node (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    app_name            VARCHAR(128) NOT NULL,
    address             VARCHAR(64)  NOT NULL,
    handler_names       CLOB,
    status              TINYINT      NOT NULL DEFAULT 1,
    cpu_usage           DOUBLE       NOT NULL DEFAULT 0,
    memory_usage        DOUBLE       NOT NULL DEFAULT 0,
    running_task_count  INT          NOT NULL DEFAULT 0,
    queued_task_count   INT          NOT NULL DEFAULT 0,
    version             VARCHAR(32),
    last_heartbeat_time TIMESTAMP,
    create_time         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE (address)
);

CREATE TABLE IF NOT EXISTS z_distributed_lock (
    lock_name   VARCHAR(64)  NOT NULL,
    owner       VARCHAR(128) NOT NULL,
    expire_time TIMESTAMP    NOT NULL,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (lock_name)
);

CREATE TABLE IF NOT EXISTS z_workflow (
    workflow_id       BIGINT       NOT NULL,
    app_name          VARCHAR(128) NOT NULL,
    name              VARCHAR(256) NOT NULL,
    description       VARCHAR(512),
    dag_json          CLOB         NOT NULL,
    trigger_type      TINYINT      DEFAULT 5,
    trigger_expr      VARCHAR(128),
    status            TINYINT      NOT NULL DEFAULT 1,
    next_trigger_time BIGINT       NOT NULL DEFAULT 0,
    create_time       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (workflow_id)
);

CREATE TABLE IF NOT EXISTS z_workflow_instance (
    instance_id   BIGINT    NOT NULL,
    workflow_id   BIGINT    NOT NULL,
    status        TINYINT   NOT NULL DEFAULT 0,
    dag_snapshot  CLOB      NOT NULL,
    node_states   CLOB,
    trigger_time  BIGINT    NOT NULL,
    start_time    BIGINT    NOT NULL DEFAULT 0,
    end_time      BIGINT    NOT NULL DEFAULT 0,
    create_time   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (instance_id)
);

CREATE TABLE IF NOT EXISTS z_user (
    user_id       BIGINT       NOT NULL,
    username      VARCHAR(64)  NOT NULL,
    password_hash VARCHAR(256) NOT NULL,
    role          VARCHAR(32)  NOT NULL DEFAULT 'USER',
    enabled       TINYINT      NOT NULL DEFAULT 1,
    create_time   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS z_alert_rule (
    rule_id        BIGINT       NOT NULL,
    name           VARCHAR(128) NOT NULL,
    app_name       VARCHAR(128),
    job_id         BIGINT       DEFAULT 0,
    condition_type TINYINT      NOT NULL,
    threshold      INT          NOT NULL DEFAULT 1,
    channel        VARCHAR(32)  NOT NULL,
    channel_config CLOB,
    enabled        TINYINT      NOT NULL DEFAULT 1,
    create_time    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (rule_id)
);

-- 默认管理员（密码: zschedule123）
MERGE INTO z_user (user_id, username, password_hash, role, enabled)
KEY (user_id)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'ADMIN', 1);

MERGE INTO z_distributed_lock (lock_name, owner, expire_time)
KEY (lock_name)
VALUES ('zschedule:leader', 'none', '2020-01-01 00:00:00');
