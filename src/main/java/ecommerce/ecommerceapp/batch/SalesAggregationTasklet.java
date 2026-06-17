package ecommerce.ecommerceapp.batch;

import ecommerce.ecommerceapp.domain.*;
import ecommerce.ecommerceapp.repository.*;
import org.slf4j.*;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Component
public class SalesAggregationTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(SalesAggregationTasklet.class);

    private final OrderRepository orderRepository;
    private final DailySalesReportRepository reportRepository;

    public SalesAggregationTasklet(OrderRepository orderRepository,
                                   DailySalesReportRepository reportRepository) {
        this.orderRepository = orderRepository;
        this.reportRepository = reportRepository;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        // Aggregate the PREVIOUS full day [00:00, next 00:00).
        LocalDate day = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        Instant start = day.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = day.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<Order> orders = orderRepository.findByCreatedAtBetween(start, end);

        BigDecimal revenue = orders.stream()
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DailySalesReport report = new DailySalesReport(day, orders.size(), revenue);
        reportRepository.save(report);

        log.info("[batch] Daily sales report for {}: {} orders, revenue {}",
                day, orders.size(), revenue);
        return RepeatStatus.FINISHED;
    }
}
