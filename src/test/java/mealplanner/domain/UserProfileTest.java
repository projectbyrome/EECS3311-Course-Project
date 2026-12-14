package mealplanner.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class UserProfileTest {
    @Test
    void reportsAllergyAndDietaryRestrictionViolations() {
        Ingredient chicken = new Ingredient(1, "chicken", "Meat", 0, 0);
        chicken.getAllergenTags().add("peanut");
        Recipe recipe = new Recipe(1, "Chicken", 2);
        recipe.addIngredient(new RecipeIngredient(chicken, new Quantity(200, Unit.G)));
        UserProfile profile = new UserProfile(Set.of(DietaryRestriction.VEGETARIAN), Set.of("peanut"), Set.of(), null);

        assertEquals(2, profile.violations(recipe).size());
        assertTrue(profile.violations(recipe).stream().anyMatch(v -> v.contains("peanut")));
        assertTrue(profile.violations(recipe).stream().anyMatch(v -> v.contains("not vegetarian")));
    }

    @Test
    void emptyProfileHasNoViolations() {
        Recipe recipe = new Recipe(2, "Plain rice", 1);
        recipe.addIngredient(new RecipeIngredient(new Ingredient(2, "rice", "Grain", 0, 0),
                new Quantity(100, Unit.G)));
        assertTrue(new UserProfile().violations(recipe).isEmpty());
    }
}
