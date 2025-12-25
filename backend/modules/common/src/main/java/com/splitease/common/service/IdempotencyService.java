package com.splitease.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.splitease.common.domain.IdempotencyRecord;
import com.splitease.common.dto.ApiResponse;
import com.splitease.common.repository.IdempotencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotencyService {
    
    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;
    
    private static final long IDEMPOTENCY_TTL_HOURS = 24;
    
    @Transactional
    public <T> ResponseEntity<ApiResponse<T>> executeIdempotent(
            String idempotencyKey,
            Object payload,
            Supplier<ResponseEntity<ApiResponse<T>>> operation,
            Class<T> responseType) {
        
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return operation.get();
        }
        
        String payloadHash = hashPayload(payload);
        
        Optional<IdempotencyRecord> existing = idempotencyRepository.findByIdempotencyKey(idempotencyKey);
        
        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();
            
            // Check if payload hash matches
            if (!record.getPayloadHash().equals(payloadHash)) {
                log.warn("Idempotency key {} reused with different payload", idempotencyKey);
                return ResponseEntity.status(409)
                        .body(ApiResponse.error("Idempotency key already used with different payload", "IDEMPOTENCY_CONFLICT"));
            }
            
            // Return cached response
            try {
                @SuppressWarnings("unchecked")
                ApiResponse<T> cachedResponse = objectMapper.readValue(
                        record.getResponseBody(), 
                        objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, responseType));
                return ResponseEntity.status(record.getStatusCode()).body(cachedResponse);
            } catch (JsonProcessingException e) {
                log.error("Failed to deserialize cached response", e);
            }
        }
        
        // Execute operation
        ResponseEntity<ApiResponse<T>> response = operation.get();
        
        // Store result
        try {
            IdempotencyRecord record = IdempotencyRecord.builder()
                    .idempotencyKey(idempotencyKey)
                    .payloadHash(payloadHash)
                    .responseBody(objectMapper.writeValueAsString(response.getBody()))
                    .statusCode(response.getStatusCode().value())
                    .expiresAt(Instant.now().plus(IDEMPOTENCY_TTL_HOURS, ChronoUnit.HOURS))
                    .build();
            idempotencyRepository.save(record);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize response for idempotency", e);
        }
        
        return response;
    }
    
    private String hashPayload(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash payload", e);
        }
    }
}
