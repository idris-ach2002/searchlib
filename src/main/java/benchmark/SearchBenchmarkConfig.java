package benchmark;

public class SearchBenchmarkConfig {

    public final int[] sizes;
    public final int repetitions;
    public final int warmupRuns;

    public SearchBenchmarkConfig(
            int[] sizes,
            int repetitions,
            int warmupRuns
    ) {
        this.sizes = sizes;
        this.repetitions = repetitions;
        this.warmupRuns = warmupRuns;
    }
}
