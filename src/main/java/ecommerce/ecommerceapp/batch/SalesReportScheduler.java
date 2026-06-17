package ecommerce.ecommerceapp.batch;

import org.slf4j.*;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SalesReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(SalesReportScheduler.class);

    private final JobLauncher jobLauncher;
    private final Job dailySalesJob;

    public SalesReportScheduler(JobLauncher jobLauncher, Job dailySalesJob) {
        this.jobLauncher = jobLauncher;
        this.dailySalesJob = dailySalesJob;
    }

    /**
     * Runs every day at 01:00 UTC. We pass a unique run.timestamp parameter so each
     * day's execution is a distinct JobInstance (Spring Batch refuses to re-run an
     * identical completed instance), which gives us idempotency + restartability.
     */
    @Scheduled(cron = "0 0 1 * * *", zone = "UTC")
    public void runDailySalesJob() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLong("run.timestamp", System.currentTimeMillis())
                    .toJobParameters();
            jobLauncher.run(dailySalesJob, params);
        } catch (Exception e) {
            log.error("[batch] Daily sales job failed", e);
        }
    }
}
