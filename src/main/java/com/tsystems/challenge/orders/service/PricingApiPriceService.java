package com.tsystems.challenge.orders.service;

import com.tsystems.challenge.orders.dto.PriceQuoteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class PricingApiPriceService implements PriceService {

    private final RestClient restClient;

    public PricingApiPriceService(@Value("${pricing.api.url}") String pricingApiUrl) {
        this.restClient = RestClient.builder().baseUrl(pricingApiUrl).build();
    }

    @Override
    public BigDecimal priceFor(String productId, String country, String currency) {
        try {


            PriceQuoteResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/prices/{productId}")
                            .queryParam("country", country)
                            .queryParam("currency", currency)
                            .build(productId))
                    .retrieve()
                    .body(PriceQuoteResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Pricing API returned an empty response"
                );
            }

            return new BigDecimal(response.amount());
        } catch (HttpClientErrorException e) {
            throw new PricingPermanentException("Pricing API rejected the request: HTTP " + e.getStatusCode());
        } catch (HttpServerErrorException e) {
            throw new PricingPermanentException("Pricing API server error: HTTP " + e.getStatusCode());
        } catch (ResourceAccessException e) {
            throw new PricingTemporaryException("Pricing API is unavailable");
        }
    }
}
