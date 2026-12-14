import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ParallelRunner {
    enum Status { PASSED, FAILED }

    record TestResult(String name, Status status, long durationMs) { }

    static Callable<TestResult> fakeTest(String name, long durationMs, Status status) {
        return () -> {
            Thread.sleep(durationMs);
            return new TestResult(name, status, durationMs);
        };
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        List<Callable<TestResult>> tests = List.of(
                fakeTest("Login", 300, Status.PASSED),
                fakeTest("Search", 350, Status.PASSED),
                fakeTest("Profile", 450, Status.FAILED),
                fakeTest("Checkout", 500, Status.PASSED),
                fakeTest("Payment", 500, Status.FAILED),
                fakeTest("Orders", 450, Status.PASSED),
                fakeTest("Cart", 350, Status.PASSED),
                fakeTest("Logout", 300, Status.PASSED)
        );

        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<TestResult>> futures;
        long elapsedMs;
        try {
            long start = System.nanoTime();
            futures = pool.invokeAll(tests);
            elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        } finally {
            pool.shutdown();
        }

        List<TestResult> results = new ArrayList<>();
        for (Future<TestResult> future : futures) {
            results.add(future.get());
        }

        long passed = results.stream().filter(result -> result.status() == Status.PASSED).count();
        long failed = results.size() - passed;
        long totalMs = results.stream().mapToLong(TestResult::durationMs).sum();

        System.out.printf("Прошло: %d, упало: %d%n", passed, failed);
        System.out.printf("Суммарное время тестов: %d ms%n", totalMs);
        System.out.printf("Реальное время прогона: %d ms%n", elapsedMs);
        System.out.printf("Параллельность сэкономила: %d ms%n", totalMs - elapsedMs);
    }
}
