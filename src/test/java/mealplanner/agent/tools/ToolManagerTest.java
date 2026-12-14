package mealplanner.agent.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import mealplanner.agent.llm.ToolResult;
import mealplanner.agent.llm.ToolUseBlock;
import mealplanner.data.CatalogRepository;
import mealplanner.domain.NutritionSummary;
import mealplanner.domain.Recipe;
import mealplanner.domain.UserProfile;
import mealplanner.external.NutritionSource;
import mealplanner.model.FoodCandidate;
import mealplanner.service.NutritionService;
import mealplanner.service.ProfileService;
import mealplanner.service.RecipeCatalogService;
import mealplanner.service.UnitConverter;
import org.junit.jupiter.api.Test;

class ToolManagerTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void handlesUnknownToolAndValidCatalogSearch() throws Exception {
        ToolManager manager = managerWithCatalog();
        ToolResult unknown = manager.execute(call("not_registered", "{}"));
        assertFalse(unknown.success);
        assertTrue(unknown.content.contains("Unknown tool"));

        ToolResult found = manager.execute(call("search_recipe_catalog", "{\"category\":\"Soup\"}"));
        assertTrue(found.success, found.content);
        JsonNode result = JSON.readTree(found.content);
        assertEquals(1, result.path("count").asInt());
        assertEquals("Lentil Soup", result.path("recipes").get(0).path("name").asText());
    }

    @Test
    void invalidAndRequiredArgumentsReturnToolErrors() throws Exception {
        ToolManager manager = managerWithCatalog();
        ToolResult invalid = manager.execute(call("search_recipe_catalog", "{\"category\":17}"));
        assertFalse(invalid.success);
        assertTrue(invalid.content.contains("category must be string"));

        manager.register(new RequiredTool());
        ToolResult missing = manager.execute(call("required_fixture", "{}"));
        assertFalse(missing.success);
        assertTrue(missing.content.contains("missing query"));
    }

    private static ToolManager managerWithCatalog() {
        Recipe soup = new Recipe(1, "Lentil Soup", 2);
        soup.addCategory(new mealplanner.domain.RecipeCategory(mealplanner.domain.CategoryGroup.DISH_TYPE, "Soup"));
        soup.setSource(mealplanner.domain.RecipeSource.CATALOG, 101L);
        CatalogRepository repository = new CatalogRepository() {
            @Override public List<Recipe> findAll() { return List.of(soup); }
            @Override public Optional<Recipe> findById(long id) { return id == 101 ? Optional.of(soup) : Optional.empty(); }
        };
        NutritionSource nutrition = new NutritionSource() {
            @Override public List<FoodCandidate> search(String name) { return List.of(); }
            @Override public Optional<NutritionSummary> nutrientsFor(String fdcId) { return Optional.empty(); }
        };
        NutritionService nutritionService = new NutritionService(nutrition, null, new UnitConverter());
        RecipeCatalogService catalog = new RecipeCatalogService(repository, nutritionService);
        ProfileService profiles = new ProfileService(null, null, null) {
            @Override public UserProfile getProfile() { return new UserProfile(); }
        };
        ToolManager manager = new ToolManager();
        manager.register(new SearchCatalogTool(catalog, profiles));
        return manager;
    }

    private static ToolUseBlock call(String name, String json) throws Exception {
        return new ToolUseBlock("call-1", name, JSON.readTree(json));
    }

    private static final class RequiredTool extends AbstractTool {
        @Override public String name() { return "required_fixture"; }
        @Override public String description() { return "Requires query"; }
        @Override public JsonNode inputSchema() {
            return schema("{\"type\":\"object\",\"properties\":{\"query\":{\"type\":\"string\"}},\"required\":[\"query\"]}");
        }
        @Override protected ToolResult doExecute(JsonNode args) { return ToolResult.ok(args.path("query").asText()); }
    }
}
