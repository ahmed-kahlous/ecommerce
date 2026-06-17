package ecommerce.ecommerceapp.repository;

import ecommerce.ecommerceapp.domain.DailySalesReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailySalesReportRepository extends JpaRepository<DailySalesReport, Long> { }
