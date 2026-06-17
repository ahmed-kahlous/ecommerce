package ecommerce.ecommerceapp.loadbalancer;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Represents a simulated backend node. Counters are atomic because a single node is
 * touched concurrently by many request threads; AtomicInteger/AtomicLong give
 * lock-free, thread-safe increments without synchronizing the whole node.
 */
public class ServerNode {

    private final String id;
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final AtomicLong totalHandled = new AtomicLong(0);

    public ServerNode(String id) { this.id = id; }

    public String getId() { return id; }
    public int getActiveConnections() { return activeConnections.get(); }
    public long getTotalHandled() { return totalHandled.get(); }

    public void acquire() {
        activeConnections.incrementAndGet();
        totalHandled.incrementAndGet();
    }

    public void release() {
        activeConnections.decrementAndGet();
    }
}
