package mealplanner.agent.workflows;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import com.fasterxml.jackson.databind.JsonNode;
import mealplanner.agent.llm.LLMClient;
import mealplanner.agent.llm.LLMRequest;
import mealplanner.agent.llm.LLMResponse;
import mealplanner.agent.llm.LLMUnavailableException;
import mealplanner.agent.llm.TextBlock;
import mealplanner.agent.llm.ToolResult;
import mealplanner.agent.tools.AbstractTool;
import mealplanner.agent.tools.ToolManager;
import mealplanner.domain.InvalidInputException;
import org.junit.jupiter.api.Test;

class DietGuideChatTest {
    private static final String DIET_ANSWER = "DIET: Mediterranean diet\nSUMMARY: A balanced pattern.\n"
            + "EAT PLENTY: vegetables\nEAT MODERATELY: fish\nEAT RARELY: sweets\n"
            + "COACHES RECOMMEND: Choose varied foods.\nSAMPLE DAY\nBreakfast: Oats";

    @Test
    void parsesSectionsAndSendsPreviousTurnOnFollowup() {
        ScriptedClient llm = new ScriptedClient(new LLMResponse(List.of(new TextBlock(DIET_ANSWER)), "end_turn", 0, 0),
                new LLMResponse(List.of(new TextBlock("It emphasizes whole foods.")), "end_turn", 0, 0));
        DietGuideChat chat = new DietGuideChat(llm, toolManager());

        var first = chat.ask("What is the Mediterranean diet?");
        assertEquals("Mediterranean diet", first.diet);
        assertEquals("A balanced pattern.", first.summary);
        assertEquals("vegetables", first.eatPlenty);
        assertEquals("Oats", first.sampleDay.get(0).dish);
        chat.ask("What does it emphasize?");

        assertTrue(llm.requests.get(1).messages.stream().anyMatch(m ->
                m.content.stream().anyMatch(b -> b instanceof TextBlock t && t.text.equals("What is the Mediterranean diet?"))));
        assertTrue(llm.requests.get(1).messages.stream().anyMatch(m ->
                m.content.stream().anyMatch(b -> b instanceof TextBlock t && t.text.equals(DIET_ANSWER))));
        assertEquals(2, chat.turns());
    }

    @Test
    void offlineFailureIsNotSavedAndBlankQuestionIsRejected() {
        LLMClient unavailable = request -> { throw new LLMUnavailableException("offline"); };
        DietGuideChat chat = new DietGuideChat(unavailable, toolManager());
        assertEquals(DietGuideChat.OFFLINE_REPLY, chat.ask("Tell me about vegan eating").text);
        assertEquals(0, chat.turns());
        assertThrows(InvalidInputException.class, () -> chat.ask("  "));
    }

    private static final class ScriptedClient implements LLMClient {
        private final Queue<LLMResponse> responses = new ArrayDeque<>();
        private final List<LLMRequest> requests = new ArrayList<>();
        ScriptedClient(LLMResponse... scripted) { responses.addAll(List.of(scripted)); }
        @Override public LLMResponse send(LLMRequest request) {
            requests.add(request);
            return responses.remove();
        }
    }

    private static ToolManager toolManager() {
        ToolManager tools = new ToolManager();
        tools.register(new AbstractTool() {
            @Override public String name() { return "search_recipe_catalog"; }
            @Override public String description() { return "Test catalog search"; }
            @Override public JsonNode inputSchema() { return schema("{\"type\":\"object\",\"properties\":{}}"); }
            @Override protected ToolResult doExecute(JsonNode args) { return ToolResult.ok("{\"count\":0}"); }
        });
        return tools;
    }
}
