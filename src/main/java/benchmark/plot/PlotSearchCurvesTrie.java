package benchmark.plot;

import org.jfree.chart.*;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Courbes de performance pour les structures lexicales (Tries)
 */
public class PlotSearchCurvesTrie {

    private static final String INPUT =
            "experiments/data/search_trie.csv";

    private static final String OUTPUT =
            "experiments/plots/";

    public static void main(String[] args) throws Exception {

        Files.createDirectories(Paths.get(OUTPUT));

        Map<String, Map<String, XYSeries>> data = load();

        for (String operation : data.keySet()) {
            plot(operation, data.get(operation));
        }
    }

    private static Map<String, Map<String, XYSeries>> load()
            throws IOException {

        Map<String, Map<String, XYSeries>> map = new HashMap<>();

        try (BufferedReader br =
                     Files.newBufferedReader(Paths.get(INPUT))) {

            br.readLine();
            String line;

            while ((line = br.readLine()) != null) {

                String[] p = line.split(",");

                String structure = p[0];
                String operation = p[1];
                int size = Integer.parseInt(p[2]);
                double time = Double.parseDouble(p[3]);

                map.computeIfAbsent(operation, k -> new HashMap<>())
                   .computeIfAbsent(structure, k -> new XYSeries(structure))
                   .add(size, time);
            }
        }
        return map;
    }

    private static void plot(String operation,
                             Map<String, XYSeries> series)
            throws IOException {

        XYSeriesCollection dataset = new XYSeriesCollection();
        series.values().forEach(dataset::addSeries);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Tries — " + operation,
                "Nombre de clés",
                "Temps (ms)",
                dataset
        );

        style(chart, dataset);

        ChartUtils.saveChartAsPNG(
                new File(OUTPUT + "trie_" + operation + ".png"),
                chart, 1100, 750
        );
    }

    private static void style(JFreeChart chart,
                              XYSeriesCollection dataset) {

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer r = new XYLineAndShapeRenderer();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);

        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            r.setSeriesStroke(i, new BasicStroke(2.5f));
            r.setSeriesShapesVisible(i, false);
        }
        plot.setRenderer(r);
    }
}
