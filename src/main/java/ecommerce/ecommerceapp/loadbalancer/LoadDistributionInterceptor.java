package ecommerce.ecommerceapp.loadbalancer;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoadDistributionInterceptor implements HandlerInterceptor {

    private static final String NODE_ATTR = "lb.node";

    private final LoadBalancer loadBalancer;

    public LoadDistributionInterceptor(LoadBalancer loadBalancer) {
        this.loadBalancer = loadBalancer;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        ServerNode node = loadBalancer.pick();
        node.acquire(); // count this request against the chosen node
        request.setAttribute(NODE_ATTR, node);
        // Expose the routing decision so clients/tests can verify distribution.
        response.setHeader("X-Served-By", node.getId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object node = request.getAttribute(NODE_ATTR);
        if (node instanceof ServerNode sn) {
            sn.release(); // request done -> free the connection slot
        }
    }
}
