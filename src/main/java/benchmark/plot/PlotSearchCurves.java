package benchmark.plot;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.awt.*;

/**
 * Génération des courbes de performance pour
 * les structures de recherche.
 *
 * Courbes séparées par opération :
 * INSERT / SEARCH / DELETE
 */
public class PlotSearchCurves {

    private static final String INPUT_CSV =
            "experiments/data/search_ordered.csv";

    private static final String OUTPUT_DIR =
            "experiments/plots/";

    public static void main(String[] args) throws Exception {

        Files.createDirectories(Paths.get(OUTPUT_DIR));

        Map<String, Map<String, XYSeries>> data = loadData();

        for (String operation : data.keySet()) {
            generateChart(operation, data.get(operation));
        }
    }

    /**
     * Lecture du CSV :
     * operation -> (structure -> XYSeries)
     */
    private static Map<String, Map<String, XYSeries>> loadData()
            throws IOException {

        Map<String, Map<String, XYSeries>> result = new HashMap<>();

        try (BufferedReader br =
                     Files.newBufferedReader(Paths.get(INPUT_CSV))) {

            String line = br.readLine(); // header

            while ((line = br.readLine()) != null) {

                String[] parts = line.split(",");

                String structure = parts[0];
                String operation = parts[1];
                int size = Integer.parseInt(parts[2]);
                double time = Double.parseDouble(parts[3]);

                result
                    .computeIfAbsent(operation, k -> new HashMap<>())
                    .computeIfAbsent(structure, k -> new XYSeries(structure))
                    .add(size, time);
            }
        }
        return result;
    }

    /**
     * Génère une courbe pour une opération donnée
     */
    private static void generateChart(
            String operation,
            Map<String, XYSeries> seriesMap
    ) throws IOException {

        XYSeriesCollection dataset = new XYSeriesCollection();

        for (XYSeries s : seriesMap.values()) {
            dataset.addSeries(s);
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Performance — " + operation,
                "Nombre d'éléments (n)",
                "Temps moyen (ms)",
                dataset
        );

        NumberAxis xAxis =
                (NumberAxis) chart.getXYPlot().getDomainAxis();
        xAxis.setStandardTickUnits(
                NumberAxis.createIntegerTickUnits()
        );

        NumberAxis yAxis =
                (NumberAxis) chart.getXYPlot().getRangeAxis();
        yAxis.setAutoRangeIncludesZero(true);

        styleChart(chart, dataset);

        String fileName =
                "search_" + operation.toLowerCase() + ".png";

        ChartUtils.saveChartAsPNG(
                new File(OUTPUT_DIR + fileName),
                chart,
                1100,
                750
        );

        System.out.println(
                "Courbe générée : " + OUTPUT_DIR + fileName
        );
    }

    /**
     * Style visuel des courbes
     */
    private static void styleChart(
            JFreeChart chart,
            XYSeriesCollection dataset
    ) {

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer =
                new XYLineAndShapeRenderer();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);

        chart.getTitle().setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        plot.getDomainAxis().setLabelFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        plot.getRangeAxis().setLabelFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            renderer.setSeriesStroke(
                    i, new BasicStroke(2.5f)
            );
            renderer.setSeriesShapesVisible(i, false);
        }

        plot.setRenderer(renderer);
    }
}
