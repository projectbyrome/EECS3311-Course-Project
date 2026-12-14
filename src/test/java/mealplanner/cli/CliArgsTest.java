package mealplanner.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CliArgsTest {
    @Test
    void parsesVerbSubcommandOptionsAndPositionals() {
        CliArgs args = CliArgs.parse(new String[] {"CALENDAR", "add", "--date", "2026-12-14",
                "--servings", "2", "202"});
        assertEquals("calendar", args.verb);
        assertEquals("add", args.subcommand);
        assertEquals("2026-12-14", args.options.get("date"));
        assertEquals("2", args.options.get("servings"));
        assertEquals(java.util.List.of("202"), args.positional);
    }

    @Test
    void freeTextAskConsumesUntilNextOptionAndFlagsDefaultTrue() {
        CliArgs args = CliArgs.parse(new String[] {"recommend", "any", "--ask", "quick", "vegetarian", "dinner",
                "--goal", "high-protein", "--include-written"});
        assertEquals("quick vegetarian dinner", args.options.get("ask"));
        assertEquals("high-protein", args.options.get("goal"));
        assertEquals("true", args.options.get("include-written"));
        assertTrue(args.positional.isEmpty());
    }
}
