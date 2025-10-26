package kausar3.mst.main;

import kausar3.mst.graph.*;
import kausar3.mst.algorithms.*;

import java.util.*;

public class RunMST {
    public static void main(String[] args) {
        // === 1. Пример простого графа ===
        List<String> vertices = Arrays.asList("A", "B", "C", "D", "E");
        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 4),
                new Edge("A", "C", 3),
                new Edge("B", "C", 2),
                new Edge("B", "D", 5),
                new Edge("C", "D", 7),
                new Edge("C", "E", 8),
                new Edge("D", "E", 6)
        );

        Graph graph = new Graph(vertices, edges);
        System.out.println("Graph loaded: " + graph);

        // === 2. Запуск Prim ===
        Map<String, Object> primResult = Prim.runMST(graph);
        System.out.println("\n--- Prim's Algorithm ---");
        System.out.println("MST edges: " + primResult.get("mst_edges"));
        System.out.println("Total cost: " + primResult.get("total_cost"));
        System.out.println("Operations: " + primResult.get("operations_count"));
        System.out.println("Time (ms): " + primResult.get("execution_time_ms"));

        // === 3. Запуск Kruskal ===
        Map<String, Object> kruskalResult = Kruskal.runMST(graph);
        System.out.println("\n--- Kruskal's Algorithm ---");
        System.out.println("MST edges: " + kruskalResult.get("mst_edges"));
        System.out.println("Total cost: " + kruskalResult.get("total_cost"));
        System.out.println("Operations: " + kruskalResult.get("operations_count"));
        System.out.println("Time (ms): " + kruskalResult.get("execution_time_ms"));

        // === 4. Проверка совпадения итоговой стоимости ===
        if (Objects.equals(
                primResult.get("total_cost"),
                kruskalResult.get("total_cost"))
        ) {
            System.out.println("\n✅ Both algorithms produced the same MST cost.");
        } else {
            System.out.println("\n⚠️ Different MST costs! Check implementation.");
        }
    }
}
