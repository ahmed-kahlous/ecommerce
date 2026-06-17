package ecommerce.ecommerceapp.config;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.*;

@Configuration
@EnableAsync
@EnableScheduling // also enables the @Scheduled batch job in batch 6
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Bounded executor = capacity control for background work. corePoolSize threads
     * stay warm; the queue absorbs bursts; beyond maxPoolSize + queue capacity the
     * CallerRunsPolicy throttles producers by running the task on the calling thread
     * instead of unboundedly spawning threads or dropping work. This protects the JVM
     * under a 100+ concurrent-user checkout storm.
     */
    @Bean(name = "asyncExecutor")
    public ThreadPoolTaskExecutor asyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(16);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("async-task-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Override
    public Executor getAsyncExecutor() {
        return asyncExecutor();
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        // Async methods are void; uncaught exceptions are logged, not propagated.
        return new SimpleAsyncUncaughtExceptionHandler();
    }
}
