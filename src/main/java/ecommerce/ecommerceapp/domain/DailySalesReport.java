package ecommerce.ecommerceapp.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "daily_sales_report",
        uniqueConstraints = @UniqueConstraint(columnNames = "report_date"))
public class DailySalesReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(nullable = false)
    private long orderCount;

    @Column(nullable = false)
    private BigDecimal totalRevenue;

    public DailySalesReport() { }

    public DailySalesReport(LocalDate reportDate, long orderCount, BigDecimal totalRevenue) {
        this.reportDate = reportDate;
        this.orderCount = orderCount;
        this.totalRevenue = totalRevenue;
    }

    public Long getId() { return id; }
    public LocalDate getReportDate() { return reportDate; }
    public long getOrderCount() { return orderCount; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
}
