package load_tests;

import models.LocationRequest;
import models.LocationResponse;
import services.ReverseGeocodeService;
import services.impl.ExpensiveReverseGeocodeServiceImpl;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class ExpensiveReverseGeocodeLoadTest {
    static void main(String[] args) throws Exception {

        // initialize service once — same as production
        ReverseGeocodeService service = new ExpensiveReverseGeocodeServiceImpl();

        // test coordinates
        List<double[]> testCases = List.of(
                new double[]{12.9716, 77.5946},  // Bangalore
                new double[]{28.6139, 77.2090},  // Delhi
                new double[]{19.0760, 72.8777},  // Mumbai
                new double[]{13.0827, 80.2707},  // Chennai
                new double[]{22.5726, 88.3639}   // Kolkata
        );

        int totalRequests = 10_000;  // total number of requests to send
        int threadCount   = 50;      // number of concurrent threads

        AtomicLong totalLatency;
        AtomicInteger successCount;
        AtomicInteger failCount;
        AtomicLong maxLatency;
        AtomicLong minLatency;
        long testStart;
        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {

            // thread-safe counters
            totalLatency = new AtomicLong(0);
            successCount = new AtomicInteger(0);
            failCount = new AtomicInteger(0);
            maxLatency = new AtomicLong(0);
            minLatency = new AtomicLong(Long.MAX_VALUE);

            testStart = System.currentTimeMillis();

            // submit all requests
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < totalRequests; i++) {
                double[] tc = testCases.get(i % testCases.size());
                futures.add(executor.submit(() -> {
                    try {
                        LocationRequest req = new LocationRequest(tc[1], tc[0]);

                        long start = System.nanoTime();
                        LocationResponse res = service.reverseGeocodeIndia(req);
                        long latency = (System.nanoTime() - start) / 1_000_000; // ms

                        totalLatency.addAndGet(latency);
                        maxLatency.updateAndGet(max -> Math.max(max, latency));
                        minLatency.updateAndGet(min -> Math.min(min, latency));

                        if (res != null) successCount.incrementAndGet();
                        else failCount.incrementAndGet();

                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("Request failed: " + e.getMessage());
                    }
                }));
            }

            // wait for all requests to finish
            for (Future<?> f : futures) f.get();
            executor.shutdown();
        }

        long testDuration = System.currentTimeMillis() - testStart;

        // print results
        System.out.println("\n=== Load Test Results ===");
        System.out.println("Total requests  : " + totalRequests);
        System.out.println("Threads         : " + threadCount);
        System.out.println("Total duration  : " + testDuration + "ms");
        System.out.println("Throughput      : " + (totalRequests * 1000L / testDuration) + " req/sec");
        System.out.println("Avg latency     : " + (totalLatency.get() / totalRequests) + "ms");
        System.out.println("Min latency     : " + minLatency.get() + "ms");
        System.out.println("Max latency     : " + maxLatency.get() + "ms");
        System.out.println("Success         : " + successCount.get());
        System.out.println("Failed          : " + failCount.get());
    }
}