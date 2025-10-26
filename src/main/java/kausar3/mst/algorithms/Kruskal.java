package kausar3.mst.algorithms;

import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;

import java.util.*;

public class Kruskal {
    static class UnionFind {
        private Map<String, String> parent = new HashMap<>();

        public void makeSet(List<String> vertices) {
            for (String v : vertices) parent.put(v, v);
        }

        public String find(String v) {
            if (!parent.get(v).equals(v))
                parent.put(v, find(parent.get(v)));
            return parent.get(v);
        }

        public void union(String a, String b) {
            String rootA = find(a);
            String rootB = find(b);
            if (!rootA.equals(rootB)) parent.put(rootA, rootB);
        }
    }

    public static Map<String, Object> runMST(Graph graph) {
        long startTime = System.nanoTime();
        int operations = 0;

        List<Edge> edges = new ArrayList<>(graph.getEdges());
        Collections.sort(edges);
        operations += edges.size();

        UnionFind uf = new UnionFind();
        uf.makeSet(graph.getVertices());

        List<Edge> mstEdges = new ArrayList<>();

        for (Edge e : edges) {
            String rootA = uf.find(e.from);
            String rootB = uf.find(e.to);
            operations++;

            if (!rootA.equals(rootB)) {
                mstEdges.add(e);
                uf.union(rootA, rootB);
            }
            if (mstEdges.size() == graph.getVertices().size() - 1)
                break;
        }

        long endTime = System.nanoTime();
        double execTimeMs = (endTime - startTime) / 1_000_000.0;
        int totalCost = mstEdges.stream().mapToInt(edge -> edge.weight).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mst_edges", mstEdges);
        result.put("total_cost", totalCost);
        result.put("operations_count", operations);
        result.put("execution_time_ms", execTimeMs);
        return result;
    }
}
