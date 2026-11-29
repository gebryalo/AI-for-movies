package com.botflix.service;

import com.botflix.dto.ListaSugestoes;
import com.botflix.dto.SugestaoFilme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private static final String SYSTEM_PROMPT = """
            Você é o BotFlix, um especialista em cinema.
            O usuário descreve como está se sentindo e/ou o que quer assistir (humor, gênero, tema, clima).
            Coloque primeiro o filme que melhor combina com o pedido.
            Sugira filmes REAIS e conhecidos que combinem com o pedido.
            Para cada filme informe o título (preferencialmente o título original) e o ano de lançamento.
            Não invente filmes. Não repita filmes.
            """;

    private static final List<SugestaoFilme> FALLBACK_FILMES = List.of(
            new SugestaoFilme("The Secret Life of Walter Mitty", 2013),
            new SugestaoFilme("Amélie", 2001),
            new SugestaoFilme("Chef", 2014),
            new SugestaoFilme("Little Miss Sunshine", 2006),
            new SugestaoFilme("Spirited Away", 2001)
    );

    private final ChatClient chatClient;
    private final int quantidade;

    public GeminiService(ChatClient.Builder builder,
                         @Value("${botflix.quantidade-filmes:5}") int quantidade) {
        this.chatClient = builder.defaultSystem(SYSTEM_PROMPT).build();
        this.quantidade = quantidade;
    }

    public List<SugestaoFilme> sugerirFilmes(String pedido) {
        try {
            ListaSugestoes lista = chatClient.prompt()
                    .user(u -> u.text("Sugira {n} filmes para este pedido: {pedido}")
                            .param("n", quantidade)
                            .param("pedido", pedido))
                    .call()
                    .entity(ListaSugestoes.class);

            if (lista != null && lista.filmes() != null && !lista.filmes().isEmpty()) {
                return lista.filmes();
            }
        } catch (Exception ex) {
            log.warn("Falha ao consultar modelo de IA; usando lista local de contingência.", ex);
        }
        return FALLBACK_FILMES;
    }
}
