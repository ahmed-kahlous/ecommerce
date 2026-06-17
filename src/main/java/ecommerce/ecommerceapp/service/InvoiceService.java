package ecommerce.ecommerceapp.service;

import ecommerce.ecommerceapp.domain.Order;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);

    /**
     * Invoice generation is CPU/IO work that the buyer shouldn't wait on. Running it on
     * the "asyncExecutor" pool decouples it from the HTTP request thread, so checkout
     * responds immediately while the invoice is produced in the background.
     */
    @Async("asyncExecutor")
    public void generateInvoice(Order order) {
        try {
            // Simulate document rendering cost.
            Thread.sleep(200);
            log.info("[invoice] Generated invoice for order {} (total={}) on thread {}",
                    order.getId(), order.getTotal(), Thread.currentThread().getName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[invoice] Interrupted generating invoice for order {}", order.getId());
        }
    }
}
