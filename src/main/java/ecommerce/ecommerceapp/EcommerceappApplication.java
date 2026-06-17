package ecommerce.ecommerceapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry // enables @Retryable on InventoryService.adjustOptimistic
public class EcommerceappApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceappApplication.class, args);
    }
}
