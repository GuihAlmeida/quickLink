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

public class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @BeforeEach
    void setUp(){
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldShortenUrlScessFully(){

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        Url savedUrl = new Url("https://google.com","ABC123");
        savedUrl.setId(1L);


        when(urlRepository.save(any(Url.class))).thenReturn(savedUrl);
        UrlResponseDTO response = urlService.shortenUrl(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("https://google.com", response.getOriginalUrl());
        assertEquals("ABC123", response.getShortCode());
        assertEquals("http://localhost:8080/ABC123", response.getShortUrl());
        verify(urlRepository, times(1)).save(any(Url.class));
    }

    @Test
    void shouldGenerateAnotherCodeWhenCodeAlreadyExists() {

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        Url existingUrl = new Url("https://another-site.com", "ABC123");

        when(urlRepository.findByShortCode(anyString()))
                .thenReturn(
                        Optional.of(existingUrl),
                        Optional.empty()
                );

        Url savedUrl = new Url("https://google.com", "XYZ789");
        savedUrl.setId(2L);

        when(urlRepository.save(any(Url.class))).thenReturn(savedUrl);

        UrlResponseDTO response = urlService.shortenUrl(request);

        assertNotNull(response);
        assertEquals("XYZ789", response.getShortCode());

        verify(urlRepository, times(2)).findByShortCode(anyString());
        verify(urlRepository, times(1)).save(any(Url.class));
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
}
