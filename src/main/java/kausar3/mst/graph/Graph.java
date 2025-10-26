package kausar3.mst.graph;

import java.util.*;

public class Graph {
    private List<String> vertices;
    private List<Edge> edges;

    public Graph(List<String> vertices, List<Edge> edges) {
        this.vertices = vertices;
        this.edges = edges;
    }

    public List<String> getVertices() {
        return vertices;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    // Список смежности для алгоритма Прима
    public Map<String, List<Edge>> buildAdjacencyList() {
        Map<String, List<Edge>> adj = new HashMap<>();
        for (String v : vertices) {
            adj.put(v, new ArrayList<>());
        }
        for (Edge e : edges) {
            adj.get(e.from).add(e);
            adj.get(e.to).add(new Edge(e.to, e.from, e.weight)); // двунаправленно
        }
        return adj;
    }

    @Override
    public String toString() {
        return "Graph{vertices=" + vertices.size() + ", edges=" + edges.size() + "}";
    }
}

