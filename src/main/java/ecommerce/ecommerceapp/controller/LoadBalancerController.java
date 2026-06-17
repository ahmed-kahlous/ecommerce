package ecommerce.ecommerceapp.controller;

import ecommerce.ecommerceapp.loadbalancer.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loadbalancer")
public class LoadBalancerController {

    private final LoadBalancer loadBalancer;

    public LoadBalancerController(LoadBalancer loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    public record NodeStat(String id, int activeConnections, long totalHandled) { }

    @GetMapping("/stats")
    public List<NodeStat> stats() {
        return loadBalancer.getNodes().stream()
                .map(n -> new NodeStat(n.getId(), n.getActiveConnections(), n.getTotalHandled()))
                .toList();
    }

    @PostMapping("/strategy/{strategy}")
    public String setStrategy(@PathVariable String strategy) {
        loadBalancer.setStrategy(LoadBalancer.Strategy.valueOf(strategy.toUpperCase()));
        return "Strategy set to " + strategy.toUpperCase();
    }
}
