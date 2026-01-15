package benchmark.numeric;

import benchmark.*;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import trees.arbre.recherche.*;

public class SearchExperimentLauncherOrdered {

    private static final String OUTPUT =
            "experiments/data/search_ordered.csv";

    public static void main(String[] args) throws Exception {

        SearchBenchmarkConfig config = new SearchBenchmarkConfig(
                new int[]{1_000, 5_000, 10_000, 20_000, 50_000, 100_000},
                5,
                3
        );

        SearchBenchmarkRunner runner =
                new SearchBenchmarkRunner(config);

        List<SearchBenchmarkResult> results = new ArrayList<>();

        results.addAll(runner.benchmark("BTree",
                () -> new BTree(2)));

        results.addAll(runner.benchmark("B+Tree",
                () -> new BPlusTree(2)));

        results.addAll(runner.benchmark("ABR",
                BinarySearchTree::new));

        results.addAll(runner.benchmark("AVL",
                AVLTree::new));

        results.addAll(runner.benchmark("ARN",
                RedBlackTree::new));

        results.addAll(runner.benchmark("2-3-4",
                TwoThreeFourTree::new));

        results.addAll(runner.benchmark("Treap",
                Treap::new));

        results.addAll(runner.benchmark("Splay",
                SplayTree::new));

        results.addAll(runner.benchmark("SkipList",
                SkipList::new));

        results.addAll(runner.benchmark("SortedArray",
                DichotomicSearchArray::new));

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
