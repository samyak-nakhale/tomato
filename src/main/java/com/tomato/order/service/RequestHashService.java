package com.tomato.order.service;

import com.tomato.order.dto.CreateOrderRequest;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class RequestHashService {
    private final ObjectMapper objectMapper;

    public RequestHashService(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
    }

    public String generateHash(CreateOrderRequest request){
        try{
            byte[] requestByte = objectMapper.writeValueAsBytes(request);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(requestByte);
            return HexFormat.of().formatHex(hashBytes);
        } catch (JacksonException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate request hash", e);
        }
    }
}
