package com.zschedule.starter;

import com.zschedule.worker.config.WorkerProperties;
import com.zschedule.worker.executor.JobExecutorManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

/**
 * ZSchedule Worker 自动配置
 * <p>
 * 引入 {@code zschedule-spring-boot-starter} 依赖后，只需在 application.yml 中配置：
 * <pre>
 * zschedule:
 *   worker:
 *     app-name: my-app
 *     server-addresses: zschedule-server:9090
 * </pre>
 * 即可自动完成 Worker 注册、心跳、处理器扫描等初始化工作。
 *
 * @author zschedule
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnProperty(prefix = "zschedule.worker", name = "app-name")
@EnableConfigurationProperties(WorkerProperties.class)
public class ZScheduleAutoConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(ZScheduleAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public JobExecutorManager jobExecutorManager(ApplicationContext applicationContext) {
        return new JobExecutorManager(applicationContext);
    }

    /**
     * Spring 容器刷新完成后，触发处理器扫描
     */
    @EventListener(ContextRefreshedEvent.class)
    public void onContextRefreshed(ContextRefreshedEvent event) {
        JobExecutorManager manager = event.getApplicationContext().getBean(JobExecutorManager.class);
        manager.scanAndRegister();
        logger.info("[ZScheduleAutoConfiguration] Worker 处理器扫描完成");
    }
}
