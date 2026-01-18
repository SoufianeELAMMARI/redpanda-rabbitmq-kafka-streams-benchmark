package com.benchmark.service;

import com.benchmark.provider.MessageProvider;
import com.benchmark.model.BenchmarkResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BenchmarkService {

    @Value("${benchmark.message-count:100000}")
    private int messageCount;

    private final MessageProvider rabbitMQMessageProvider;
    private final MessageProvider kafkaMessageProvider;
    private final MessageProvider redpandaMessageProvider;

    public BenchmarkService(
            MessageProvider rabbitMQMessageProvider,
            MessageProvider kafkaMessageProvider,
            MessageProvider redpandaMessageProvider) {
        this.rabbitMQMessageProvider = rabbitMQMessageProvider;
        this.kafkaMessageProvider = kafkaMessageProvider;
        this.redpandaMessageProvider = redpandaMessageProvider;
    }

    public void printBanner() {
        System.out.println("\n" + "═".repeat(100));
        System.out.println("      M E S S A G I N G   S Y S T E M S   B E N C H M A R K");
        System.out.println("═".repeat(100));
        System.out.println(String.format("    Testing with %,d messages per system", messageCount));
        System.out.println("═".repeat(100) + "\n");
    }

    public List<BenchmarkResult> executeAllBenchmarks() throws InterruptedException {
        List<BenchmarkResult> results = new ArrayList<>();

        // Run RabbitMQ
        try {
            results.add(rabbitMQMessageProvider.runBenchmark(messageCount));
        } catch (Exception e) {
            System.err.println(" RabbitMQ benchmark failed: " + e.getMessage());
            results.add(new BenchmarkResult("RabbitMQ Streams", 0, messageCount, 0, new ArrayList<>()));
        }
        Thread.sleep(2000);

        // Run Kafka
        results.add(kafkaMessageProvider.runBenchmark(messageCount));
        Thread.sleep(2000);

        // Run Redpanda
        results.add(redpandaMessageProvider.runBenchmark(messageCount));

        return results;
    }

    public void printFinalComparison(List<BenchmarkResult> results) {
        System.out.println("\n\n" + "═".repeat(100));
        System.out.println("      F I N A L   R E S U L T S   &   C O M P A R I S O N");
        System.out.println("═".repeat(100) + "\n");

        // Print table header
        System.out.println(String.format("%-20s | %15s | %15s | %12s | %12s | %12s",
                "System", "Throughput", "Avg Latency", "P50", "P99", "P99.9"));
        System.out.println("─".repeat(100));

        // Print each result
        for (BenchmarkResult result : results) {
            result.print();
        }

        System.out.println("═".repeat(100));

        // Find winner
        BenchmarkResult winner = results.stream()
                .filter(r -> r.getSent() > 0)
                .max((r1, r2) -> Double.compare(r1.getThroughput(), r2.getThroughput()))
                .orElse(null);

        if (winner != null) {
            System.out.println(String.format("\n🏆 WINNER: %s with %,.2f msg/sec",
                    winner.getName(), winner.getThroughput()));

            // Show comparison percentages
            System.out.println("\n Performance vs Winner:");
            for (BenchmarkResult result : results) {
                if (result != winner && result.getSent() > 0) {
                    double percentage = (result.getThroughput() / winner.getThroughput()) * 100;
                    System.out.println(String.format("   %s: %.1f%% of winner's throughput (%.1f%% %s)",
                            result.getName(), percentage,
                            Math.abs(100 - percentage),
                            percentage < 100 ? "slower" : "faster"));
                }
            }
        }

        System.out.println("\n" + "═".repeat(100) + "\n");
    }
}