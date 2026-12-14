package mealplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mealplanner.domain.IncompatibleUnitException;
import mealplanner.domain.Ingredient;
import mealplanner.domain.Quantity;
import mealplanner.domain.Unit;
import org.junit.jupiter.api.Test;

class UnitConverterTest {
    private final UnitConverter converter = new UnitConverter();

    @Test
    void convertsMassAndVolumeFamilies() {
        Ingredient flour = new Ingredient(1, "flour", "Baking", 0, 0.5);
        assertEquals(new Quantity(1, Unit.KG), converter.convert(new Quantity(1000, Unit.G), Unit.KG, flour));
        assertEquals(new Quantity(1, Unit.L), converter.convert(new Quantity(1000, Unit.ML), Unit.L, flour));
        assertEquals(new Quantity(2, Unit.CUP), converter.convert(new Quantity(480, Unit.ML), Unit.CUP, flour));
    }

    @Test
    void convertsPiecesUsingIngredientWeight() {
        Ingredient egg = new Ingredient(2, "egg", "Dairy", 50, 0);
        assertEquals(new Quantity(150, Unit.G), converter.convert(new Quantity(3, Unit.PIECE), Unit.G, egg));
        assertEquals(new Quantity(2, Unit.PIECE), converter.convert(new Quantity(100, Unit.G), Unit.PIECE, egg));
        assertTrue(converter.canConvert(Unit.PIECE, Unit.KG, egg));
    }

    @Test
    void reportsImpossibleConversionsAndMissingDensity() {
        Ingredient dry = new Ingredient(3, "rice", "Grain", 0, 0);
        assertFalse(converter.canConvert(Unit.ML, Unit.G, dry));
        assertFalse(converter.canConvert(Unit.CUP, Unit.PIECE, dry));
        assertThrows(IncompatibleUnitException.class,
                () -> converter.convert(new Quantity(1, Unit.ML), Unit.G, dry));
        assertThrows(IncompatibleUnitException.class, () -> converter.toGrams(new Quantity(1, Unit.CUP), dry));
    }
}
