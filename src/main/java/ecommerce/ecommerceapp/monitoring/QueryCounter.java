package ecommerce.ecommerceapp.monitoring;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Per-request query counter. Bound to a ThreadLocal because each HTTP request is served
 * on one thread and we must NOT share counts across concurrent requests. The aspect
 * resets it at request entry and reads it at exit.
 */
@Component
public class QueryCounter {

    private final ThreadLocal<AtomicInteger> count = ThreadLocal.withInitial(() -> new AtomicInteger(0));

    public void reset() { count.get().set(0); }
    public void increment() { count.get().incrementAndGet(); }
    public int get() { return count.get().get(); }
    public void clear() { count.remove(); } // avoid ThreadLocal leak on pooled threads
}
