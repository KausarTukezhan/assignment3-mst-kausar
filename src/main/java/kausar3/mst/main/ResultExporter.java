package kausar3.mst.main;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ResultExporter {

    private static final String BASE_PATH = "src/main/resources/";
    private static final String[] DATASETS = { "small", "medium", "large", "extra" };

    // структура для одной строки результата
    static class Row {
        String dataset;
        int graphId;
        int vertices;
        int edges;
        int primCost;
        int kruskalCost;
        double primTime;
        double kruskalTime;
        int primOps;
        int kruskalOps;
        boolean costMatch;
    }

    public static void main(String[] args) {
        try {
            // 1. Собираем все строки из всех results_*.json
            List<Row> rows = new ArrayList<>();
            for (String dataset : DATASETS) {
                String fileName = BASE_PATH + "results_" + dataset + ".json";
                if (!Files.exists(Path.of(fileName))) {
                    System.out.println("⚠ Skipping (file not found): " + fileName);
                    continue;
                }
                rows.addAll(readDatasetResults(fileName, dataset));
            }

            // 2. Пишем CSV для отчёта/Excel
            writeCsv(rows, BASE_PATH + "results_summary.csv");

            // 3. Пишем красиво выровненный текст README
            writePrettyTable(rows, BASE_PATH + "results_summary_pretty.txt");

            System.out.println("✅ Export complete.");
            System.out.println("   → " + BASE_PATH + "results_summary.csv");
            System.out.println("   → " + BASE_PATH + "results_summary_pretty.txt");

        } catch (Exception e) {
            System.err.println("❌ Error in ResultExporter: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // читает один results_*.json и возвращает список строк Row
    private static List<Row> readDatasetResults(String filePath, String datasetName) throws IOException {
        Gson gson = new Gson();
        JsonObject root = gson.fromJson(new FileReader(filePath), JsonObject.class);
        JsonArray results = root.getAsJsonArray("results");

        List<Row> rows = new ArrayList<>();

        for (JsonElement elem : results) {
            JsonObject r = elem.getAsJsonObject();

            Row row = new Row();
            row.dataset = datasetName;
            row.graphId = r.get("graph_id").getAsInt();

            JsonObject stats = r.getAsJsonObject("input_stats");
            row.vertices = stats.get("vertices").getAsInt();
            row.edges = stats.get("edges").getAsInt();

            JsonObject prim = r.getAsJsonObject("prim");
            row.primCost = prim.get("total_cost").getAsInt();
            row.primOps = prim.get("operations_count").getAsInt();
            row.primTime = prim.get("execution_time_ms").getAsDouble();

            JsonObject kruskal = r.getAsJsonObject("kruskal");
            row.kruskalCost = kruskal.get("total_cost").getAsInt();
            row.kruskalOps = kruskal.get("operations_count").getAsInt();
            row.kruskalTime = kruskal.get("execution_time_ms").getAsDouble();

            if (r.has("cost_match")) {
                row.costMatch = r.get("cost_match").getAsBoolean();
            } else {
                row.costMatch = (row.primCost == row.kruskalCost);
            }

            rows.add(row);
        }

        return rows;
    }

    // создаёт CSV с заголовками
    private static void writeCsv(List<Row> rows, String csvPath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvPath))) {
            writer.println("Dataset,Graph_ID,Vertices,Edges,Prim_Cost,Kruskal_Cost,Prim_Time_ms,Kruskal_Time_ms,Prim_Ops,Kruskal_Ops,Cost_Match");

            for (Row row : rows) {
                writer.printf(
                        Locale.US,
                        "%s,%d,%d,%d,%d,%d,%.3f,%.3f,%d,%d,%b%n",
                        row.dataset,
                        row.graphId,
                        row.vertices,
                        row.edges,
                        row.primCost,
                        row.kruskalCost,
                        row.primTime,
                        row.kruskalTime,
                        row.primOps,
                        row.kruskalOps,
                        row.costMatch
                );
            }
        }
    }

    // создаёт человеко-читаемую таблицу с колонками фиксированной ширины
    private static void writePrettyTable(List<Row> rows, String prettyPath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(prettyPath))) {

            String header = String.format(
                    "%-7s | %-7s | %-8s | %-7s | %-9s | %-12s | %-15s | %-9s | %-12s | %-10s%n",
                    "Dataset", "GraphID", "Vertices", "Edges",
                    "MST Cost", "Prim Time", "Kruskal Time",
                    "PrimOps", "KruskalOps", "Match?"
            );

            String bar = repeat("-", header.length());

            writer.println(bar);
            writer.print(header);
            writer.println(bar);

            for (Row row : rows) {
                writer.printf(
                        Locale.US,
                        "%-7s | %-7d | %-8d | %-7d | %-9d | %-12.3f | %-15.3f | %-9d | %-12d | %-10s%n",
                        row.dataset,
                        row.graphId,
                        row.vertices,
                        row.edges,
                        row.primCost,      // MST cost is same for both (or should be)
                        row.primTime,
                        row.kruskalTime,
                        row.primOps,
                        row.kruskalOps,
                        row.costMatch ? "true" : "false"
                );
            }

            writer.println(bar);
        }
    }

    private static String repeat(String s, int n) {
        return s.repeat(Math.max(0, n));
    }
}
