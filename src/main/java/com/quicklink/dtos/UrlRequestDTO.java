package com.quicklink.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import io.swagger.v3.oas.annotations.media.Schema;

public class UrlRequestDTO {

    @Schema(
            description = "URL original que será encurtada",
            example = "https://www.google.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @Pattern(
            regexp = "^https?://.+",
            message = "Informe uma URL válida, iniciada com http:// ou https://"
    )
    @NotBlank(message = "A URL original é obrigatória!")
    private String originalUrl;

    public UrlRequestDTO() {
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }
}
