package com.botflix.service;

import com.botflix.dto.SugestaoFilme;
import com.botflix.dto.TmdbMovie;
import com.botflix.dto.TmdbSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class TmdbClient {

    private static final Logger log = LoggerFactory.getLogger(TmdbClient.class);

    private final RestClient restClient;
    private final String token;

    public TmdbClient(@Value("${tmdb.base-url}") String baseUrl,
                      @Value("${tmdb.token:}") String token) {
        this.token = token == null ? "" : token.trim();
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + this.token)
                .build();
    }

    public Optional<TmdbMovie> buscar(SugestaoFilme sugestao) {
        if (sugestao == null || sugestao.titulo() == null || sugestao.titulo().isBlank()) {
            return Optional.empty();
        }
        if (token.isBlank()) {
            log.warn("TMDB_TOKEN não configurado; retornando resultado local de contingência para '{}'.", sugestao.titulo());
            return Optional.of(new TmdbMovie(
                    Math.abs((long) sugestao.titulo().hashCode()),
                    sugestao.titulo(),
                    "Filme sugerido pelo BotFlix (configure TMDB_TOKEN para buscar dados completos no TMDB).",
                    null,
                    8.0
            ));
        }

        try {
            TmdbSearchResponse resposta = restClient.get()
                    .uri(uri -> {
                        var b = uri.path("/search/movie")
                                .queryParam("query", sugestao.titulo())
                                .queryParam("language", "pt-BR")
                                .queryParam("include_adult", false);
                        if (sugestao.ano() != null) {
                            b.queryParam("year", sugestao.ano());
                        }
                        return b.build();
                    })
                    .retrieve()
                    .body(TmdbSearchResponse.class);

            if (resposta != null && resposta.results() != null && !resposta.results().isEmpty()) {
                return Optional.of(resposta.results().get(0));
            }
        } catch (Exception ex) {
            log.warn("Falha ao buscar '{}' no TMDB; usando dado básico.", sugestao.titulo(), ex);
            return Optional.of(new TmdbMovie(
                    Math.abs((long) sugestao.titulo().hashCode()),
                    sugestao.titulo(),
                    "Não foi possível consultar detalhes no TMDB no momento.",
                    null,
                    7.5
            ));
        }
        return Optional.empty();
    }
}
