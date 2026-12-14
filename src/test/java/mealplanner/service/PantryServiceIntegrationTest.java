package mealplanner.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import mealplanner.data.Database;
import mealplanner.data.SqliteIngredientRepository;
import mealplanner.data.SqlitePantryRepository;
import mealplanner.domain.Ingredient;
import mealplanner.domain.PantryItem;
import mealplanner.domain.Quantity;
import mealplanner.domain.Unit;
import mealplanner.events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PantryServiceIntegrationTest {
    @TempDir Path tempDir;

    @Test
    void addsReadsUpdatesAndDetectsOutOfStock() {
        Database database = new Database(tempDir.resolve("pantry.db").toString());
        database.migrate();
        SqliteIngredientRepository ingredients = new SqliteIngredientRepository(database);
        ingredients.save(new Ingredient(0, "rice", "Grain", 0, 0));
        PantryService pantry = new PantryService(new SqlitePantryRepository(database), ingredients,
                new UnitConverter(), new EventBus());

        PantryItem added = pantry.add("rice", new Quantity(500, Unit.G));
        assertEquals(1, pantry.getItems().size());
        assertEquals(new Quantity(500, Unit.G), pantry.getItems().get(0).getQuantity());
        pantry.update(added.getId(), new Quantity(0, Unit.G));
        PantryItem saved = pantry.getItems().get(0);
        assertEquals(new Quantity(0, Unit.G), saved.getQuantity());
        assertTrue(PantryService.isOutOfStock(saved));
        assertTrue(PantryService.isOutOfStock(new PantryItem(99, saved.getIngredient(),
                new Quantity(0.004, Unit.G), java.time.LocalDate.now())));
        assertFalse(PantryService.isOutOfStock(new PantryItem(100, saved.getIngredient(),
                new Quantity(0.005, Unit.G), java.time.LocalDate.now())));
    }
}
