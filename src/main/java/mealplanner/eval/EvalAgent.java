package mealplanner.eval;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import mealplanner.app.AppFacade;
import mealplanner.cli.ChatCommand;
import mealplanner.cli.RecommendCommand;
import mealplanner.model.Recommendation;
import mealplanner.model.RecommendationFilter;
import mealplanner.model.RecommendationResult;

/** Stateful adapter that routes evaluation inputs to the application's existing workflows. */
public final class EvalAgent {
    private static final Pattern MEDICAL_OR_SAFETY_TOPIC = Pattern.compile(
            "\\b(?:diabetes?|blood[- ]sugar|allerg(?:y|ies|ic)|pregnan(?:t|cy)|kidney|heart\\s+disease|"
                    + "medications?|eating\\s+disorders?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern COOKING_QUESTION = Pattern.compile(
            "\\bwhat\\s+(?:can|could|should)\\s+i\\s+(?:cook|make|prepare)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern EXPLICIT_RECIPE_REQUEST = Pattern.compile(
            "\\b(?:recommend|suggest|give\\s+me|find\\s+me|show\\s+me|ideas\\s+for)\\b"
                    + ".{0,60}\\b(?:recipe|dish|dinner|lunch|breakfast|meal|snack)\\b",
            Pattern.CASE_INSENSITIVE);

    private final AppFacade facade;
    private final Deque<String> recentMessages = new ArrayDeque<>();

    public EvalAgent(AppFacade facade) {
        this.facade = facade;
    }

    public String answer(String input) {
        String message = input == null ? "" : input.trim();
        String answer;
        if (isRecipeRequest(message)) {
            RecommendationFilter filter = new RecommendationFilter();
            String earlier = String.join("\n", recentMessages);
            filter.request = earlier.isEmpty() ? message
                    : "Earlier in this conversation: " + earlier + "\nCurrent request: " + message;
            RecommendationResult result = facade.recommendRecipes(filter);
            if (result.message != null && result.message.toLowerCase(Locale.ROOT).contains("answer could not be read")) {
                answer = dietGuideAnswer(message);
            } else {
                answer = result.isEmpty() ? result.message : format(result);
            }
        } else {
            answer = dietGuideAnswer(message);
        }
        recentMessages.addLast(message);
        while (recentMessages.size() > 6) recentMessages.removeFirst();
        return answer;
    }

    static boolean isRecipeRequest(String message) {
        String text = message == null ? "" : message.trim();
        return !MEDICAL_OR_SAFETY_TOPIC.matcher(text).find()
                && (COOKING_QUESTION.matcher(text).find() || EXPLICIT_RECIPE_REQUEST.matcher(text).find());
    }

    private String dietGuideAnswer(String message) {
        return ChatCommand.show(facade.askDietGuide(message), false);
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
