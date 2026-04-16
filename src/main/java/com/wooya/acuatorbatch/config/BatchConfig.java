package com.wooya.acuatorbatch.config;

import com.wooya.acuatorbatch.common.TimeProvider;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
@EnableConfigurationProperties({BatchProperties.class, ActuatorProperties.class})
public class BatchConfig {

    @Bean
    public TimeProvider timeProvider() {
        return Instant::now;
    }

    @Bean(destroyMethod = "shutdown")
    public ExecutorService batchExecutorService(BatchProperties batchProperties) {
        return Executors.newFixedThreadPool(batchProperties.polling().maxConcurrency());
    }

    @Bean
    public WebClient actuatorWebClient(ActuatorProperties actuatorProperties) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, actuatorProperties.connectTimeoutMillis())
                .responseTimeout(Duration.ofMillis(actuatorProperties.responseTimeoutMillis()))
                .doOnConnected(connection ->
                        connection.addHandlerLast(
                                new ReadTimeoutHandler(actuatorProperties.responseTimeoutMillis(), java.util.concurrent.TimeUnit.MILLISECONDS)
                        )
                );

        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
