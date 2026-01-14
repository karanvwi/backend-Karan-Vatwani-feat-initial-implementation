package com.ahold.technl.backend.infrastructure.idempotency;

import com.ahold.technl.backend.api.annotation.IdempotentApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.Optional;

@Aspect
@Component
@RequiredArgsConstructor
public class IdempotencyAspect {

    private final IdempotencyRepository idempotencyRepository;
    private final ObjectMapper objectMapper;

    private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

    @Around("@annotation(idempotentApi)")
    public Object handleIdempotency(ProceedingJoinPoint joinPoint, IdempotentApi idempotentApi) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();
        String idempotencyKey = request.getHeader(IDEMPOTENCY_HEADER);

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            // For now, if header is missing, just proceed normally.
            // In stricter implementations, return 400 Bad Request.
            return joinPoint.proceed();
        }

        // Check if key exists
        Optional<IdempotencyRecord> existingRecord = idempotencyRepository.findById(idempotencyKey);
        if (existingRecord.isPresent()) {
            IdempotencyRecord record = existingRecord.get();
            // Deserialize body back to the expected return type entity (generic handling is
            // tricky, assuming ResponseEntity here)
            // Simplified: We assume methods return ResponseEntity<?>
            // Reconstruct simple JSON response

            // Note: properly reconstructing the exact object type from JSON string is
            // complex in generic aspect.
            // For this assignment, we will assume the body is a simple JSON string and we
            // return it as such
            // or we just return the saved status and body.
            // To be truly generic, we'd need to know the return type class.

            // Hack for assignment: Return ResponseEntity with raw JSON if possible, or
            // assume caller can handle Object.
            // A cleaner way is to parse it to Map or the specific DTO if we knew it.
            // Let's try to parse into the Method's return type's body type?
            // Too hard for this constrained time.
            // Let's return a ResponseEntity<String> with JSON content-type.
            return ResponseEntity.status(record.getResponseStatus())
                    .header("Content-Type", "application/json")
                    .body(objectMapper.readTree(record.getResponseBody()));
        }

        // Proceed
        Object result = joinPoint.proceed();

        // Save result
        if (result instanceof ResponseEntity<?> responseEntity) {
            String bodyJson = objectMapper.writeValueAsString(responseEntity.getBody());

            IdempotencyRecord record = IdempotencyRecord.builder()
                    .key(idempotencyKey)
                    .responseStatus(responseEntity.getStatusCode().value())
                    .responseBody(bodyJson)
                    .createdAt(Instant.now())
                    .build();

            idempotencyRepository.save(record);
        }

        return result;
    }
}
