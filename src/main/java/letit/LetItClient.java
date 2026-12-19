package letit;

import letit.resources.JobResource;
import letit.resources.MicropostResource;
import letit.resources.BlogResource;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;

public class LetItClient {
    private final String baseUrl;
    private final String apiKey;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public final JobResource job;
    public final MicropostResource micropost;
    public final BlogResource blog;

    public LetItClient(String baseUrl, String apiKey) {
        this(baseUrl, apiKey, new OkHttpClient(), new ObjectMapper());
    }

    public LetItClient(String baseUrl, String apiKey, OkHttpClient httpClient, ObjectMapper objectMapper) {
        this.baseUrl = sanitizeBaseUrl(baseUrl);
        this.apiKey = apiKey;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;

        this.job = new JobResource(this);
        this.micropost = new MicropostResource(this);
        this.blog = new BlogResource(this);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public String send(Request request) {
        Request authRequest = request.newBuilder()
                .header("USER-API-TOKEN", apiKey)
                .header("User-Agent", "LetIt-Java-SDK/1.0")
                .build();

        try (Response response = httpClient.newCall(authRequest).execute()) {
            ResponseBody body = response.body();
            String payload = body != null ? body.string() : "";

            if (response.code() >= 400) {
                String message = "api error: status " + response.code();
                try {
                    JsonNode json = objectMapper.readTree(payload);
                    JsonNode detail = json.get("detail");
                    if (detail != null && !detail.isNull()) {
                        message = "api error: " + detail.asText();
                    }
                } catch (Exception ignored) {
                    // Keep fallback message when body is not valid JSON.
                }
                throw new LetItException(message);
            }

            return payload;
        } catch (IOException exception) {
            throw new LetItException("request failed", exception);
        }
    }

    private String sanitizeBaseUrl(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
