package com.skillbox.cryptobot.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Клиент API Binance: возвращает среднюю стоимость биткоина в USD.
 */
@Service
@Slf4j
public class BinanceClient {

    private static final int CONNECT_TIMEOUT_MILLIS = 5_000;
    private static final int RESPONSE_TIMEOUT_MILLIS = 10_000;
    private static final String PRICE_FIELD = "price";

    private final String priceUri;
    private final ObjectMapper mapper;
    private final HttpClient httpClient;

    public BinanceClient(@Value("${binance.api.getPrice}") String uri) {
        this.priceUri = uri;
        this.mapper = new ObjectMapper();
        this.httpClient = HttpClientBuilder.create()
                .setSSLHostnameVerifier(new NoopHostnameVerifier())
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setConnectTimeout(CONNECT_TIMEOUT_MILLIS)
                        .setSocketTimeout(RESPONSE_TIMEOUT_MILLIS)
                        .build())
                .build();
    }

    /**
     * Запрашивает у Binance среднюю стоимость биткоина.
     *
     * @return стоимость биткоина в USD
     * @throws IOException если запрос не выполнен или ответ не содержит корректной цены
     */
    public double getBitcoinPrice() throws IOException {
        log.info("Performing client call to binanceApi to get bitcoin price");
        HttpGet request = new HttpGet(priceUri);
        try (CloseableHttpResponse response = (CloseableHttpResponse) httpClient.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = response.getEntity() == null
                    ? ""
                    : EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            if (statusCode != HttpStatus.SC_OK) {
                throw new IOException("Binance API вернул код ответа " + statusCode
                        + ": " + responseBody);
            }
            return parsePrice(responseBody);
        } catch (IOException e) {
            log.error("Error while getting price from binance", e);
            throw e;
        }
    }

    private double parsePrice(String responseBody) throws IOException {
        JsonNode priceNode = mapper.readTree(responseBody).path(PRICE_FIELD);
        double price = priceNode.asDouble();
        if (price <= 0) {
            throw new IOException("В ответе Binance API нет корректной цены: " + responseBody);
        }
        return price;
    }
}
