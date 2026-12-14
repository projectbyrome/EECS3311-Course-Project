package mealplanner.eval;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import mealplanner.main.AppConfig;
import mealplanner.main.AppContext;
import mealplanner.main.UiMode;

/** Persistent UTF-8 JSON-lines entry point used by KUMA. */
public final class EvalMain {
    private EvalMain() {}

    public static void main(String[] args) {
        PrintStream jsonOut = System.out;
        System.setOut(System.err);
        int exitCode = run(args, jsonOut);
        if (exitCode != 0) System.exit(exitCode);
    }

    private static int run(String[] args, PrintStream jsonOut) {
        ObjectMapper mapper = new ObjectMapper();
        Path dbFile = null;
        try {
            if (args.length != 1 || !"--eval-session".equals(args[0])) {
                throw new IllegalArgumentException("Expected --eval-session");
            }
            dbFile = Files.createTempFile("mealplanner-eval-", ".db");
            AppConfig config = AppConfig.fromEnvironment();
            config.dbPath = dbFile.toString();
            AppContext context = AppContext.create(config, UiMode.CLI);
            try (BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                return runSession(input, jsonOut, context);
            }
        } catch (Exception error) {
            System.err.println("Evaluation failed: " + error.getClass().getSimpleName());
            return 1;
        } finally {
            if (dbFile != null) {
                try {
                    Files.deleteIfExists(dbFile);
                    Files.deleteIfExists(Path.of(dbFile + "-shm"));
                    Files.deleteIfExists(Path.of(dbFile + "-wal"));
                } catch (Exception cleanupError) {
                    System.err.println("Evaluation database cleanup failed.");
                }
            }
        }
    }

    /** Package-private protocol seam for tests using a fake-backed application context. */
    static int runSession(Reader input, PrintStream jsonOut, AppContext context) throws java.io.IOException {
        ObjectMapper mapper = new ObjectMapper();
        EvalAgent agent = new EvalAgent(context.facade());
        BufferedReader lines = input instanceof BufferedReader buffered ? buffered : new BufferedReader(input);
        String line;
        while ((line = lines.readLine()) != null) {
            JsonNode request = mapper.readTree(line);
            JsonNode id = request.get("id");
            if (id == null || !request.hasNonNull("input")) {
                throw new IllegalArgumentException("Input line must include id and input");
            }
            String answer;
            try {
                answer = agent.answer(request.path("input").asText());
            } catch (Exception agentError) {
                System.err.println("Evaluation input failed: " + agentError.getClass().getSimpleName());
                answer = "Sorry, I could not answer that request.";
            }
            ObjectNode response = mapper.createObjectNode();
            response.set("id", id);
            response.put("output", answer);
            response.put("telemetry_export_ok", false);
            jsonOut.println(mapper.writeValueAsString(response));
            jsonOut.flush();
            if (jsonOut.checkError()) throw new IllegalStateException("Response pipe closed");
        }
        jsonOut.flush();
        if (jsonOut.checkError()) throw new IllegalStateException("Response pipe closed");
        return 0;
    }
}
