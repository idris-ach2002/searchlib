package benchmark.trie;

import benchmark.*;
import trees.arbre.recherche.*;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;


public class SearchExperimentLauncherTrie {

    private static final String OUTPUT =
            "experiments/data/search_trie.csv";

    private static final int WORD_LENGTH = 10;
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";

    public static void main(String[] args) throws Exception {

        int[] sizes = {1_000, 5_000, 10_000, 20_000, 50_000};

        TrieBenchmarkConfig config =
                new TrieBenchmarkConfig(sizes, 5, 3);

        TrieBenchmarkRunner runner =
                new TrieBenchmarkRunner(config);

        List<SearchBenchmarkResult> results = new ArrayList<>();

        results.addAll(runner.benchmark("Trie",
                Trie::new));

       // results.addAll(runner.benchmark("BinaryTrie",
            //    BinaryTrie::new));
//
        //results.addAll(runner.benchmark("Patricia",
            //    PatriciaTrie::new));

        results.addAll(runner.benchmark("PatriciaString",
                PatriciaTrieString::new));

        results.addAll(runner.benchmark("Briandais",
                BriandaisTree::new));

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
