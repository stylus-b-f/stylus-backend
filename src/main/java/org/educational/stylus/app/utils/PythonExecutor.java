package org.educational.stylus.app.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;

@Component
public class PythonExecutor {

    private static final String OCR_SCRIPT_PATH =
            System.getenv("OCR_SCRIPT_PATH") != null
                    ? System.getenv("OCR_SCRIPT_PATH")
                    : "src/main/java/org/educational/stylus/app/scripts/ocr_parser_combined.py";


    public Map<String, Object> runOcrScript(List<String> filePaths) throws Exception {
        List<String> command = new ArrayList<>();

        // Поддержка Windows/Linux — используем python, не python3
        command.add("python");
        command.add(OCR_SCRIPT_PATH);
        command.addAll(filePaths);

        // Создаём процесс с UTF-8 окружением
        ProcessBuilder pb = new ProcessBuilder(command);
        Map<String, String> env = pb.environment();
        env.put("PYTHONIOENCODING", "utf-8");
        pb.redirectErrorStream(false);

        System.out.println("[PYTHON EXECUTOR] ▶ Запуск Python: " + String.join(" ", command));

        Process process = pb.start();

        // Читаем STDOUT в UTF-8
        StringBuilder stdout = new StringBuilder();
        try (BufferedReader stdoutReader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = stdoutReader.readLine()) != null) {
                System.out.println("[PYTHON STDOUT] " + line);
                stdout.append(line);
            }
        }

        // Читаем STDERR в UTF-8
        StringBuilder stderr = new StringBuilder();
        try (BufferedReader stderrReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = stderrReader.readLine()) != null) {
                System.err.println("[PYTHON STDERR] " + line);
                stderr.append(line).append("\n");
            }
        }

        int exitCode = process.waitFor();
        System.out.println("[PYTHON EXECUTOR] ▶ Процесс завершён с кодом: " + exitCode);

        if (exitCode != 0) {
            System.err.println("[PYTHON ERROR] Script exited with code " + exitCode);
            System.err.println("[PYTHON STDERR FULL] " + stderr);
            throw new RuntimeException("Ошибка при обработке документа: Python script exited with code " + exitCode);
        }

        // Проверка, что Python действительно что-то вернул
        if (stdout.isEmpty()) {
            System.err.println("[PYTHON WARNING] Скрипт не вернул stdout!");
            throw new RuntimeException("Python script returned empty output.");
        }

        // Парсим JSON из stdout
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(stdout.toString(), new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            System.err.println("[PYTHON PARSE ERROR] Невозможно разобрать JSON из вывода:");
            System.err.println(stdout);
            throw e;
        }
    }

    public String runFullOcrProcess(List<String> filePaths) throws Exception {
        Map<String, Object> result = runOcrScript(filePaths);
        if (result.containsKey("formatted_text")) {
            return result.get("formatted_text").toString();
        }
        return "";
    }
}