package mealplanner.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DietaryRestrictionTest {
    @Test
    void vegetarianRejectsChickenAndPescatarianAllowsSalmonButNotChicken() {
        Ingredient chicken = new Ingredient(1, "chicken breast", "Meat", 0, 0);
        Ingredient salmon = new Ingredient(2, "salmon", "Fish", 0, 0);
        assertFalse(DietaryRestriction.VEGETARIAN.allows(chicken));
        assertTrue(DietaryRestriction.PESCATARIAN.allows(salmon));
        assertFalse(DietaryRestriction.PESCATARIAN.allows(chicken));
    }

    @Test
    void veganRejectsHoneyAndRestrictionNamesParseStrictly() {
        assertFalse(DietaryRestriction.VEGAN.allows(new Ingredient(3, "honey", "Sweetener", 0, 0)));
        assertEquals(DietaryRestriction.GLUTEN_FREE, DietaryRestriction.parse(" Gluten-Free "));
        assertThrows(InvalidInputException.class, () -> DietaryRestriction.parse("paleo"));
    }
}
