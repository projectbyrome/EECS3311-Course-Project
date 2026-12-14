package mealplanner.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class QuantityTest {
    @Test
    void addsSameUnitsAndMultiplies() {
        Quantity sum = new Quantity(2.5, Unit.G).plus(new Quantity(1.5, Unit.G));
        assertEquals(new Quantity(4, Unit.G), sum);
        assertEquals(new Quantity(5, Unit.G), new Quantity(2, Unit.G).times(2.5));
    }

    @Test
    void equalityIncludesAmountAndUnit() {
        assertEquals(new Quantity(3, Unit.ML), new Quantity(3, Unit.ML));
        assertNotEquals(new Quantity(3, Unit.ML), new Quantity(4, Unit.ML));
        assertNotEquals(new Quantity(3, Unit.ML), new Quantity(3, Unit.L));
    }

    @Test
    void rejectsIncompatibleAdditionAndNegativeAmounts() {
        assertThrows(IncompatibleUnitException.class,
                () -> new Quantity(1, Unit.G).plus(new Quantity(1, Unit.KG)));
        assertThrows(InvalidInputException.class, () -> new Quantity(-0.01, Unit.G));
        assertThrows(InvalidInputException.class, () -> new Quantity(1, Unit.G).times(-1));
    }
}
