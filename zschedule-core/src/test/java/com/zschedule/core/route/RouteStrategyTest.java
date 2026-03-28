package com.zschedule.core.route;

import com.zschedule.common.model.TriggerContext;
import com.zschedule.common.model.WorkerInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 路由策略单元测试
 *
 * @author zschedule
 * @since 1.0.0
 */
class RouteStrategyTest {

    private List<WorkerInfo> workers;
    private TriggerContext context;

    @BeforeEach
    void setUp() {
        workers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            WorkerInfo worker = new WorkerInfo();
            worker.setAppName("test-app");
            worker.setAddress("192.168.1." + i + ":9091");
            worker.setCpuUsage(i * 0.1);
            worker.setMemoryUsage(i * 0.1);
            worker.setRunningTaskCount(i);
            worker.setStatus(1);
            workers.add(worker);
        }

        context = new TriggerContext();
        context.setJobId(1L);
        context.setJobParam("{\"key\":\"value\"}");
    }

    /**
     * 测试：轮询策略循环分配
     */
    @Test
    void roundRobinShouldDistributeEvenly() {
        RoundRobinRouteHandler handler = new RoundRobinRouteHandler();

        // 执行 8 次，每个 Worker 应被选中 2 次
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < 8; i++) {
            List<WorkerInfo> result = handler.route(workers, context);
            assertEquals(1, result.size());
            String addr = result.get(0).getAddress();
            counts.merge(addr, 1, Integer::sum);
        }

        assertEquals(4, counts.size(), "应轮询到所有 4 个 Worker");
        counts.values().forEach(count -> assertEquals(2, count, "每个 Worker 应被选中 2 次"));
    }

    /**
     * 测试：最低负载策略选择负载最低的 Worker
     */
    @Test
    void leastLoadShouldSelectLowestLoad() {
        LeastLoadRouteHandler handler = new LeastLoadRouteHandler();

        List<WorkerInfo> result = handler.route(workers, context);
        assertEquals(1, result.size());
        // 第一个 Worker 负载最低（cpuUsage=0.1, memoryUsage=0.1, runningTaskCount=1）
        assertEquals("192.168.1.1:9091", result.get(0).getAddress());
    }

    /**
     * 测试：一致性哈希相同参数路由到相同 Worker
     */
    @Test
    void consistentHashShouldBeStable() {
        ConsistentHashRouteHandler handler = new ConsistentHashRouteHandler();

        // 相同参数多次路由，结果应一致
        List<WorkerInfo> first = handler.route(workers, context);
        assertNotNull(first);
        assertEquals(1, first.size());

        for (int i = 0; i < 10; i++) {
            List<WorkerInfo> result = handler.route(workers, context);
            assertEquals(first.get(0).getAddress(), result.get(0).getAddress(),
                    "相同参数应路由到相同 Worker");
        }
    }

    /**
     * 测试：广播策略返回所有 Worker
     */
    @Test
    void broadcastShouldReturnAllWorkers() {
        BroadcastRouteHandler handler = new BroadcastRouteHandler();

        List<WorkerInfo> result = handler.route(workers, context);
        assertEquals(workers.size(), result.size(), "广播应返回全部 Worker");
    }

    /**
     * 测试：故障转移策略返回全部候选（供 Dispatcher 逐个尝试）
     */
    @Test
    void failoverShouldReturnAllCandidates() {
        FailoverRouteHandler handler = new FailoverRouteHandler();

        List<WorkerInfo> result = handler.route(workers, context);
        assertEquals(workers.size(), result.size(), "故障转移应返回全部候选 Worker");
    }

    /**
     * 测试：一致性哈希不同参数可路由到不同 Worker（分布均匀性验证）
     */
    @Test
    void consistentHashShouldDistributeAcrossWorkers() {
        ConsistentHashRouteHandler handler = new ConsistentHashRouteHandler();

        // 构造 100 个不同参数的请求
        java.util.Set<String> targetWorkers = new java.util.HashSet<>();
        for (int i = 0; i < 100; i++) {
            TriggerContext ctx = new TriggerContext();
            ctx.setJobId(1L);
            ctx.setJobParam("param-" + i);
            List<WorkerInfo> result = handler.route(workers, ctx);
            targetWorkers.add(result.get(0).getAddress());
        }

        // 100 个不同参数应能路由到多于 1 个 Worker（虚拟节点保证分布）
        assertTrue(targetWorkers.size() > 1, "不同参数应能路由到不同 Worker");
    }
}
