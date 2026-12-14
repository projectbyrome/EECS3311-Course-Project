package mealplanner.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RecipeTest {
    @Test
    void scalesIngredientAmountsAndMatchesCategoryIgnoringCase() {
        Ingredient flour = new Ingredient(1, "flour", "Baking", 0, 0);
        Recipe recipe = new Recipe(1, "Pancakes", 2);
        recipe.addIngredient(new RecipeIngredient(flour, new Quantity(150, Unit.G)));
        recipe.addCategory(new RecipeCategory(CategoryGroup.DISH_TYPE, "Breakfast"));

        assertEquals(new Quantity(300, Unit.G), recipe.scaledTo(4).get(0).getQuantity());
        assertTrue(recipe.hasCategory(" breakfast "));
    }

    @Test
    void rejectsZeroOrNegativeServings() {
        assertThrows(InvalidInputException.class, () -> new Recipe(1, "Empty", 0));
        assertThrows(InvalidInputException.class, () -> new Recipe(1, "Empty", -1));
    }
}
