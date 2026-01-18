package com.benchmark.provider.impl;


import com.benchmark.provider.MessageProvider;
import com.benchmark.model.BenchmarkResult;
import com.rabbitmq.stream.Producer;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RabbitMQMessageProvider implements MessageProvider {

    private final Producer rabbitProducer;

    public RabbitMQMessageProvider(Producer rabbitProducer) {
        this.rabbitProducer = rabbitProducer;
    }

    @Override
    public String getProviderName() {
        return "RabbitMQ Streams";
    }

    @Override
    public BenchmarkResult runBenchmark(int messageCount) throws InterruptedException {
        System.out.println("\n🐰 RABBITMQ STREAMS BENCHMARK");
        System.out.println("─".repeat(100));

        AtomicInteger sent = new AtomicInteger(0);
        AtomicInteger failed = new AtomicInteger(0);
        List<Long> latencies = Collections.synchronizedList(new ArrayList<>());
        long startTime = System.nanoTime();
        CountDownLatch latch = new CountDownLatch(messageCount);

        for (int i = 0; i < messageCount; i++) {
            final long msgStart = System.nanoTime();
            String payload = generatePayload(i);

            rabbitProducer.send(
                    rabbitProducer.messageBuilder()
                            .addData(payload.getBytes(StandardCharsets.UTF_8))
                            .build(),
                    confirmationStatus -> {
                        if (confirmationStatus.isConfirmed()) {
                            sent.incrementAndGet();
                            latencies.add(System.nanoTime() - msgStart);
                        } else {
                            failed.incrementAndGet();
                        }
                        latch.countDown();
                    }
            );
        }

        latch.await();
        long duration = System.nanoTime() - startTime;

        return new BenchmarkResult(getProviderName(), sent.get(), failed.get(), duration, latencies);
    }

    @Override
    public String generatePayload(int seq) {
        return String.format("{\"seq\":%d,\"timestamp\":%d,\"data\":\"%s\"}",
                seq, System.nanoTime(), "X".repeat(512));
    }
}