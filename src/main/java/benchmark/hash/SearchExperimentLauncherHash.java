package benchmark.hash;

import trees.arbre.recherche.*;
import benchmark.*;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class SearchExperimentLauncherHash {

    private static final String OUTPUT =
            "experiments/data/search_hash.csv";

    public static void main(String[] args) throws Exception {

        SearchBenchmarkConfig config = new SearchBenchmarkConfig(
                new int[]{1_000, 5_000, 10_000, 20_000, 50_000, 100_000},
                5,
                3
        );

        SearchBenchmarkRunner runner =
                new SearchBenchmarkRunner(config);

        List<SearchBenchmarkResult> results = new ArrayList<>();

        results.addAll(runner.benchmark("Hash-Chaining",
                HashTableDynamicChaining::new));

        results.addAll(runner.benchmark("Cuckoo",
                CuckooHashTable::new));

        save(results);
    }

    private static void save(List<SearchBenchmarkResult> results)
            throws Exception {

        try (FileWriter w = new FileWriter(OUTPUT)) {
            w.write("structure,operation,size,timeMs\n");
            for (SearchBenchmarkResult r : results)
                w.write(r.toCSV() + "\n");
        }
    }
}
