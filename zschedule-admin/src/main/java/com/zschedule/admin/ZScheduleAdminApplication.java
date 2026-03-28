package com.zschedule.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ZSchedule Admin 后台管理服务启动类
 *
 * @author zschedule
 * @since 1.0.0
 */
@SpringBootApplication
public class ZScheduleAdminApplication {

    private static final Logger logger = LoggerFactory.getLogger(ZScheduleAdminApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ZScheduleAdminApplication.class, args);
        logger.info("=================================================");
        logger.info("  ZSchedule Admin 启动成功");
        logger.info("  访问地址: http://localhost:8081");
        logger.info("  默认账号: admin / zschedule123");
        logger.info("=================================================");
    }
}
