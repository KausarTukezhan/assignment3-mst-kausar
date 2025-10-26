package kausar3.mst.tests;

import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;
import kausar3.mst.algorithms.Prim;
import kausar3.mst.algorithms.Kruskal;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MSTTest {

    // достаём список рёбер из результата runMST(...)
    private List<Edge> getMstEdges(Map<String, Object> result) {
        @SuppressWarnings("unchecked")
        List<Edge> edges = (List<Edge>) result.get("mst_edges");
        return edges;
    }

    //  проверка, что MST не содержит цикла (проверяем через Union-Find на самих MST рёбрах)
    private boolean isAcyclic(List<Edge> mstEdges, List<String> vertices) {
        Map<String, String> parent = new HashMap<>();
        for (String v : vertices) parent.put(v, v);

        // find
        java.util.function.Function<String, String> find = new java.util.function.Function<>() {
            @Override
            public String apply(String x) {
                if (!parent.get(x).equals(x)) {
                    parent.put(x, this.apply(parent.get(x)));
                }
                return parent.get(x);
            }
        };

        // union, return false if union would connect two nodes already in same set
        for (Edge e : mstEdges) {
            String ra = find.apply(e.from);
            String rb = find.apply(e.to);
            if (ra.equals(rb)) {
                return false; // цикл
            }
            parent.put(ra, rb);
        }
        return true;
    }

    // проверка что MST покрывает все вершины (граф связен после MST)
    private boolean isSpanning(List<Edge> mstEdges, List<String> vertices) {
        if (vertices.isEmpty()) return true;
        Map<String, List<String>> adj = new HashMap<>();
        for (String v : vertices) adj.put(v, new ArrayList<>());

        for (Edge e : mstEdges) {
            adj.get(e.from).add(e.to);
            adj.get(e.to).add(e.from);
        }

        // BFS/DFS из первой вершины
        Set<String> visited = new HashSet<>();
        Deque<String> dq = new ArrayDeque<>();
        dq.add(vertices.get(0));
        visited.add(vertices.get(0));

        while (!dq.isEmpty()) {
            String cur = dq.poll();
            for (String nxt : adj.get(cur)) {
                if (!visited.contains(nxt)) {
                    visited.add(nxt);
                    dq.add(nxt);
                }
            }
        }

        return visited.size() == vertices.size();
    }

    @Test
    public void testCorrectnessOnConnectedGraph() {
        // Создаём связный граф вручную
        // (маленький граф — такой же стиль, как твои small)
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

        Graph g = new Graph(vertices, edges);

        Map<String, Object> primResult = Prim.runMST(g);
        Map<String, Object> kruskalResult = Kruskal.runMST(g);

        // 1. Стоимость одинаковая
        assertEquals(
                primResult.get("total_cost"),
                kruskalResult.get("total_cost"),
                "Prim and Kruskal must have same MST total cost"
        );

        // 2. MST должен иметь V - 1 рёбер
        List<Edge> primMstEdges = getMstEdges(primResult);
        assertEquals(
                vertices.size() - 1,
                primMstEdges.size(),
                "MST must have V - 1 edges"
        );

        // 3. MST не содержит цикл
        assertTrue(
                isAcyclic(primMstEdges, vertices),
                "MST must be acyclic"
        );

        // 4. MST должен охватывать все вершины (связность)
        assertTrue(
                isSpanning(primMstEdges, vertices),
                "MST must connect all vertices"
        );

        // 5. Время неотрицательное
        double t1 = (double) primResult.get("execution_time_ms");
        double t2 = (double) kruskalResult.get("execution_time_ms");
        assertTrue(t1 >= 0.0, "Prim time must be non-negative");
        assertTrue(t2 >= 0.0, "Kruskal time must be non-negative");

        // 6. Операции неотрицательные
        int ops1 = (int) primResult.get("operations_count");
        int ops2 = (int) kruskalResult.get("operations_count");
        assertTrue(ops1 >= 0, "Prim ops must be non-negative");
        assertTrue(ops2 >= 0, "Kruskal ops must be non-negative");
    }

    @Test
    public void testDisconnectedGraphHandled() {
        // граф специально несвязный
        List<String> vertices = Arrays.asList("A", "B", "C", "D");
        List<Edge> edges = Arrays.asList(
                new Edge("A", "B", 5),
                // "C" и "D" вообще не связаны с A,B
                new Edge("C", "D", 7)
        );

        Graph g = new Graph(vertices, edges);

        Map<String, Object> primResult = Prim.runMST(g);
        Map<String, Object> kruskalResult = Kruskal.runMST(g);

        // Идея: для несвязного графа MST не может иметь V-1 рёбер
        List<Edge> primMstEdges = getMstEdges(primResult);

        boolean looksLikeFullTree = (primMstEdges.size() == vertices.size() - 1);
        // Мы ожидаем, что это НЕ полный остов, потому что граф несвязный
        assertFalse(
                looksLikeFullTree,
                "Disconnected graph should not produce full MST of size V-1"
        );
    }
}
