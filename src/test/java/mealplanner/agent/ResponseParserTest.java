package mealplanner.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ResponseParserTest {
    private final ResponseParser parser = new ResponseParser();

    public static class Result {
        public String name;
        public int count;
        public Result() {}
    }

    @Test
    void parsesJsonFenceListAndField() {
        Result result = parser.parse("```json\n{\"name\":\"soup\",\"count\":2}\n```", Result.class);
        assertEquals("soup", result.name);
        assertEquals(2, result.count);
        List<Result> list = parser.parseList("Results: [{\"name\":\"rice\",\"count\":1}]", Result.class);
        assertEquals("rice", list.get(0).name);
        assertEquals("done", parser.parseField("{\"status\":\"done\"}", "status"));
    }

    @Test
    void rejectsBadJson() {
        assertThrows(ResponseParseException.class, () -> parser.parse("{broken", Result.class));
    }
}
