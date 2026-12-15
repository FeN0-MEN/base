import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TestRunSummary {
    public static void printSummary(List<TestResult> run) {
        Map<Status, List<String>> namesByStatus = run.stream()
                .collect(Collectors.groupingBy(
                        TestResult::status,
                        () -> new EnumMap<>(Status.class),
                        Collectors.mapping(TestResult::name, Collectors.toList())));

        List<String> slowestTests = run.stream()
                .sorted(Comparator.comparingLong(TestResult::durationMs).reversed())
                .limit(3)
                .map(TestResult::name)
                .toList();

        double averagePassedMs = run.stream()
                .filter(result -> result.status() == Status.PASSED)
                .collect(Collectors.averagingLong(TestResult::durationMs));

        System.out.println("=== Сводка прогона ===");
        EnumSet.allOf(Status.class).forEach(status -> {
            List<String> names = namesByStatus.getOrDefault(status, List.of());
            System.out.printf("%s (%d): %s%n", status, names.size(), String.join(", ", names));
        });
        System.out.println("Топ-3 долгих: " + String.join(", ", slowestTests));
        System.out.println("Среднее время прошедших: " + averagePassedMs + " ms");
    }

    public static void main(String[] args) {
        List<TestResult> run = List.of(
                new TestResult("LoginTest", Status.PASSED, 120),
                new TestResult("CreateTaskTest", Status.PASSED, 940),
                new TestResult("UpdateStatusTest", Status.FAILED, 2100),
                new TestResult("CommentTest", Status.PASSED, 380),
                new TestResult("DeleteTaskTest", Status.FAILED, 760),
                new TestResult("StatsTest", Status.SKIPPED, 0),
                new TestResult("LogoutTest", Status.PASSED, 90)
        );

        printSummary(run);
    }
}

enum Status { PASSED, FAILED, SKIPPED }

record TestResult(String name, Status status, long durationMs) { }
