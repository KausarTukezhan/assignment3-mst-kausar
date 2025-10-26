package kausar3.mst.main;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;
import kausar3.mst.main.GraphVisualizer.Mode;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ShowGraphsForAllDatasets {

    private static class DatasetVisPlan {
        String datasetName;
        int graphIndex; // какой граф брать из массива graphs (0 = первый)
        Mode mode;

        DatasetVisPlan(String datasetName, int graphIndex, Mode mode) {
            this.datasetName = datasetName;
            this.graphIndex = graphIndex;
            this.mode = mode;
        }
    }

    public static void main(String[] args) throws Exception {

        // План визуализации:
        // small -> FULL (все рёбра)
        // medium, large, extra -> MST_ONLY (только остов)
        DatasetVisPlan[] plans = new DatasetVisPlan[] {
                new DatasetVisPlan("small", 0, Mode.FULL),
                new DatasetVisPlan("medium", 0, Mode.MST_ONLY),
                new DatasetVisPlan("large", 0, Mode.MST_ONLY),
                new DatasetVisPlan("extra", 0, Mode.MST_ONLY)
        };

        for (DatasetVisPlan plan : plans) {
            String filePath = "src/main/resources/input_" + plan.datasetName + ".json";
            System.out.println("Opening graph " + plan.graphIndex + " from: " + filePath);

            try {
                Graph g = loadGraphByIndex(filePath, plan.graphIndex);
                GraphVisualizer.showGraphWindow(
                        g,
                        "Graph " + (plan.graphIndex + 1) + " (" + plan.datasetName + " dataset)",
                        plan.mode
                );
            } catch (Exception e) {
                System.err.println("Could not visualize dataset " + plan.datasetName + ": " + e.getMessage());
            }
        }
    }

    private static Graph loadGraphByIndex(String filePath, int idx) throws Exception {
        Gson gson = new Gson();
        JsonObject root = gson.fromJson(new FileReader(filePath), JsonObject.class);

        JsonArray graphsArray = root.getAsJsonArray("graphs");
        JsonObject graphJson = graphsArray.get(idx).getAsJsonObject();

        // nodes
        Type listType = new TypeToken<List<String>>(){}.getType();
        List<String> vertices = gson.fromJson(graphJson.get("nodes"), listType);

        // edges
        List<Edge> edges = new ArrayList<>();
        for (JsonElement eElem : graphJson.getAsJsonArray("edges")) {
            JsonObject eObj = eElem.getAsJsonObject();
            edges.add(new Edge(
                    eObj.get("from").getAsString(),
                    eObj.get("to").getAsString(),
                    eObj.get("weight").getAsInt()
            ));
        }

        return new Graph(vertices, edges);
    }
}

