package mealplanner.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NutritionGoalTest {
    private static NutritionSummary actual(double calories, double protein, double carbs, double fat) {
        return new NutritionSummary(calories, carbs, protein, fat, 0, Map.of(), true, List.of());
    }

    @Test
    void recognizesPresetsAndRejectsUnknownPreset() {
        assertEquals(new NutritionGoal(0, 120, 0, 0), NutritionGoal.preset(" High Protein "));
        assertEquals(1500, NutritionGoal.preset("low-calorie").getCalories());
        assertEquals(130, NutritionGoal.preset("low_carb").getCarbsG());
        assertThrows(InvalidInputException.class, () -> NutritionGoal.preset("keto"));
    }

    @Test
    void acceptsValuesExactlyAtToleranceEdges() {
        NutritionGoal goal = new NutritionGoal(100, 100, 100, 100);
        assertTrue(goal.isMet(actual(110, 90, 110, 110), 10));
        assertFalse(goal.isMet(actual(110.01, 89.99, 100, 100), 10));
    }

    @Test
    void listsOnlyTheNutrientsThatMissTheirGoal() {
        NutritionGoal goal = new NutritionGoal(100, 50, 100, 20);
        List<String> misses = goal.misses(actual(120, 40, 80, 30), 0);
        assertEquals(3, misses.size());
        assertTrue(misses.get(0).startsWith("calories"));
        assertTrue(misses.get(1).startsWith("protein"));
        assertTrue(misses.get(2).startsWith("fat"));
    }
}
