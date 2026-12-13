import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// RUNTIME позволяет читать аннотацию через reflection.
// При CLASS она останется в .class, но будет недоступна reflection;
// при SOURCE компилятор вообще не сохранит её в .class.
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TestId {
    String value();
    int order();
}
