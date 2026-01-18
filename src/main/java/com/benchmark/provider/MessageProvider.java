package com.benchmark.provider;


import com.benchmark.model.BenchmarkResult;

public interface MessageProvider {
    String getProviderName();
    BenchmarkResult runBenchmark(int messageCount) throws InterruptedException;
    String generatePayload(int seq);
}