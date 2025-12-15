package com.vibe.rrc.checks;

import com.vibe.rrc.RepoCheck;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SecretCheck implements RepoCheck {

    // Simple regex for demonstration. In production, use entropy checks.
    private static final Pattern SECRET_PATTERN = Pattern.compile("(?i)(password|secret|api_key|access_key)\\s*[:=]\\s*['\"]?\\w+['\"]?");

    @Override
    public String getName() {
        return "Secret Safety Check";
    }

    @Override
    public CheckResult execute(Path repoPath) {
        // We only scan specific config files for MVP to avoid scanning the whole git history
        Path dbDetails = repoPath.resolve("db_details.properties"); // Example config file
        
        if (!Files.exists(dbDetails)) {
             // If file doesn't exist, technically it's safe from having secrets, 
             // but strictly we might want to warn if it SHOULD exist. 
             // For MVP, we pass.
             return new CheckResult(true, "No sensitive config files found to scan.");
        }

        try (Stream<String> lines = Files.lines(dbDetails)) {
            long violations = lines.filter(line -> SECRET_PATTERN.matcher(line).find()).count();
            
            if (violations > 0) {
                return new CheckResult(false, "Found potential secrets (password/api_key) in " + dbDetails.getFileName());
            }
        } catch (IOException e) {
            return new CheckResult(false, "Failed to scan for secrets: " + e.getMessage());
        }

        return new CheckResult(true, "No hardcoded secrets detected in configuration.");
    }
}