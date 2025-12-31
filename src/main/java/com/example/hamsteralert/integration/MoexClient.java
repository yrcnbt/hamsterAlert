package com.example.hamsteralert.integration;

import com.example.hamsteralert.dto.FutoiResponseDto;
import com.example.hamsteralert.model.Ticker;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class MoexClient {

    @Autowired
    private WebClient moexWebClient;
    @Value("${moex.url.futoi}")
    private String futoiUrl;
    @Value("${moex.apiKey}")
    private String apiKey;

    public Mono<FutoiResponseDto> getFutoiInfoForOneTicket(Ticker ticker) {
        return moexWebClient.get()
                .uri(futoiUrl + "/" + ticker.name() + ".json?date=" + LocalDate.now())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .retrieve()
                .bodyToMono(FutoiResponseDto.class);
    }

    public Mono<FutoiResponseDto> getFutoiInfoForEveryoneTickers() {
        return moexWebClient.get()
                .uri(futoiUrl + ".json?date=" + LocalDate.now())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .retrieve()
                .bodyToMono(FutoiResponseDto.class);
    }
}