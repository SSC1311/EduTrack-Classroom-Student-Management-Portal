# EduTrack Java Client

A menu-driven Java 17 or later client for the EduTrack Spring Boot REST API. It uses only JDK classes (`java.net.http.HttpClient`) and has no third-party dependencies.

Compile from this folder:

```bash
javac -d out src/main/java/com/marvellous/edutrack/client/Main.java
```

Run after starting the backend:

```bash
java -cp out com.marvellous.edutrack.client.Main
```

Optional API base URL:

```bash
java -cp out com.marvellous.edutrack.client.Main http://localhost:8080/api
```
