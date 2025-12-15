package com.vibe.rrc.checks;

import com.vibe.rrc.RepoCheck;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ExistenceCheck implements RepoCheck {

    private final List<String> requiredFiles;

    public ExistenceCheck() {
        this.requiredFiles = List.of(
            "README.md", 
            "LICENSE", 
            "build.gradle", 
            "CONTRIBUTING.md", 
            "AUTHORS", 
            "CHANGELOG"
        );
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