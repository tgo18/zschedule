package com.zschedule.worker.executor;

import com.zschedule.common.exception.JobHandlerNotFoundException;
import com.zschedule.common.model.JobResult;
import com.zschedule.worker.annotation.ZJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 任务处理器注册与执行管理器
 * <p>
 * 启动时扫描 Spring Bean 中所有 {@link ZJob} 注解方法和 {@link JobHandler} 实现，
 * 维护 handlerName -> 可执行方法 的注册表。
 *
 * @author zschedule
 * @since 1.0.0
 */
@Component
public class JobExecutorManager {

    private static final Logger logger = LoggerFactory.getLogger(JobExecutorManager.class);

    /** handlerName -> 处理器包装（方法反射或接口实例）*/
    private final Map<String, HandlerWrapper> handlerRegistry = new ConcurrentHashMap<>(64);

    private final ApplicationContext applicationContext;

    public JobExecutorManager(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * Spring 容器刷新完成后调用，扫描注册所有处理器
     */
    public void scanAndRegister() {
        // 1. 扫描 @ZJob 注解方法
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            Class<?> clazz = bean.getClass();
            for (Method method : clazz.getMethods()) {
                ZJob annotation = method.getAnnotation(ZJob.class);
                if (annotation != null) {
                    String handlerName = annotation.value();
                    handlerRegistry.put(handlerName, new AnnotationHandlerWrapper(bean, method));
                    logger.info("[JobExecutorManager] 注册处理器（注解方式）: {} -> {}.{}",
                            handlerName, clazz.getSimpleName(), method.getName());
                }
            }
        }

        // 2. 扫描 JobHandler 接口实现（Bean 名称即为处理器名）
        Map<String, JobHandler> handlers = applicationContext.getBeansOfType(JobHandler.class);
        handlers.forEach((beanName, handler) -> {
            handlerRegistry.putIfAbsent(beanName, new InterfaceHandlerWrapper(handler));
            logger.info("[JobExecutorManager] 注册处理器（接口方式）: {}", beanName);
        });

        logger.info("[JobExecutorManager] 共注册 {} 个处理器", handlerRegistry.size());
    }

    /**
     * 执行任务处理器
     *
     * @param handlerName 处理器名称
     * @param context     执行上下文
     * @return 执行结果
     * @throws JobHandlerNotFoundException 处理器不存在时抛出
     */
    public JobResult execute(String handlerName, JobContext context) {
        HandlerWrapper wrapper = handlerRegistry.get(handlerName);
        if (wrapper == null) {
            throw new JobHandlerNotFoundException(handlerName);
        }
        try {
            return wrapper.invoke(context);
        } catch (JobHandlerNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("[JobExecutorManager] 处理器执行异常，handlerName={}", handlerName, e);
            return JobResult.failed(e);
        }
    }

    /**
     * 获取已注册的所有处理器名称
     *
     * @return 处理器名称列表，不为 null
     */
    public List<String> getRegisteredHandlerNames() {
        return new ArrayList<>(handlerRegistry.keySet());
    }

    /**
     * 是否存在指定处理器
     *
     * @param handlerName 处理器名称
     * @return true 表示已注册
     */
    public boolean hasHandler(String handlerName) {
        return handlerRegistry.containsKey(handlerName);
    }

    // ==================== 内部处理器包装 ====================

    private interface HandlerWrapper {
        JobResult invoke(JobContext context) throws Exception;
    }

    private static class AnnotationHandlerWrapper implements HandlerWrapper {
        private final Object bean;
        private final Method method;

        AnnotationHandlerWrapper(Object bean, Method method) {
            this.bean = bean;
            this.method = method;
            method.setAccessible(true);
        }

        @Override
        public JobResult invoke(JobContext context) throws Exception {
            Object result = method.invoke(bean, context);
            if (result instanceof JobResult jobResult) {
                return jobResult;
            }
            return JobResult.success();
        }
    }

    private static class InterfaceHandlerWrapper implements HandlerWrapper {
        private final JobHandler handler;

        InterfaceHandlerWrapper(JobHandler handler) {
            this.handler = handler;
        }

        @Override
        public JobResult invoke(JobContext context) throws Exception {
            return handler.execute(context);
        }
    }
}
