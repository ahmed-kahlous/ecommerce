package ecommerce.ecommerceapp.config;

import ecommerce.ecommerceapp.loadbalancer.LoadDistributionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoadDistributionInterceptor loadDistributionInterceptor;

    public WebMvcConfig(LoadDistributionInterceptor loadDistributionInterceptor) {
        this.loadDistributionInterceptor = loadDistributionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loadDistributionInterceptor).addPathPatterns("/api/**");
    }
}
