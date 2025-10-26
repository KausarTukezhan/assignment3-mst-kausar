package kausar3.mst.main;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class GraphGenerator {

    private static final Random rand = new Random();

    /**
     * Генерирует связный граф.
     * Сначала строим остовную цепочку, чтобы точно была связность,
     * затем добавляем случайные рёбра.
     */
    public static Graph generateConnectedGraph(int verticesCount, int edgesCount) {
        List<String> vertices = new ArrayList<>();
        for (int i = 1; i <= verticesCount; i++) {
            vertices.add("V" + i);
        }

        List<Edge> edges = new ArrayList<>();
        Set<String> used = new HashSet<>();

        // Шаг 1. Гарантируем связность: соединяем цепочкой
        for (int i = 0; i < verticesCount - 1; i++) {
            String a = vertices.get(i);
            String b = vertices.get(i + 1);
            int w = rand.nextInt(90) + 10;
            edges.add(new Edge(a, b, w));
            used.add(a + "-" + b);
            used.add(b + "-" + a);
        }

        // Шаг 2. Добавляем случайные рёбра
        while (edges.size() < edgesCount) {
            String a = vertices.get(rand.nextInt(verticesCount));
            String b = vertices.get(rand.nextInt(verticesCount));
            if (a.equals(b)) continue;
            String key = a + "-" + b;
            String rev = b + "-" + a;
            if (used.contains(key) || used.contains(rev)) continue;

            int w = rand.nextInt(90) + 10;
            edges.add(new Edge(a, b, w));
            used.add(key);
            used.add(rev);
        }

        return new Graph(vertices, edges);
    }

    /**
     * Создаёт dataset с нужным количеством графов и сохраняет в JSON.
     */
    public static void generateDataset(String filename, int graphCount, int minVertices, int maxVertices, String type) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> output = new LinkedHashMap<>();
        List<Map<String, Object>> graphsList = new ArrayList<>();

        for (int id = 1; id <= graphCount; id++) {
            int vCount = rand.nextInt(maxVertices - minVertices + 1) + minVertices;
            int eCount = Math.max(vCount - 1, rand.nextInt(vCount * 2)); // гарантируем хотя бы связность

            Graph g = generateConnectedGraph(vCount, eCount);

            Map<String, Object> graphJson = new LinkedHashMap<>();
            graphJson.put("id", id);

            // Поле meta
            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("type", type);
            meta.put("description", vCount + " vertices, " + eCount + " edges (connected)");
            graphJson.put("meta", meta);

            // Вершины
            graphJson.put("nodes", g.getVertices());

            // Рёбра
            List<Map<String, Object>> edgesJson = new ArrayList<>();
            for (Edge e : g.getEdges()) {
                Map<String, Object> edgeData = new LinkedHashMap<>();
                edgeData.put("from", e.from);
                edgeData.put("to", e.to);
                edgeData.put("weight", e.weight);
                edgesJson.add(edgeData);
            }
            graphJson.put("edges", edgesJson);
            graphsList.add(graphJson);
        }

        output.put("graphs", graphsList);

        try (FileWriter writer = new FileWriter("src/main/resources/" + filename)) {
            gson.toJson(output, writer);
        }

        System.out.println("✅ " + filename + " created (" + graphCount + " graphs, " + type + ")");
    }

    public static void main(String[] args) throws IOException {
        // (5) small < 30
        generateDataset("input_small.json", 5, 5, 30, "small");

        // (10) medium < 300
        generateDataset("input_medium.json", 10, 50, 300, "medium");

        // (10) large < 1000
        generateDataset("input_large.json", 10, 400, 1000, "large");

        // (5) extra < 3000
        generateDataset("input_extra.json", 5, 1000, 3000, "extra");
    }
}

