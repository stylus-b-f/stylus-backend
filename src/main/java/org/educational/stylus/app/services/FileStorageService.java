package org.educational.stylus.app.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    private static final String BASE_PATH = "storage/documents";

    public String createDocumentFolder(UUID documentId) throws Exception {
        String folderPath = BASE_PATH + "/" + documentId;
        Path path = Path.of(folderPath);

        Files.createDirectories(path);
        log.info("Created folder: {}", folderPath);

        return folderPath;
    }

    public String saveFile(String folderPath, String filename, byte[] bytes) throws Exception {
        String filePath = folderPath + "/" + filename;

        try (FileOutputStream fos = new FileOutputStream(new File(filePath))) {
            fos.write(bytes);
        }

        return filePath;
    }
}