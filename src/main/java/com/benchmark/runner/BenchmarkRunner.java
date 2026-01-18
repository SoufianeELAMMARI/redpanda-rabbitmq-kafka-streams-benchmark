package com.benchmark.runner;


import com.benchmark.service.BenchmarkService;
import com.benchmark.model.BenchmarkResult;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BenchmarkRunner implements CommandLineRunner {

    private final BenchmarkService benchmarkService;

    public BenchmarkRunner(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @Override
    public void run(String... args) throws Exception {
        benchmarkService.printBanner();

        List<BenchmarkResult> results = benchmarkService.executeAllBenchmarks();

        benchmarkService.printFinalComparison(results);

        System.exit(0);
    }
}