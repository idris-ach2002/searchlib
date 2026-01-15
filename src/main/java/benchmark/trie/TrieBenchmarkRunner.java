package benchmark.trie;

import benchmark.*;
import core.StringSearchStructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public class TrieBenchmarkRunner {

    private final TrieBenchmarkConfig config;
    private final Random rnd = new Random();

    public TrieBenchmarkRunner(TrieBenchmarkConfig config) {
        this.config = config;
    }

    public List<SearchBenchmarkResult> benchmark(
            String name,
            Supplier<StringSearchStructure> factory
    ) {

        List<SearchBenchmarkResult> results = new ArrayList<>();

        for (int n : config.sizes) {

            String[] data = generateWords(n);

            // INSERT
            StringSearchStructure structure = factory.get();
            warmupInsert(structure, data);

            long insertTime = measure(() -> {
                for (String s : data) structure.insert(s);
            });

            results.add(new SearchBenchmarkResult(
                    name, "INSERT", n, insertTime / 1_000_000.0
            ));

            // SEARCH
            warmupSearch(structure, data);

            long searchTime = measure(() -> {
                for (String s : data) structure.contains(s);
            });

            results.add(new SearchBenchmarkResult(
                    name, "SEARCH", n, searchTime / 1_000_000.0
            ));

            // DELETE
            warmupDelete(structure, data);

            long deleteTime = measure(() -> {
                for (String s : data) structure.delete(s);
            });

            results.add(new SearchBenchmarkResult(
                    name, "DELETE", n, deleteTime / 1_000_000.0
            ));
        }

        return results;
    }

    /* ===================== */

    private String[] generateWords(int n) {
        String[] words = new String[n];
        for (int i = 0; i < n; i++)
            words[i] = randomWord();
        return words;
    }

    private String randomWord() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < config.wordLength; i++) {
            sb.append(
                TrieBenchmarkConfig.ALPHABET.charAt(
                    rnd.nextInt(TrieBenchmarkConfig.ALPHABET.length())
                )
            );
        }
        return sb.toString();
    }

    private void warmupInsert(StringSearchStructure s, String[] data) {
        for (int i = 0; i < config.warmupRuns; i++)
            for (String x : data) s.insert(x);
    }

    private void warmupSearch(StringSearchStructure s, String[] data) {
        for (int i = 0; i < config.warmupRuns; i++)
            for (String x : data) s.contains(x);
    }

    private void warmupDelete(StringSearchStructure s, String[] data) {
        for (int i = 0; i < config.warmupRuns; i++)
            for (String x : data) s.delete(x);
    }

    private long measure(Runnable r) {
        long start = System.nanoTime();
        r.run();
        return System.nanoTime() - start;
    }
}
