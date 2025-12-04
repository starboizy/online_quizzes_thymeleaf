package dev.YB.online_quizzes.helpers;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class FileHelperImpls implements FileHelper {
    @Override
    public String uploadFile(String folder, String fileName, byte[] fileContent) {
        try {
            var folderPath = Paths.get(folder);

            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }
            String newName = UUID.randomUUID() + "_" + fileName;
            var path = Paths.get(folder, newName);
            Files.write(path, fileContent);
            return newName;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }
}
