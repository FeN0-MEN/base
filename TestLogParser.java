import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Java автоматически генерирует equals() и hashCode() для record на основе всех его компонентов

public class TestLogParser {
    public record ParseResult(List<TestResult> results, List<String> errors) {
        public ParseResult {
            results = List.copyOf(results);
            errors = List.copyOf(errors);
        }
    }

    private record TestKey(String name) { }

    public static ParseResult parse(List<String> lines) {
        Map<TestKey, TestResult> latest = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            try {
                TestResult result = parseLine(line);
                TestKey key = new TestKey(result.name());
                // Перемещаем повтор в конец: порядок соответствует последним попыткам.
                latest.remove(key);
                latest.put(key, result);
            } catch (IllegalArgumentException e) {
                errors.add("Строка " + (i + 1) + ": " + line + " — " + e.getMessage());
            }
        }

        return new ParseResult(new ArrayList<>(latest.values()), errors);
    }

    private static TestResult parseLine(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("пустая строка");
        }

        String[] fields = line.split("\\|", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("ожидалось 3 поля, разделённых символом |, получено: "
                    + fields.length);
        }

        String name = fields[0].strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("пустое имя теста");
        }

        Status status;
        String statusText = fields[1].strip();
        try {
            status = Status.valueOf(statusText);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("неизвестный статус: " + statusText);
        }

        long durationMs;
        try {
            durationMs = Long.parseLong(fields[2].strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("не число в длительности или выход за диапазон long: "
                    + fields[2]);
        }
        if (durationMs < 0) {
            throw new IllegalArgumentException("отрицательная длительность: " + durationMs);
        }

        return new TestResult(name, status, durationMs);
    }

    public static Optional<TestResult> firstFailed(List<TestResult> results) {
        return results.stream().filter(result -> result.status() == Status.FAILED).findFirst();
    }

    public static void main(String[] args) {
        Path path = Path.of(args.length == 0 ? "run.log" : args[0]);
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Не удалось прочитать " + path + ": " + e.getMessage());
            return;
        }

        ParseResult parsed = parse(lines);
        System.out.println("Результаты:");
        for (TestResult result : parsed.results()) {
            System.out.printf("  %s — %s (%d ms)%n", result.name(), result.status(), result.durationMs());
        }
        System.out.println("Битые строки: " + (parsed.errors().isEmpty()
                ? "нет" : String.join("; ", parsed.errors())));
        System.out.println("Первый упавший: " + firstFailed(parsed.results())
                .map(TestResult::name).orElse("Упадений нет"));
    }
}

enum Status { PASSED, FAILED, SKIPPED }

record TestResult(String name, Status status, long durationMs) { }
