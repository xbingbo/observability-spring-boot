package io.github.xbingbo.observability.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.xbingbo.observability.filter.LogFilter;
import feign.Capability;
import feign.micrometer.MicrometerObservationCapability;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.Ordered;

@Configuration
@ConditionalOnWebApplication
@PropertySource("classpath:observability-defaults.properties")
public class ObservabilityAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ObservabilityAutoConfiguration.class);

    @Bean
    public FilterRegistrationBean<LogFilter> logFilterRegistration(
            ObjectMapper objectMapper) {
        FilterRegistrationBean<LogFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new LogFilter(objectMapper));
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.LOWEST_PRECEDENCE);
        registration.setName("logFilter");
        log.info("[observability] log filter initialized.");
        return registration;
    }

    @Bean
    @ConditionalOnMissingBean(MicrometerObservationCapability.class)
    @ConditionalOnClass(MicrometerObservationCapability.class)
    public Capability micrometerObservationCapability(ObservationRegistry registry) {
        log.info("[observability] micrometer observation capability initialized.");
        return new MicrometerObservationCapability(registry);
    }

}
