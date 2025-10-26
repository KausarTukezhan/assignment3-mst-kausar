package kausar3.mst.algorithms;

import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;

import java.util.*;

public class Prim {
    public static Map<String, Object> runMST(Graph graph) {
        long startTime = System.nanoTime();
        int operations = 0;

        Map<String, List<Edge>> adj = graph.buildAdjacencyList();
        Set<String> visited = new HashSet<>();
        List<Edge> mstEdges = new ArrayList<>();
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.weight));

        // Начинаем с первой вершины
        String start = graph.getVertices().get(0);
        visited.add(start);
        pq.addAll(adj.get(start));

        while (!pq.isEmpty() && mstEdges.size() < graph.getVertices().size() - 1) {
            Edge edge = pq.poll();
            operations++;

            if (visited.contains(edge.to)) continue;

            visited.add(edge.to);
            mstEdges.add(edge);
            for (Edge next : adj.get(edge.to)) {
                if (!visited.contains(next.to)) pq.add(next);
            }
        }

        long endTime = System.nanoTime();
        double execTimeMs = (endTime - startTime) / 1_000_000.0;

        int totalCost = mstEdges.stream().mapToInt(e -> e.weight).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mst_edges", mstEdges);
        result.put("total_cost", totalCost);
        result.put("operations_count", operations);
        result.put("execution_time_ms", execTimeMs);
        return result;
    }
}
