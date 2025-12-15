package com.vibe.rrc;

import com.vibe.rrc.RepoCheck;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ExistenceCheck implements RepoCheck {

    private final List<String> requiredFiles;

    // Refactored Constructor: Accepts the list of files from outside (Dependency Injection)
    public ExistenceCheck(List<String> requiredFiles) {
        this.requiredFiles = requiredFiles;
    }

    @Override
    public String getName() {
        return "Critical File Existence Check";
    }

    @Override
    public CheckResult execute(Path repoPath) {
        List<String> missingFiles = new ArrayList<>();

        for (String fileName : requiredFiles) {
            if (!Files.exists(repoPath.resolve(fileName))) {
                missingFiles.add(fileName);
            }
        }

        if (missingFiles.isEmpty()) {
            return new CheckResult(true, "All required files are present.");
        } else {
            return new CheckResult(false, "Missing files: " + String.join(", ", missingFiles));
        }
    }
}