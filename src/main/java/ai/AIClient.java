package ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Класс ИИ
 */
public class AIClient {

    /**
     * API ключ
     */
    private final String apiKey;

    /**
     * Клиент, который отправляет запросы
     */
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Общее число решенных
     */
    private AtomicInteger countSolved = new AtomicInteger(0);

    public AIClient(String apiKey){
        this.apiKey = System.getenv("AI_API_KEY");
    }

    /**
     * Спрашивает у ИИ и получает ответ
     * @param prompt - промт
     * @return решение которое нашел ИИ
     * @throws Exception
     */
    public String ask(String prompt) throws Exception {
        String MODEL = "gpt-oss-120b";
        String body = mapper.writeValueAsString(Map.of(
                "model", MODEL,
                "messages", List.of(Map.of("role", "user", "content", prompt))
        ));
        String URL = "https://api.cerebras.ai/v1/chat/completions";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("AI API error " + response.statusCode() + ": " + response.body());
        }

        JsonNode json = mapper.readTree(response.body());
        return json.at("/choices/0/message/content").asText();
    }

    /**
     * Получаем общее количество решенных ИИ задач
     * @return число
     */
    public Integer getCountSolved(){
        return this.countSolved.get();
    }

    /**
     * Увеличиваем общее количество задач
     */
    public void addNewSolved(){
        countSolved.addAndGet(1);
    }
}
