package mealplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import mealplanner.domain.Ingredient;
import mealplanner.domain.InvalidInputException;
import mealplanner.domain.PantryItem;
import mealplanner.domain.Quantity;
import mealplanner.domain.Recipe;
import mealplanner.domain.RecipeIngredient;
import mealplanner.domain.Unit;
import mealplanner.model.RecipeSelection;
import mealplanner.model.ShoppingNeed;
import org.junit.jupiter.api.Test;

class ShoppingNeedsCalculatorTest {
    private final ShoppingNeedsCalculator calculator = new ShoppingNeedsCalculator(new UnitConverter());

    @Test
    void scalesMergesAndSubtractsPantryAcrossCompatibleUnits() {
        Ingredient flour = new Ingredient(1, "flour", "Baking", 0, 0);
        Recipe first = recipe(flour, 2, 100, Unit.G);
        Recipe second = recipe(flour, 1, 0.2, Unit.KG);
        List<ShoppingNeed> needs = calculator.calculate(
                List.of(new RecipeSelection(1, 4), new RecipeSelection(2, 1)),
                List.of(first, second), List.of(new PantryItem(1, flour,
                        new Quantity(50, Unit.G), LocalDate.now())));

        assertEquals(1, needs.size());
        assertEquals(new Quantity(350, Unit.G), needs.get(0).quantity);
    }

    @Test
    void stapleSatisfiesNeedAndExactPantryAmountLeavesNoNeed() {
        Ingredient salt = new Ingredient(2, "salt", "Spice", 0, 0);
        Recipe recipe = recipe(salt, 1, 5, Unit.G);
        assertEquals(List.of(), calculator.calculate(List.of(new RecipeSelection(1, 1)), List.of(recipe),
                List.of(PantryItem.staple(salt, mealplanner.domain.StapleStatus.HAVE, LocalDate.now()))));
        assertEquals(List.of(), calculator.calculate(List.of(new RecipeSelection(1, 1)), List.of(recipe),
                List.of(new PantryItem(2, salt, new Quantity(5, Unit.G), LocalDate.now()))));
    }

    @Test
    void rejectsMismatchedSelectionsAndNonpositiveServings() {
        Ingredient rice = new Ingredient(3, "rice", "Grain", 0, 0);
        Recipe recipe = recipe(rice, 1, 100, Unit.G);
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(List.of(), List.of(recipe), List.of()));
        assertThrows(InvalidInputException.class,
                () -> calculator.calculate(List.of(new RecipeSelection(1, 0)), List.of(recipe), List.of()));
    }

    private static Recipe recipe(Ingredient ingredient, int servings, double amount, Unit unit) {
        Recipe recipe = new Recipe(ingredient.getId(), ingredient.getName() + " dish", servings);
        recipe.addIngredient(new RecipeIngredient(ingredient, new Quantity(amount, unit)));
        return recipe;
    }
}
