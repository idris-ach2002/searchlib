package benchmark;

public record SearchBenchmarkResult(
        String structure,
        String operation,
        int size,
        double averageTimeMs
) {
    public String toCSV() {
        return structure + "," + operation + "," + size + "," + averageTimeMs;
    }
}
