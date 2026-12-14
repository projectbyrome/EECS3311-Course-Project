package mealplanner.eval;

import static org.junit.jupiter.api.Assertions.assertTrue;

import mealplanner.main.AgentMain;
import org.junit.jupiter.api.Test;

class EvalAgentRoutingTest {
    @Test
    void recognizesRecipeRequestsUsingAgentMainHeuristic() {
        assertTrue(AgentMain.isRecipeRequest("Suggest a quick dinner"));
    }
}
