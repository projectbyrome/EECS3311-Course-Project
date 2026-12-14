package mealplanner.main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppConfigTest {
    @TempDir Path tempDir;

    @Test
    void environmentWinsOverFileValues() {
        AppConfig config = AppConfig.from(Map.of("ANTHROPIC_API_KEY", "env-key", "MEALPLANNER_MODEL", "env-model"),
                Map.of("ANTHROPIC_API_KEY", "file-key", "MEALPLANNER_MODEL", "file-model"));
        assertEquals("env-key", config.anthropicApiKey);
        assertEquals("env-model", config.model);
    }

    @Test
    void placeholderFileValuesAreIgnoredWhenLoadedBeforeFrom() throws Exception {
        Path configFile = tempDir.resolve("settings.env");
        Files.writeString(configFile, "ANTHROPIC_API_KEY=YOUR_API_KEY\nMEALPLANNER_MODEL=YOUR_MODEL\n");
        AppConfig config = AppConfig.from(Map.of(), AppConfig.readLocalConfig(configFile));
        assertNull(config.anthropicApiKey);
        assertEquals("claude-sonnet-5", config.model);
    }
}
