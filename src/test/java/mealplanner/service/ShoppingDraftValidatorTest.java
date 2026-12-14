package mealplanner.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import mealplanner.domain.Ingredient;
import mealplanner.domain.Quantity;
import mealplanner.domain.Unit;
import mealplanner.model.DraftItem;
import mealplanner.model.ShoppingDraft;
import mealplanner.model.ShoppingNeed;
import org.junit.jupiter.api.Test;

class ShoppingDraftValidatorTest {
    private final ShoppingDraftValidator validator = new ShoppingDraftValidator(new UnitConverter());
    private final Ingredient flour = new Ingredient(1, "flour", "Baking", 0, 0);
    private final List<ShoppingNeed> needs = List.of(new ShoppingNeed(flour, new Quantity(100, Unit.G)));

    @Test
    void acceptsMatchingDraftAndOnePercentRoundingBoundary() {
        assertTrue(validator.validate(draft(new DraftItem(" Flour ", new Quantity(100, Unit.G), "Baking")), needs)
                .isValid());
        assertTrue(validator.validate(draft(new DraftItem("flour", new Quantity(99, Unit.G), null)), needs)
                .isValid());
    }

    @Test
    void rejectsShortageMissingAndUnneededItems() {
        assertFalse(validator.validate(draft(new DraftItem("flour", new Quantity(98.99, Unit.G), null)), needs)
                .isValid());
        assertFalse(validator.validate(new ShoppingDraft(), needs).isValid());
        assertFalse(validator.validate(draft(new DraftItem("sugar", new Quantity(1, Unit.G), null)), needs)
                .isValid());
    }

    @Test
    void reportsMalformedDraftItems() {
        DraftItem incomplete = new DraftItem();
        ShoppingDraft draft = draft(incomplete);
        assertFalse(validator.validate(draft, needs).isValid());
        assertFalse(validator.validate(null, needs).isValid());
    }

    private static ShoppingDraft draft(DraftItem... items) {
        return new ShoppingDraft(List.of(items), List.of());
    }
}
