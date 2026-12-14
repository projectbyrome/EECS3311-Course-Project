package mealplanner.eval;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import mealplanner.app.AppFacade;
import mealplanner.cli.ChatCommand;
import mealplanner.cli.RecommendCommand;
import mealplanner.main.AgentMain;
import mealplanner.model.Recommendation;
import mealplanner.model.RecommendationFilter;
import mealplanner.model.RecommendationResult;

/** Stateful adapter that routes evaluation inputs to the application's existing workflows. */
public final class EvalAgent {
    private final AppFacade facade;
    private final Deque<String> recentMessages = new ArrayDeque<>();

    public EvalAgent(AppFacade facade) {
        this.facade = facade;
    }

    public String answer(String input) {
        String message = input == null ? "" : input.trim();
        String answer;
        if (AgentMain.isRecipeRequest(message)) {
            RecommendationFilter filter = new RecommendationFilter();
            String earlier = String.join("\n", recentMessages);
            filter.request = earlier.isEmpty() ? message
                    : "Earlier in this conversation: " + earlier + "\nCurrent request: " + message;
            RecommendationResult result = facade.recommendRecipes(filter);
            answer = result.isEmpty() ? result.message : format(result);
        } else {
            answer = ChatCommand.show(facade.askDietGuide(message));
        }
        recentMessages.addLast(message);
        while (recentMessages.size() > 6) recentMessages.removeFirst();
        return answer;
    }

    private static String format(RecommendationResult result) {
        StringBuilder text = new StringBuilder();
        if (result.message != null && !result.message.isBlank()) text.append(result.message).append('\n');
        List<Recommendation> cards = result.recommendations;
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) text.append('\n');
            text.append(RecommendCommand.card(i + 1, cards.get(i)));
        }
        return text.toString();
    }
}
