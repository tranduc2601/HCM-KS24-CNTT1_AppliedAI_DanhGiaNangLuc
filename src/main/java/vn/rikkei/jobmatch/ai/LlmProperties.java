package vn.rikkei.jobmatch.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "llm")
public record LlmProperties(String baseUrl, String apiKey, String model, int timeoutSeconds) {

    public String normalizedBaseUrl() {
        String url = baseUrl == null ? "" : baseUrl.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    public int resolvedTimeoutSeconds() {
        return timeoutSeconds > 0 ? timeoutSeconds : 20;
    }

    @Override
    public String toString() {
        String maskedKey = (apiKey == null || apiKey.isBlank()) ? "<empty>" : "***";
        return "LlmProperties[baseUrl=" + baseUrl
                + ", apiKey=" + maskedKey
                + ", model=" + model
                + ", timeoutSeconds=" + timeoutSeconds + "]";
    }
}
