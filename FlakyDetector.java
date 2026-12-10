import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FlakyDetector {
    // Формат записи: имя|статус|длительность. Длительность здесь не используется.
    public static Set<String> failed(List<String> run) {
        return namesWithStatus(run, "FAILED");
    }

    public static Set<String> passed(List<String> run) {
        return namesWithStatus(run, "PASSED");
    }

    private static Set<String> namesWithStatus(List<String> run, String status) {
        Set<String> names = new LinkedHashSet<>();
        for (String line : run) {
            String[] fields = line.split("\\|", -1);
            if (fields[1].strip().equals(status)) {
                names.add(fields[0].strip());
            }
        }
        return names;
    }

    public static List<String> flaky(List<String> run1, List<String> run2) {
        Set<String> candidates = failed(run1);
        candidates.retainAll(passed(run2));
        return new ArrayList<>(candidates);
    }

    public static Map<String, Long> statusSummary(List<String> run) {
        Map<String, Long> summary = new LinkedHashMap<>();
        for (String line : run) {
            String status = line.split("\\|", -1)[1].strip();
            summary.merge(status, 1L, Long::sum);
        }
        return summary;
    }

    public static void main(String[] args) {
        List<String> run1 = List.of(
                "LoginTest|PASSED|100",
                "CreateTaskTest|FAILED|200",
                "LogoutTest|PASSED|80",
                "CommentTest|FAILED|150"
        );
        List<String> run2 = List.of(
                "LoginTest|PASSED|90",
                "CreateTaskTest|PASSED|180",
                "LogoutTest|PASSED|75",
                "CommentTest|FAILED|140"
        );

        System.out.println("Flaky-кандидаты: " + flaky(run1, run2));
        System.out.println("Прогон 2, сводка: " + statusSummary(run2));
    }
}
