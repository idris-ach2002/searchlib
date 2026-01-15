package benchmark;

import core.SearchStructure;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SearchBenchmarkRunner {

    private final SearchBenchmarkConfig config;

    public SearchBenchmarkRunner(SearchBenchmarkConfig config) {
        this.config = config;
    }

    public List<SearchBenchmarkResult> benchmark(
            String name,
            Supplier<SearchStructure> factory
    ) {

        List<SearchBenchmarkResult> results = new ArrayList<>();

        for (int n : config.sizes) {

            // Préparation des données
            int[] data = generateData(n);

            // ---------------- INSERT ----------------
            SearchStructure structure = factory.get();

            warmupInsert(structure, data);

            long insertTime = measure(() -> {
                for (int x : data) structure.insert(x);
            });

            results.add(new SearchBenchmarkResult(
                    name, "INSERT", n,
                    insertTime / 1_000_000.0
            ));

            // ---------------- SEARCH ----------------
            warmupSearch(structure, data);

            long searchTime = measure(() -> {
                for (int x : data) structure.contains(x);
            });

            results.add(new SearchBenchmarkResult(
                    name, "SEARCH", n,
                    searchTime / 1_000_000.0
            ));

            // ---------------- DELETE ----------------
            warmupDelete(structure, data);

            long deleteTime = measure(() -> {
                for (int x : data) structure.delete(x);
            });

            results.add(new SearchBenchmarkResult(
                    name, "DELETE", n,
                    deleteTime / 1_000_000.0
            ));
        }

        return results;
    }

    /* ===================== */

    private int[] generateData(int n) {
        int[] data = new int[n];
        for (int i = 0; i < n; i++) data[i] = i;
        return data;
    }

    private void warmupInsert(SearchStructure s, int[] data) {
        for (int i = 0; i < config.warmupRuns; i++) {
            SearchStructure tmp = s;
            for (int x : data) tmp.insert(x);
        }
    }

    private void warmupSearch(SearchStructure s, int[] data) {
        for (int i = 0; i < config.warmupRuns; i++)
            for (int x : data) s.contains(x);
    }

    private void warmupDelete(SearchStructure s, int[] data) {
        for (int i = 0; i < config.warmupRuns; i++)
            for (int x : data) s.delete(x);
    }

    private long measure(Runnable r) {
        long start = System.nanoTime();
        r.run();
        return System.nanoTime() - start;
    }
}
