package mealplanner.eval;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import mealplanner.agent.llm.LLMClient;
import mealplanner.agent.llm.LLMResponse;
import mealplanner.agent.llm.TextBlock;
import mealplanner.cli.ChatCommand;
import mealplanner.domain.MealSlot;
import mealplanner.domain.NutritionSummary;
import mealplanner.external.NutritionSource;
import mealplanner.main.AppConfig;
import mealplanner.main.AppContext;
import mealplanner.main.UiMode;
import mealplanner.model.DietGuideReply;
import mealplanner.model.FoodCandidate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EvalAgentDietGuideFormatTest {
    @TempDir Path tempDir;

    @Test
    void evalOmitsCookHintWhileCliStillShowsIt() {
        String response = "DIET: Mediterranean diet\nSUMMARY: A balanced eating pattern.\n"
                + "SAMPLE DAY\nBREAKFAST: Oatmeal with berries";
        LLMClient fakeLlm = request -> new LLMResponse(List.of(new TextBlock(response)), "end_turn", 1, 1);
        AppConfig config = new AppConfig();
        config.dbPath = tempDir.resolve("diet-guide.db").toString();
        AppContext context = AppContext.create(config, UiMode.CLI, fakeLlm, new EmptyNutritionSource());

        String evalAnswer = new EvalAgent(context.facade()).answer("Explain the Mediterranean diet");
        String cliAnswer = ChatCommand.show(new DietGuideReply("", "Mediterranean diet", "A balanced eating pattern.",
                null, null, null, null,
                List.of(new DietGuideReply.SampleDish(MealSlot.BREAKFAST, "Oatmeal with berries"))));

        assertTrue(evalAnswer.contains("A day on this diet:"));
        assertFalse(evalAnswer.contains("To cook one"));
        assertTrue(cliAnswer.contains("To cook one"));
    }

    private static final class EmptyNutritionSource implements NutritionSource {
        @Override public List<FoodCandidate> search(String name) { return List.of(); }
        @Override public Optional<NutritionSummary> nutrientsFor(String fdcId) { return Optional.empty(); }
    }
}
