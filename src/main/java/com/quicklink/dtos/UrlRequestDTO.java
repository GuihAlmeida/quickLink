package com.quicklink.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UrlRequestDTO {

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
