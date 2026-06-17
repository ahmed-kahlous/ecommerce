package ecommerce.ecommerceapp.monitoring;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.*;

import javax.sql.DataSource;
import java.lang.reflect.*;
import java.sql.*;

@Configuration
public class CountingDataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSource realDataSource() {
        return DataSourceBuilder.create().build();
    }

    /**
     * Wraps the real DataSource in a dynamic proxy. Every Connection it hands out is
     * itself proxied so that prepareStatement/createStatement increments the per-request
     * QueryCounter. This gives the AOP layer an accurate query-count metric without
     * touching business code. The proxy is thread-safe because it only delegates and
     * the counter itself is ThreadLocal.
     */
    @Bean
    @Primary
    public DataSource dataSource(DataSource realDataSource, QueryCounter queryCounter) {
        return (DataSource) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{DataSource.class},
                (proxy, method, args) -> {
                    Object result = method.invoke(realDataSource, args);
                    if (result instanceof Connection conn) {
                        return wrapConnection(conn, queryCounter);
                    }
                    return result;
                });
    }

    private Connection wrapConnection(Connection conn, QueryCounter counter) {
        return (Connection) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.equals("prepareStatement") || name.equals("createStatement")
                            || name.equals("prepareCall")) {
                        counter.increment(); // count each statement created this request
                    }
                    return method.invoke(conn, args);
                });
    }
}
