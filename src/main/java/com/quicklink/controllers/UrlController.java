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

@RestController
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService){
        this.urlService = urlService;
    }

    @PostMapping("/urls")
    public ResponseEntity<UrlResponseDTO> shortenUrl(
            @Valid @RequestBody UrlRequestDTO request){
        UrlResponseDTO response = urlService.shortenUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode){
        Url url = urlService.findByShortCode(shortCode);
        return  ResponseEntity
                .status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, url.getOriginalUrl())
                .build();
    }
}
