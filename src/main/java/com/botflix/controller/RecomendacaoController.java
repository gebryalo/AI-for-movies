package com.botflix.controller;

import com.botflix.dto.ListaResponse;
import com.botflix.dto.RecomendacaoRequest;
import com.botflix.service.RecomendacaoService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/recomendacoes")
public class RecomendacaoController {

    private static final Logger log = LoggerFactory.getLogger(RecomendacaoController.class);

    private final RecomendacaoService service;

    public RecomendacaoController(RecomendacaoService service) {
        this.service = service;
    }

    @PostMapping
    public ListaResponse recomendar(@Valid @RequestBody RecomendacaoRequest request) {
        return new ListaResponse(service.recomendar(request.pedido()));
    }

    @GetMapping
    public ListaResponse historico() {
        return new ListaResponse(service.historico());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacao(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> erroGeral(Exception ex) {
        log.error("Erro ao processar recomendação", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("erro", ex.getMessage() != null ? ex.getMessage() : "Erro interno ao processar recomendação."));
    }
}
