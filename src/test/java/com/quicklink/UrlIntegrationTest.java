package com.quicklink;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.services.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.quicklink.exceptions.ResourceNotFoundException;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.quicklink.repositories.UrlRepository;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class UrlIntegrationTest {

    @Autowired
    private UrlService urlService;

    @Autowired

    private UrlRepository urlRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldShortenUrlAndSaveItInDatabase() {

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        UrlResponseDTO response = urlService.shortenUrl(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("https://google.com", response.getOriginalUrl());
        assertNotNull(response.getShortCode());
        assertEquals(6, response.getShortCode().length());
        assertEquals(
                "http://localhost:8080/" + response.getShortCode(),
                response.getShortUrl()
        );
    }

    @Test
    void shouldFindSavedUrlInDatabase() {

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://github.com");

        UrlResponseDTO response = urlService.shortenUrl(request);

        var savedUrl = urlRepository.findByShortCode(response.getShortCode());

        assertTrue(savedUrl.isPresent());
        assertEquals("https://github.com", savedUrl.get().getOriginalUrl());
        assertEquals(response.getShortCode(), savedUrl.get().getShortCode());
    }

    @Test
    void shouldThrowExceptionWhenShortCodeDoesNotExist() {

        String shortCode = "NOTFOUND";

        assertThrows(
                ResourceNotFoundException.class,
                () -> urlService.findByShortCode(shortCode)
        );
    }

    @Test
    void shouldCreateAndRedirectUrlThroughApi() throws Exception {

        String request = """
            {
                "originalUrl": "https://github.com"
            }
            """;

        var result = mockMvc.perform(post("/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").isNotEmpty())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        String shortCode = new ObjectMapper()
                .readTree(responseBody)
                .get("shortCode")
                .asString();

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(header().string(
                        HttpHeaders.LOCATION,
                        "https://github.com"
                ));
    }
}