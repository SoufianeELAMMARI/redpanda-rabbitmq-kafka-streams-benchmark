package com.benchmark.model;


import java.util.List;
import java.util.stream.Collectors;

public class BenchmarkResult {
    private String name;
    private int sent;
    private int failed;
    private double durationSec;
    private double throughput;
    private long latencyAvgMicros;
    private long latencyP50Micros;
    private long latencyP99Micros;
    private long latencyP999Micros;

    public BenchmarkResult(String name, int sent, int failed, long durationNanos, List<Long> latencies) {
        this.name = name;
        this.sent = sent;
        this.failed = failed;
        this.durationSec = durationNanos / 1_000_000_000.0;
        this.throughput = sent > 0 ? sent / this.durationSec : 0;

        if (!latencies.isEmpty()) {
            List<Long> sorted = latencies.stream().sorted().collect(Collectors.toList());
            this.latencyAvgMicros = sorted.stream().mapToLong(Long::longValue).sum() / sorted.size() / 1000;
            this.latencyP50Micros = sorted.get(Math.min((int) (sorted.size() * 0.50), sorted.size() - 1)) / 1000;
            this.latencyP99Micros = sorted.get(Math.min((int) (sorted.size() * 0.99), sorted.size() - 1)) / 1000;
            this.latencyP999Micros = sorted.get(Math.min((int) (sorted.size() * 0.999), sorted.size() - 1)) / 1000;
        }
    }

    public void print() {
        if (sent == 0) {
            System.out.println(String.format("%-20s |  FAILED - Could not send messages", name));
            return;
        }

        System.out.println(String.format("%-20s | %,12.2f/s | %,12d μs | %,9d μs | %,9d μs | %,9d μs",
                name, throughput, latencyAvgMicros, latencyP50Micros, latencyP99Micros, latencyP999Micros));
    }

    // Getters
    public String getName() { return name; }
    public int getSent() { return sent; }
    public int getFailed() { return failed; }
    public double getDurationSec() { return durationSec; }
    public double getThroughput() { return throughput; }
    public long getLatencyAvgMicros() { return latencyAvgMicros; }
    public long getLatencyP50Micros() { return latencyP50Micros; }
    public long getLatencyP99Micros() { return latencyP99Micros; }
    public long getLatencyP999Micros() { return latencyP999Micros; }
}