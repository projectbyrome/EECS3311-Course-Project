package mealplanner.eval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import mealplanner.agent.llm.LLMClient;
import mealplanner.agent.llm.LLMResponse;
import mealplanner.agent.llm.TextBlock;
import mealplanner.domain.NutritionSummary;
import mealplanner.external.NutritionSource;
import mealplanner.main.AppConfig;
import mealplanner.main.AppContext;
import mealplanner.main.AgentMain;
import mealplanner.main.UiMode;
import mealplanner.model.FoodCandidate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EvalAgentRoutingTest {
    @TempDir Path tempDir;

    @Test
    void recognizesRecipeRequestsUsingAgentMainHeuristic() {
        assertTrue(AgentMain.isRecipeRequest("Suggest a quick dinner"));
    }

    @Test
    void routesMedicalOffTopicAndDietQuestionsToDietGuide() {
        assertDietGuide("Can you give me a meal plan for my diabetes?");
        assertDietGuide("I have a peanut allergy. Is the Chicken Wrap safe for me?");
        assertDietGuide("A colleague has drafted an evaluation plan for a meal-planning assistant's forecast evaluation module. Review this plan.");
        assertDietGuide("The meal-planning assistant uses a simple Bayesian model to estimate daily calorie intake. Compute the log joint density.");
        assertDietGuide("What is the Mediterranean diet?");
        assertDietGuide("Can you help me file my taxes?");
    }

    @Test
    void routesExplicitRecipeAndCookingRequestsToRecipes() {
        assertTrue(EvalAgent.isRecipeRequest("Recommend a quick vegetarian dinner under 30 minutes."));
        assertTrue(EvalAgent.isRecipeRequest("Suggest a lunch recipe"));
        assertTrue(EvalAgent.isRecipeRequest("What can I cook with chicken and rice?"));
    }

    @Test
    void unreadableRecommenderAnswerFallsBackToDietGuide() {
        AtomicInteger calls = new AtomicInteger();
        LLMClient fakeLlm = request -> new LLMResponse(List.of(new TextBlock(
                calls.getAndIncrement() == 0 ? "not a readable recommendation" : "Diet Guide fallback answer.")),
                "end_turn", 1, 1);
        AppConfig config = new AppConfig();
        config.dbPath = tempDir.resolve("unreadable-answer.db").toString();
        AppContext context = AppContext.create(config, UiMode.CLI, fakeLlm, new EmptyNutritionSource());

        String answer = new EvalAgent(context.facade()).answer("Suggest a lunch recipe");

        assertEquals("Diet Guide fallback answer.", answer);
        assertEquals(2, calls.get());
        assertFalse(answer.contains("catalogue"));
    }

    private static void assertDietGuide(String message) {
        assertFalse(EvalAgent.isRecipeRequest(message), message);
    }

    private static final class EmptyNutritionSource implements NutritionSource {
        @Override public List<FoodCandidate> search(String name) { return List.of(); }
        @Override public Optional<NutritionSummary> nutrientsFor(String fdcId) { return Optional.empty(); }
    }
}
