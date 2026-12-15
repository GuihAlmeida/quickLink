package com.quicklink.services;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.entities.Url;
import com.quicklink.repositories.UrlRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import static org.mockito.ArgumentMatchers.anyString;
import com.quicklink.exceptions.ResourceNotFoundException;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import java.sql.SQLException;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

public class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        ReflectionTestUtils.setField(
                urlService,
                "baseUrl",
                "http://localhost:8080/"
        );

        when(transactionTemplate.execute(any()))
                .thenAnswer(invocation -> {
                    TransactionCallback<?> callback = invocation.getArgument(0);
                    return callback.doInTransaction(mock(TransactionStatus.class));
                });
    }

    @Mock
    private TransactionTemplate transactionTemplate;

    @Test
    void shouldShortenUrlScessFully(){

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        Url savedUrl = new Url("https://google.com","ABC123");
        savedUrl.setId(1L);


        when(urlRepository.saveAndFlush(any(Url.class))).thenReturn(savedUrl);
        UrlResponseDTO response = urlService.shortenUrl(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("https://google.com", response.getOriginalUrl());
        assertEquals("ABC123", response.getShortCode());
        assertEquals("http://localhost:8080/ABC123", response.getShortUrl());
        verify(urlRepository, times(1)).saveAndFlush(any(Url.class));
    }

    @Test
    void shouldGenerateAnotherCodeWhenCodeAlreadyExists() {

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        Url savedUrl = new Url("https://google.com", "XYZ789");
        savedUrl.setId(2L);

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Duplicate short code",
                        new SQLException("Duplicate key"),
                        "uk_shortcode"
                );

        DataIntegrityViolationException collisionException =
                new DataIntegrityViolationException(
                        "Duplicate short code",
                        constraintException
                );

        when(urlRepository.saveAndFlush(any(Url.class)))
                .thenThrow(collisionException)
                .thenReturn(savedUrl);

        UrlResponseDTO response = urlService.shortenUrl(request);

        assertNotNull(response);
        assertEquals("XYZ789", response.getShortCode());

        verify(urlRepository, times(2)).saveAndFlush(any(Url.class));
    }

    @Test
    void shouldFindUrlByShortCode() {
        String shortCode = "ABC123";

        Url url = new Url("https://google.com", shortCode);
        url.setId(1L);

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.of(url));

        Url response = urlService.findByShortCode(shortCode);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("https://google.com", response.getOriginalUrl());
        assertEquals(shortCode, response.getShortCode());

        verify(urlRepository, times(1)).findByShortCode(shortCode);
    }

    @Test
    void shouldThrowExceptionWhenShortCodeDoesNotExist() {
        // Arrange
        String shortCode = "ABC123";

        when(urlRepository.findByShortCode(shortCode))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> urlService.findByShortCode(shortCode)
        );

        assertEquals("URL não encontrada", exception.getMessage());

        verify(urlRepository, times(1)).findByShortCode(shortCode);
    }

    @Test
    void shouldThrowExceptionWhenMaxAttemptsIsReached(){

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        ConstraintViolationException constraintException =
                new ConstraintViolationException(
                        "Duplicate short code",
                        new SQLException("Duplicate key"),
                        "uk_shortcode"
                );

        DataIntegrityViolationException collisionException =
                new DataIntegrityViolationException(
                        "Duplicate short code",
                        constraintException
                );

        when(urlRepository.saveAndFlush(any(Url.class)))
                .thenThrow(collisionException);

        assertThrows(
                IllegalStateException.class,
                () -> urlService.shortenUrl(request)
        );

        verify(urlRepository, times(500))
                .saveAndFlush(any(Url.class));

        verify(urlRepository, never())
                .findByShortCode(anyString());
    }
}
