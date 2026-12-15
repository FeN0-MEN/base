# mini-aqa

Выполняйте команды из каталога `mini-aqa`. Для Maven и запуска приложения нужен JDK 21 или новее.
Если в PowerShell по умолчанию выбран JDK 17, для текущего сеанса можно указать установленный JDK 22 командой `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-22'` и добавить его в начало пути командой `$env:Path = "$env:JAVA_HOME\bin;$env:Path"`.

| Действие | Команда |
| --- | --- |
| Собрать JAR | `mvn package` |
| Запустить три теста | `mvn test` |
| Запустить приложение после сборки | `java -cp target/mini-aqa-1.0.jar app.App` |

Чтобы изменить приветствие, замените `ВашеИмя` в `src/main/resources/app.properties` и заново соберите JAR.

Если вместо кириллицы PowerShell выводит вопросительные знаки, выполните `[Console]::OutputEncoding = [System.Text.Encoding]::UTF8` и запустите приложение командой `java "-Dstdout.encoding=UTF-8" -cp target/mini-aqa-1.0.jar app.App`.
