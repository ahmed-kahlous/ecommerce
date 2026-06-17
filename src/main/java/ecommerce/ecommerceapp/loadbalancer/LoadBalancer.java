package ecommerce.ecommerceapp.loadbalancer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class LoadBalancer {

    public enum Strategy { ROUND_ROBIN, LEAST_CONNECTIONS }

    private final List<ServerNode> nodes = new ArrayList<>();
    private final AtomicInteger roundRobinCursor = new AtomicInteger(0);
    private volatile Strategy strategy = Strategy.ROUND_ROBIN;

    public LoadBalancer(@Value("${app.lb.node-count:3}") int nodeCount) {
        for (int i = 1; i <= Math.max(1, nodeCount); i++) {
            nodes.add(new ServerNode("node-" + i));
        }
    }

    public void setStrategy(Strategy strategy) { this.strategy = strategy; }

    /**
     * Picks a node per the active strategy. ROUND_ROBIN uses an atomic cursor with
     * modulo so concurrent callers each get the next index without locking. LEAST_
     * CONNECTIONS scans for the node with the fewest active connections — a snapshot
     * read; under racing it may be slightly stale, which is acceptable for a simulator
     * and avoids a global lock on the hot path.
     */
    public ServerNode pick() {
        if (strategy == Strategy.LEAST_CONNECTIONS) {
            return nodes.stream()
                    .min(Comparator.comparingInt(ServerNode::getActiveConnections))
                    .orElseThrow();
        }
        int idx = Math.floorMod(roundRobinCursor.getAndIncrement(), nodes.size());
        return nodes.get(idx);
    }

    public List<ServerNode> getNodes() {
        return Collections.unmodifiableList(nodes);
    }
}
