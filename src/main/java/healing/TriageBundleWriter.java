package healing;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.microsoft.playwright.Page;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TriageBundleWriter {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Path writeDiagnostics(String testName, Page page, List<String> consoleErrors,
                                        List<String> failedRequests, List<String> healingLog) throws IOException {
        Path outDir = Paths.get("target", "triage");
        Files.createDirectories(outDir);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("testName", testName);
        report.put("url", page.url());
        report.put("title", page.title());
        report.put("consoleErrors", consoleErrors);
        report.put("failedRequests", failedRequests);
        report.put("healingEvents", healingLog);

        Path jsonPath = outDir.resolve(testName + "-triage.json");
        Files.writeString(jsonPath, GSON.toJson(report));
        return jsonPath;
    }
}
