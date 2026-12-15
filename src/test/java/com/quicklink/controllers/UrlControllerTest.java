package com.quicklink.controllers;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.exceptions.ResourceNotFoundException;
import com.quicklink.services.UrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import com.quicklink.entities.Url;
import org.springframework.http.HttpHeaders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlController.class)
public class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UrlService urlService;

    @Test
    void shouldShortenUrlSuccessfully() throws Exception {

        UrlRequestDTO request = new UrlRequestDTO();
        request.setOriginalUrl("https://google.com");

        UrlResponseDTO response = new UrlResponseDTO(
                1L,
                "https://google.com",
                "ABC123",
                "http://localhost:8080/ABC123"
        );

        when(urlService.shortenUrl(any(UrlRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.originalUrl").value("https://google.com"))
                .andExpect(jsonPath("$.shortCode").value("ABC123"))
                .andExpect(jsonPath("$.shortUrl")
                        .value("http://localhost:8080/ABC123"));
    }

    @Test
    void shouldRedirectToOriginalUrl() throws Exception {
        String shortCode = "ABC123";

        Url url = new Url("https://google.com", shortCode);
        url.setId(1L);

        when(urlService.findByShortCode(shortCode))
                .thenReturn(url);

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(header().string(
                        HttpHeaders.LOCATION,
                        "https://google.com"
                ));
    }

    @Test
    void shouldReturnBadRequestWhenOriginalUrlIsBlank() throws Exception {

        String request = """
            {
                "originalUrl": ""
            }
            """;

        mockMvc.perform(post("/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verify(urlService, never()).shortenUrl(any(UrlRequestDTO.class));
    }

    @Test
    void shouldReturnNotFoundWhenShortCodeDoesNotExist() throws Exception {
        String shortCode = "ABC123";

        when(urlService.findByShortCode(shortCode))
                .thenThrow(new ResourceNotFoundException("URL não encontrada"));

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("URL não encontrada"));

        verify(urlService, times(1)).findByShortCode(shortCode);
    }
}
