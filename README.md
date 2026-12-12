# Лабораторная работа 12
# Консольный чат: сокеты, SLF4J и Logback

### Выполнил: Юркин Дмитрий Алексеевич
### Группа: ФИТ-251

# Сборка и запуск

Все команды — из корня проекта (где лежит pom.xml).

Сборка:
```bash
./mvnw clean package        (Linux/macOS)
./mvnw.cmd clean package      (Windows)
```

Запуск сервера (сначала):
```bash
./mvnw clean compile exec:java -Dexec.mainClass=server.Server
./mvnw.cmd clean compile exec:java "-Dexec.mainClass=server.Server"
```

Запуск клиента (в отдельном терминале, можно несколько штук):
```bash
./mvnw clean compile exec:java -Dexec.mainClass=client.Client
./mvnw.cmd clean compile exec:java "-Dexec.mainClass=client.Client"
```

Требования: JDK 25 TLS. Зависимости SLF4J и Logback
скачиваются Maven автоматически. Файл errors.log создаётся рядом с проектом.

Порядок работы: запустить сервер → запустить один или несколько клиентов →
ввести никнейм → выбрать «1» для личного сообщения (клиент покажет список
пользователей и спросит адресата) или «2» для рассылки всем.