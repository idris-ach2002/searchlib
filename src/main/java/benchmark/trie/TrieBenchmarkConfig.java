package benchmark.trie;

public class TrieBenchmarkConfig {

    public static final String ALPHABET =
            "abcdefghijklmnopqrstuvwxyz";

    public final int[] sizes;
    public final int repetitions;
    public final int warmupRuns;
    public final int wordLength;

    public TrieBenchmarkConfig(
            int[] sizes,
            int repetitions,
            int warmupRuns
    ) {
        this.sizes = sizes;
        this.repetitions = repetitions;
        this.warmupRuns = warmupRuns;
        this.wordLength = 10;
    }
}
