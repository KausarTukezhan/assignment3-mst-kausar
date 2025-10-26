package kausar3.mst.main;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;
import kausar3.mst.algorithms.Prim;
import kausar3.mst.algorithms.Kruskal;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class JsonRunner {

    // загружаем графы из файла input_*.json
    public static List<Map<String, Object>> loadRawGraphs(String filePath) throws IOException {
        Gson gson = new Gson();
        Reader reader = new FileReader(filePath);

        JsonObject json = gson.fromJson(reader, JsonObject.class);
        JsonArray graphsArray = json.getAsJsonArray("graphs");

        List<Map<String, Object>> rawGraphs = new ArrayList<>();

        for (JsonElement gElem : graphsArray) {
            JsonObject gObj = gElem.getAsJsonObject();

            // читаем id
            int id = gObj.get("id").getAsInt();

            // читаем meta (type, description)
            JsonObject metaObj = gObj.getAsJsonObject("meta");
            String type = metaObj.get("type").getAsString();
            String description = metaObj.get("description").getAsString();

            // читаем вершины
            Type listType = new TypeToken<List<String>>(){}.getType();
            List<String> vertices = new Gson().fromJson(gObj.get("nodes"), listType);

            // читаем рёбра
            List<Edge> edges = new ArrayList<>();
            JsonArray edgeArray = gObj.getAsJsonArray("edges");
            for (JsonElement eElem : edgeArray) {
                JsonObject eObj = eElem.getAsJsonObject();
                String from = eObj.get("from").getAsString();
                String to = eObj.get("to").getAsString();
                int weight = eObj.get("weight").getAsInt();
                edges.add(new Edge(from, to, weight));
            }

            Map<String, Object> packed = new LinkedHashMap<>();
            packed.put("id", id);
            packed.put("type", type);
            packed.put("description", description);
            packed.put("graph", new Graph(vertices, edges));

            rawGraphs.add(packed);
        }

        reader.close();
        return rawGraphs;
    }

    // сохраняем результаты в results_*.json
    public static void saveResults(List<Map<String, Object>> results, String filePath) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("results", results);

        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(wrapper, writer);
        }
    }

    // обрабатываем один dataset (например small)
    public static void processDataset(String inputFile, String outputFile, String datasetName) throws IOException {
        System.out.println("▶ Processing dataset: " + datasetName);

        List<Map<String, Object>> rawGraphs = loadRawGraphs(inputFile);
        List<Map<String, Object>> resultsForThisDataset = new ArrayList<>();

        for (Map<String, Object> item : rawGraphs) {
            int id = (int) item.get("id");
            String type = (String) item.get("type");
            String description = (String) item.get("description");
            Graph g = (Graph) item.get("graph");

            System.out.println("   Graph #" + id + " (" + type + "): " + description);

            Map<String, Object> primResult = Prim.runMST(g);
            Map<String, Object> kruskalResult = Kruskal.runMST(g);

            Map<String, Object> record = new LinkedHashMap<>();
            record.put("dataset", datasetName);
            record.put("graph_id", id);

            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("type", type);
            meta.put("description", description);
            record.put("meta", meta);

            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("vertices", g.getVertices().size());
            stats.put("edges", g.getEdges().size());
            record.put("input_stats", stats);

            record.put("prim", primResult);
            record.put("kruskal", kruskalResult);

            // очень важно для отчёта и тестов:
            // совпадают ли стоимости MST
            boolean sameCost = Objects.equals(
                    primResult.get("total_cost"),
                    kruskalResult.get("total_cost")
            );
            record.put("cost_match", sameCost);

            resultsForThisDataset.add(record);
        }

        saveResults(resultsForThisDataset, outputFile);
        System.out.println("   ✅ Saved -> " + outputFile + "\n");
    }

    public static void main(String[] args) {
        try {
            processDataset(
                    "src/main/resources/input_small.json",
                    "src/main/resources/results_small.json",
                    "small"
            );

            processDataset(
                    "src/main/resources/input_medium.json",
                    "src/main/resources/results_medium.json",
                    "medium"
            );

            processDataset(
                    "src/main/resources/input_large.json",
                    "src/main/resources/results_large.json",
                    "large"
            );

            processDataset(
                    "src/main/resources/input_extra.json",
                    "src/main/resources/results_extra.json",
                    "extra"
            );

            System.out.println("✅ All datasets processed.");

        } catch (IOException e) {
            System.err.println("❌ I/O error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
