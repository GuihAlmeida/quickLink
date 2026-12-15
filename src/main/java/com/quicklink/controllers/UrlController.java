package com.quicklink.controllers;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.entities.Url;
import com.quicklink.services.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService){
        this.urlService = urlService;
    }

    @Operation(
            summary = "Encurtar URL",
            description = "Recebe uma URL original e gera um link curto."
    )
    @ApiResponse(
            responseCode = "201",
            description = "URL encurtada com sucesso",
            content = @Content(
                    schema = @Schema(implementation = UrlResponseDTO.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos na requisição"
    )
    @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
    )
    @PostMapping("/urls")
    public ResponseEntity<UrlResponseDTO> shortenUrl(
            @Valid @RequestBody UrlRequestDTO request){
        UrlResponseDTO response = urlService.shortenUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "Redirecionar URL",
            description = "Localiza a URL original pelo código curto e redireciona o usuário."
    )
    @ApiResponse(
            responseCode = "302",
            description = "Redirecionamento realizado com sucesso"
    )
    @ApiResponse(
            responseCode = "404",
            description = "URL não encontrada para o código informado"
    )
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode){
        Url url = urlService.findByShortCode(shortCode);
        return  ResponseEntity
                .status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url.getOriginalUrl())
                .build();
    }
}
