package com.quicklink.services;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.entities.Url;
import com.quicklink.exceptions.ResourceNotFoundException;
import com.quicklink.repositories.UrlRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;

import java.security.SecureRandom;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    private final SecureRandom secureRandom = new SecureRandom();
    private final TransactionTemplate transactionTemplate;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlService(
            UrlRepository urlRepository,
            TransactionTemplate transactionTemplate
    ) {
        this.urlRepository = urlRepository;
        this.transactionTemplate = transactionTemplate;
    }

    private String generateShortCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        StringBuilder code = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            int index = secureRandom.nextInt(characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }

    public UrlResponseDTO shortenUrl(UrlRequestDTO request) {
        String originalUrl = request.getOriginalUrl();

        Url savedUrl = saveUrlWithRetry(originalUrl);

        String shortUrl = baseUrl + savedUrl.getShortCode();

        return new UrlResponseDTO(
                savedUrl.getId(),
                savedUrl.getOriginalUrl(),
                savedUrl.getShortCode(),
                shortUrl
        );
    }

    private Url saveUrlWithRetry(String originalUrl) {
        int attempts = 0;
        int maxAttempts = 500;

        while (attempts < maxAttempts) {
            String shortCode = generateShortCode();
            Url url = new Url(originalUrl, shortCode);

            try {
                Url savedUrl = transactionTemplate.execute(status ->
                        urlRepository.saveAndFlush(url)
                );

                if (savedUrl != null) {
                    return savedUrl;
                }

                throw new IllegalStateException(
                        "Não foi possível salvar a URL no banco de dados."
                );

            } catch (DataIntegrityViolationException exception) {
                if (!isShortCodeCollision(exception)) {
                    throw exception;
                }

                attempts++;
            }
        }


        throw new IllegalStateException(
                "Não foi possível gerar um shortCode único após "
                        + maxAttempts + " tentativas."
        );
    }

    public Url findByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("URL não encontrada"));
    }

    private boolean isShortCodeCollision(DataIntegrityViolationException exception) {
        Throwable cause = exception.getCause();
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violationException) {
                return "uk_shortcode".equals(violationException.getConstraintName());
            }
            cause = cause.getCause();
        }
        return false;
    }

}
