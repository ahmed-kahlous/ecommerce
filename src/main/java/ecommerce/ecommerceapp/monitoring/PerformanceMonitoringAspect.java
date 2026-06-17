package ecommerce.ecommerceapp.monitoring;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceMonitoringAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceMonitoringAspect.class);

    private final QueryCounter queryCounter;

    public PerformanceMonitoringAspect(QueryCounter queryCounter) {
        this.queryCounter = queryCounter;
    }

    // Pointcut: every public method on any @RestController in this app.
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerMethods() { }

    /**
     * Around advice on controllers: this is the request-level boundary. We reset the
     * query counter on entry and read it on exit, so the metric reflects exactly the
     * SQL this endpoint triggered. We also capture wall-clock time and heap delta.
     */
    @Around("controllerMethods()")
    public Object monitorEndpoint(ProceedingJoinPoint pjp) throws Throwable {
        queryCounter.reset();
        Runtime rt = Runtime.getRuntime();
        long memBefore = rt.totalMemory() - rt.freeMemory();
        long startNs = System.nanoTime();

        try {
            return pjp.proceed();
        } finally {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            long memAfter = rt.totalMemory() - rt.freeMemory();
            long memDeltaKb = (memAfter - memBefore) / 1024;
            int queries = queryCounter.get();

            String endpoint = pjp.getSignature().getDeclaringType().getSimpleName()
                    + "." + pjp.getSignature().getName();

            log.info("[perf] endpoint={} timeMs={} queries={} heapDeltaKb={} thread={}",
                    endpoint, elapsedMs, queries, memDeltaKb, Thread.currentThread().getName());

            // Cleanup ThreadLocal so the pooled request thread doesn't leak counts.
            queryCounter.clear();
        }
    }

    // Secondary aspect: warn on slow service-layer calls to help pinpoint bottlenecks.
    @Around("execution(* ecommerce.ecommerceapp.service..*(..))")
    public Object monitorService(ProceedingJoinPoint pjp) throws Throwable {
        long startNs = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            if (elapsedMs > 100) { // threshold; tune per SLA
                log.warn("[perf-slow] {}.{} took {}ms",
                        pjp.getSignature().getDeclaringType().getSimpleName(),
                        pjp.getSignature().getName(), elapsedMs);
            }
        }
    }
}
