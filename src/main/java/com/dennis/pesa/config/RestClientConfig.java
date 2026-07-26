package com.dennis.pesa.config;


import com.dennis.pesa.client.TiaraConnectClient;
import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;


@Configuration
@RequiredArgsConstructor
public class RestClientConfig {
    private static final int CONNECT_TIMEOUT_SECONDS = 5;
    private static final int READ_TIMEOUT_SECONDS = 10;
    private static final int MAX_TOTAL_CONNECTIONS = 100;
    private static final int MAX_CONNECTIONS_PER_ROUTE = 20;
    private static final int SOCKET_TIMEOUT_SECONDS = 5;
    private static final int CONNECTION_TTL_MINUTES = 5;
    private static final int IDLE_CONNECTION_EVICTION_SECONDS = 30;

    @Value("${tiara.baseurl:https://api2.tiaraconnect.io}")
    private String tiaraBaseUrl;

    @Bean
    public CloseableHttpClient httpClient() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(MAX_TOTAL_CONNECTIONS);
        connectionManager.setDefaultMaxPerRoute(MAX_CONNECTIONS_PER_ROUTE);
        connectionManager.setDefaultConnectionConfig(ConnectionConfig.custom()
                .setSocketTimeout(Timeout.ofSeconds(SOCKET_TIMEOUT_SECONDS))
                .setTimeToLive(Timeout.ofMinutes(CONNECTION_TTL_MINUTES))
                .setConnectTimeout(Timeout.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .build());

        RequestConfig requestConfig = RequestConfig.custom()
                .setResponseTimeout(Timeout.ofSeconds(READ_TIMEOUT_SECONDS))
                .setRedirectsEnabled(true)
                .build();

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections()
                .evictIdleConnections(Timeout.ofSeconds(IDLE_CONNECTION_EVICTION_SECONDS))
                .build();
    }

    private HttpComponentsClientHttpRequestFactory createRequestFactory() {
        return new HttpComponentsClientHttpRequestFactory(httpClient());
    }

    @Bean
    public RestClient tiaraRestClient() {
        return RestClient.builder()
                .baseUrl(this.tiaraBaseUrl)
                .requestFactory(createRequestFactory())
                .build();
    }

    @Bean
    public HttpServiceProxyFactory tiaraServiceProxyFactory(
            @Qualifier("tiaraRestClient") RestClient tiaraRestClient) {
        RestClientAdapter adapter = RestClientAdapter.create(tiaraRestClient);
        return HttpServiceProxyFactory.builderFor(adapter).build();
    }

    @Bean
    public TiaraConnectClient tiaraClient(
            @Qualifier("tiaraServiceProxyFactory") HttpServiceProxyFactory tiaraServiceProxyFactory) {
        return tiaraServiceProxyFactory.createClient(TiaraConnectClient.class);
    }
}
