package mealplanner.eval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import mealplanner.agent.llm.LLMClient;
import mealplanner.agent.llm.LLMRequest;
import mealplanner.agent.llm.LLMResponse;
import mealplanner.agent.llm.TextBlock;
import mealplanner.domain.NutritionSummary;
import mealplanner.external.NutritionSource;
import mealplanner.main.AppConfig;
import mealplanner.main.AppContext;
import mealplanner.main.UiMode;
import mealplanner.model.FoodCandidate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EvalMainProtocolTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    @TempDir Path tempDir;

    @Test
    void writesOnlyTwoJsonLinesWithIdsAndConversationHistory() throws Exception {
        RecordingClient llm = new RecordingClient();
        AppContext context = context(llm, "two-turns.db");
        String requests = "{\"id\":\"one\",\"input\":\"Explain Mediterranean diet\"}\n"
                + "{\"id\":\"two\",\"input\":\"What does that approach include?\",\"otlp\":{}}\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8)) {
            assertEquals(0, EvalMain.runSession(new StringReader(requests), out, context));
        }

        String[] lines = bytes.toString(java.nio.charset.StandardCharsets.UTF_8).strip().split("\\R");
        assertEquals(2, lines.length);
        JsonNode first = JSON.readTree(lines[0]);
        JsonNode second = JSON.readTree(lines[1]);
        assertEquals("one", first.path("id").asText());
        assertEquals("two", second.path("id").asText());
        assertEquals("First response.", first.path("output").asText());
        assertEquals("Second response.", second.path("output").asText());
        assertFalse(first.path("telemetry_export_ok").asBoolean());
        assertFalse(second.path("telemetry_export_ok").asBoolean());
        assertTrue(llm.requests.get(1).messages.stream().anyMatch(message -> message.content.stream()
                .anyMatch(block -> block instanceof TextBlock text && text.text.equals("Explain Mediterranean diet"))));
        assertTrue(llm.requests.get(1).messages.stream().anyMatch(message -> message.content.stream()
                .anyMatch(block -> block instanceof TextBlock text && text.text.equals("First response."))));
    }

    @Test
    void agentFailureStillRepliesAndKeepsSessionAlive() throws Exception {
        LLMClient broken = request -> { throw new IllegalStateException("scripted failure"); };
        AppContext context = context(broken, "failure.db");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8)) {
            assertEquals(0, EvalMain.runSession(new StringReader(
                    "{\"id\":42,\"input\":\"Explain Mediterranean diet\"}\n"), out, context));
        }
        JsonNode response = JSON.readTree(bytes.toString(java.nio.charset.StandardCharsets.UTF_8).strip());
        assertEquals(42, response.path("id").asInt());
        assertEquals("Sorry, I could not answer that request.", response.path("output").asText());
        assertFalse(response.path("telemetry_export_ok").asBoolean());
    }

    private AppContext context(LLMClient llm, String filename) {
        AppConfig config = new AppConfig();
        config.dbPath = tempDir.resolve(filename).toString();
        return AppContext.create(config, UiMode.CLI, llm, new EmptyNutritionSource());
    }

    private static final class RecordingClient implements LLMClient {
        private final List<LLMRequest> requests = new ArrayList<>();
        private int count;
        @Override public LLMResponse send(LLMRequest request) {
            requests.add(request);
            return new LLMResponse(List.of(new TextBlock(++count == 1 ? "First response." : "Second response.")),
                    "end_turn", 1, 1);
        }
    }

    private static final class EmptyNutritionSource implements NutritionSource {
        @Override public List<FoodCandidate> search(String name) { return List.of(); }
        @Override public Optional<NutritionSummary> nutrientsFor(String fdcId) { return Optional.empty(); }
    }
}
