package app;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Properties;

public class App {
    public static String greet(String name) {
        Objects.requireNonNull(name, "Имя не должно быть null");
        return "Привет, " + name + "!";
    }

    public static void main(String[] args) throws IOException {
        Properties properties = new Properties();
        try (InputStream stream = App.class.getResourceAsStream("/app.properties")) {
            if (stream == null) {
                throw new IOException("Ресурс app.properties не найден");
            }
            properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
        System.out.println(greet(properties.getProperty("student.name")));
    }
}
