package kausar3.mst.main;

import kausar3.mst.graph.Edge;
import kausar3.mst.graph.Graph;
import kausar3.mst.algorithms.Kruskal;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GraphVisualizer extends JPanel {

    public enum Mode {
        FULL,      // рисуем все рёбра (серые) + MST (красные)
        MST_ONLY   // рисуем только MST (красные)
    }

    private final Graph graph;
    private final List<Edge> mstEdges;
    private final Map<String, Point> positions;
    private final Mode mode;

    public GraphVisualizer(Graph graph, Mode mode) {
        this.graph = graph;
        this.mode = mode;

        // посчитать MST через Краскал
        Map<String, Object> mstResult = Kruskal.runMST(graph);
        @SuppressWarnings("unchecked")
        List<Edge> mstEdgesTmp = (List<Edge>) mstResult.get("mst_edges");
        this.mstEdges = mstEdgesTmp;

        // сгенерировать координаты вершин по окружности или по спирали
        this.positions = new HashMap<>();
        int n = graph.getVertices().size();

        // адаптивный радиус и подписи
        // чем больше граф, тем больше радиус (чтобы точки не налазили сильно)
        int radius = n <= 40 ? 200 : (n <= 150 ? 260 : 320);
        int centerX = radius + 100;
        int centerY = radius + 100;

        for (int i = 0; i < n; i++) {
            double angle = 2.0 * Math.PI * i / n;
            int x = centerX + (int) (radius * Math.cos(angle));
            int y = centerY + (int) (radius * Math.sin(angle));
            positions.put(graph.getVertices().get(i), new Point(x, y));
        }

        int size = radius * 2 + 200;
        setPreferredSize(new Dimension(size, size));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics gBase) {
        super.paintComponent(gBase);

        Graphics2D g = (Graphics2D) gBase;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. при режиме FULL рисуем все рёбра
        if (mode == Mode.FULL) {
            g.setColor(Color.LIGHT_GRAY);
            g.setStroke(new BasicStroke(1f));
            for (Edge e : graph.getEdges()) {
                Point a = positions.get(e.from);
                Point b = positions.get(e.to);
                if (a == null || b == null) continue;
                g.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        // 2. рисуем MST рёбра жирно красным
        g.setColor(new Color(220, 0, 0));
        g.setStroke(new BasicStroke( (mode == Mode.MST_ONLY) ? 2f : 3f ));
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));

        for (Edge e : mstEdges) {
            Point a = positions.get(e.from);
            Point b = positions.get(e.to);
            if (a == null || b == null) continue;
            g.drawLine(a.x, a.y, b.x, b.y);

            // подпись веса (для очень большого графа веса можно не читать - но оставим)
            int midX = (a.x + b.x) / 2;
            int midY = (a.y + b.y) / 2;
            if (graph.getVertices().size() <= 80) { // чтобы не лупило текстом в huge графах
                g.drawString(String.valueOf(e.weight), midX, midY);
            }
        }

        // 3. рисуем вершины
        for (Map.Entry<String, Point> entry : positions.entrySet()) {
            String name = entry.getKey();
            Point p = entry.getValue();

            // кружок вершины
            g.setColor(new Color(30, 30, 30));
            int r = (graph.getVertices().size() <= 80) ? 8 : 4; // крупнее точки для small/medium
            g.fillOval(p.x - r, p.y - r, r * 2, r * 2);

            // подпись имён вершин только если граф не огромный
            if (graph.getVertices().size() <= 80) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                g.drawString(name, p.x + 10, p.y - 10);
            }
        }

        // 4. легенда
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString("Gray: all possible roads", 20, 20);
        g.setColor(new Color(220, 0, 0));
        g.setStroke(new BasicStroke(3f));
        g.drawLine(20, 35, 60, 35);
        g.setColor(Color.BLACK);
        g.drawString("Red: chosen MST roads", 70, 40);
    }

    public static void showGraphWindow(Graph graph, String title, Mode mode) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new GraphVisualizer(graph, mode));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

