package com.quicklink.services;

import com.quicklink.dtos.UrlRequestDTO;
import com.quicklink.dtos.UrlResponseDTO;
import com.quicklink.entities.Url;
import com.quicklink.exceptions.ResourceNotFoundException;
import com.quicklink.repositories.UrlRepository;
import org.springframework.stereotype.Service;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    private String generateShortCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        StringBuilder code = new StringBuilder();

        for (int i = 0; i< 6; i++){
            int index = (int) (Math.random() * characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }

    private String generateUniqueShortCode(){
        String shortCode;

        do {
            shortCode = generateShortCode();
        } while ( urlRepository.findByShortCode(shortCode).isPresent());
        return shortCode;
    }

    public UrlResponseDTO shortenUrl(UrlRequestDTO request){
        String originalUrl = request.getOriginalUrl();
        String shortCode = generateUniqueShortCode();

        Url url = new Url(originalUrl, shortCode);

        Url savedUrl = urlRepository.save(url);

        String shortUrl = "http://localhost:8080/" + savedUrl.getShortCode();

       return new UrlResponseDTO(
               savedUrl.getId(),
               savedUrl.getOriginalUrl(),
               savedUrl.getShortCode(),
               shortUrl
       );
    }

    public Url findByShortCode(String shortCode){
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("URL não encontrada"));
    }
}
