package ecommerce.ecommerceapp.ratelimit;

import org.springframework.context.annotation.*;

import java.util.concurrent.Semaphore;

@Configuration
public class ThrottleConfig {

    /**
     * Global throttle for the checkout path. A fair Semaphore caps how many checkouts
     * execute concurrently, independent of how many HTTP threads arrive. We size this
     * at/under the Hikari pool (20) so checkout never queues for DB connections behind
     * its own siblings — excess requests wait at the semaphore instead, giving cleaner
     * backpressure than letting them all pile onto the connection pool.
     */
    @Bean
    public Semaphore checkoutThrottle() {
        return new Semaphore(15, true); // fair = FIFO, avoids starvation under load
    }
}
