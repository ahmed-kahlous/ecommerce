package ecommerce.ecommerceapp.batch;

import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.*;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    @Bean
    public Step salesAggregationStep(JobRepository jobRepository,
                                     PlatformTransactionManager txManager,
                                     SalesAggregationTasklet tasklet) {
        // Tasklet step: each run executes the aggregation once inside its own transaction,
        // managed by Spring Batch's JobRepository for restart/idempotency tracking.
        return new StepBuilder("salesAggregationStep", jobRepository)
                .tasklet(tasklet, txManager)
                .build();
    }

    @Bean
    public Job dailySalesJob(JobRepository jobRepository, Step salesAggregationStep) {
        return new JobBuilder("dailySalesJob", jobRepository)
                .start(salesAggregationStep)
                .build();
    }
}
