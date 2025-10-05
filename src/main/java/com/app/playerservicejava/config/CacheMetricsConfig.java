package com.app.playerservicejava.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheMetricsConfig {

    @Bean
    public Counter cacheHitsCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.hits.custom")
                .description("Number of cache hits")
                .register(meterRegistry);
    }

    @Bean
    public Counter cacheMissesCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.misses.custom")
                .description("Number of cache misses")
                .register(meterRegistry);
    }

    @Bean
    public Counter cachePutsCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.puts.custom")
                .description("Number of cache puts")
                .register(meterRegistry);
    }

    @Bean
    public Counter cacheEvictionsCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.evictions.custom")
                .description("Number of cache evictions")
                .register(meterRegistry);
    }
}
