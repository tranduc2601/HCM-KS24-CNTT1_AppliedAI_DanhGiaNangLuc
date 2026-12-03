package vn.rikkei.jobmatch.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.rikkei.jobmatch.common.BusinessException;

@Component
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);
    private static final long MAX_RETRY_AFTER_SECONDS = 3L;
    private static final long MAX_RETRY_AFTER_MILLIS = MAX_RETRY_AFTER_SECONDS * 1000L;
    private static final long DEFAULT_RETRY_AFTER_MILLIS = 1000L;

    private final LlmProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public LlmClient(LlmProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        int connectTimeoutSec = Math.min(properties.resolvedTimeoutSeconds(), 5);
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(connectTimeoutSec))
                .build();
    }

    public String chatCompletion(String systemPrompt, String userPrompt) {
        URI endpointUri = resolveValidatedEndpoint();
        String payload = buildRequestBody(systemPrompt, userPrompt);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(endpointUri)
                .timeout(Duration.ofSeconds(properties.resolvedTimeoutSeconds()))
                .header("Authorization", "Bearer " + (properties.apiKey() == null ? "" : properties.apiKey()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = sendWithRateLimitRetry(request);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            log.warn("LLM trả mã HTTP {}", response.statusCode());
            throw unavailable("Dịch vụ AI tạm thời không khả dụng");
        }
        return extractContent(response.body());
    }

    private URI resolveValidatedEndpoint() {
        String base = properties.normalizedBaseUrl();
        if (base.isEmpty()) {
            throw unavailable("Cấu hình llm.base-url không hợp lệ");
        }
        try {
            URI uri = URI.create(base + "/chat/completions");
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if ((!"http".equals(scheme) && !"https".equals(scheme))
                    || uri.getHost() == null || uri.getHost().isBlank()
                    || uri.getPort() > 65535) {
                throw unavailable("Cấu hình llm.base-url không hợp lệ");
            }
            return uri;
        } catch (IllegalArgumentException ex) {
            throw unavailable("Cấu hình llm.base-url không hợp lệ");
        }
    }

    private HttpResponse<String> sendWithRateLimitRetry(HttpRequest request) {
        HttpResponse<String> response = executeOnce(request);
        if (response.statusCode() == 429) {
            long waitMillis = parseRetryAfterMillis(response.headers());
            sleepQuietly(waitMillis);
            response = executeOnce(request);
        }
        return response;
    }

    private HttpResponse<String> executeOnce(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw unavailable("Dịch vụ AI bị gián đoạn");
        } catch (IOException ex) {
            log.warn("Lỗi kết nối tới LLM: {}", ex.getClass().getSimpleName());
            throw unavailable("Dịch vụ AI tạm thời không khả dụng");
        }
    }

    private String buildRequestBody(String systemPrompt, String userPrompt) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.model());
        body.put("temperature", 0.0);
        body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        ));
        try {
            return objectMapper.writeValueAsString(body);
        } catch (IOException ex) {
            throw unavailable("Không tạo được yêu cầu tới dịch vụ AI");
        }
    }

    private String extractContent(String body) {
        if (body == null || body.isBlank()) {
            throw unavailable("Phản hồi từ dịch vụ AI rỗng");
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode choices = root.get("choices");
            if (choices == null || !choices.isArray() || choices.isEmpty()) {
                throw unavailable("Phản hồi từ dịch vụ AI thiếu choices");
            }
            JsonNode message = choices.get(0).get("message");
            if (message == null || !message.isObject()) {
                throw unavailable("Phản hồi từ dịch vụ AI thiếu message");
            }
            JsonNode content = message.get("content");
            return content != null && content.isTextual() ? content.asText() : null;
        } catch (IOException ex) {
            throw unavailable("Phản hồi từ dịch vụ AI không đúng định dạng JSON OpenAI");
        }
    }

    public static long parseRetryAfterMillis(HttpHeaders headers) {
        String raw = headers.firstValue("Retry-After").orElse("").trim();
        if (raw.isEmpty()) {
            return DEFAULT_RETRY_AFTER_MILLIS;
        }
        try {
            long seconds = Long.parseLong(raw);
            if (seconds <= 0L) {
                return 0L;
            }
            if (seconds >= MAX_RETRY_AFTER_SECONDS) {
                return MAX_RETRY_AFTER_MILLIS;
            }
            return seconds * 1000L;
        } catch (NumberFormatException ignored) {
            // Fall back to RFC 1123 HTTP-date
        }
        try {
            Instant retryAt = ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
            long diff = Duration.between(Instant.now(), retryAt).toMillis();
            return Math.max(0L, Math.min(diff, MAX_RETRY_AFTER_MILLIS));
        } catch (DateTimeParseException ignored) {
            return DEFAULT_RETRY_AFTER_MILLIS;
        }
    }

    private void sleepQuietly(long millis) {
        if (millis <= 0L) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw unavailable("Dịch vụ AI bị gián đoạn");
        }
    }

    private static BusinessException unavailable(String message) {
        return new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "AI_UNAVAILABLE", message);
    }
}
