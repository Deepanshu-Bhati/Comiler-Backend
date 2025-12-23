package backend.example.backend.Services;

import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import backend.example.backend.Entity.CodeRequest;
import backend.example.backend.Entity.ProcessStore;

@Service
public class CompileCode {

    @Autowired
    private FileService fileService;

    @Autowired
    private ProcessStore processStore;

    public ResponseEntity<String> execute_Code(CodeRequest code) {
        try {
            Path file = fileService.createFile(code);
            Path dir = file.getParent();
            String language = code.getLanguage().toLowerCase();

            ProcessBuilder pb;

            switch (language) {

                case "java":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "eclipse-temurin:17",
                        "bash", "-c",
                        "javac Main.java && java Main"
                    );
                    break;

                case "cpp":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "gcc:latest",
                        "bash", "-c",
                        "g++ Main.cpp -o Main && ./Main"
                    );
                    break;

                case "python":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "python:3.12",
                        "python", "Main.py"
                    );
                    break;

                case "csharp":
                case "c#":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "mcr.microsoft.com/dotnet/sdk:8.0",
                        "bash", "-c",
                        "dotnet new console -n App -o . --force && dotnet run"
                    );
                    break;

                case "rust":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "rust:latest",
                        "bash", "-c",
                        "rustc Main.rs && ./Main"
                    );
                    break;

                case "javascript":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "node:20",
                        "node", "Main.js"
                    );
                    break;

                case "typescript":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "node:20",
                        "bash", "-c",
                        "npm install -g ts-node typescript && ts-node Main.ts"
                    );
                    break;

                case "go":
                    pb = new ProcessBuilder(
                        "docker", "run", "--rm", "-i",
                        "-v", dir.toAbsolutePath() + ":/app",
                        "-w", "/app",
                        "golang:1.22",
                        "go", "run", "Main.go"
                    );
                    break;

                default:
                    return ResponseEntity
                        .badRequest()
                        .body("Language not supported");
            }

            pb.redirectErrorStream(true);
            Process process = pb.start();

            String id = UUID.randomUUID().toString();
            processStore.put(id, process);

            return ResponseEntity.ok(id);

        } catch (Exception e) {
            return ResponseEntity
                .badRequest()
                .body("Technical issue: " + e.getMessage());
        }
    }
}
