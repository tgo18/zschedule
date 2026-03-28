package com.zschedule.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ZSchedule Server 启动类
 *
 * @author zschedule
 * @since 1.0.0
 */
@SpringBootApplication
@EnableScheduling
public class ZScheduleServerApplication {

    private static final Logger logger = LoggerFactory.getLogger(ZScheduleServerApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ZScheduleServerApplication.class, args);
        logger.info("=================================================");
        logger.info("  ZSchedule Server 启动成功");
        logger.info("=================================================");
    }
}
