package com.vibe.rrc.checks;

import com.vibe.rrc.RepoCheck;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ContentComplianceCheck implements RepoCheck {

    @Override
    public String getName() {
        return "Content Compliance Check";
    }

    @Override
    public CheckResult execute(Path repoPath) {
        try {
            // 1. Check README Size
            Path readme = repoPath.resolve("README.md");
            if (Files.exists(readme)) {
                if (Files.size(readme) < 100) {
                    return new CheckResult(false, "README.md is too short (< 100 bytes). Please document your project.");
                }
            }

            // 2. Check LICENSE content
            Path license = repoPath.resolve("LICENSE");
            if (Files.exists(license)) {
                String content = Files.readString(license);
                if (!content.contains("Apache-2.0")) {
                    return new CheckResult(false, "LICENSE does not contain 'Apache-2.0'. Please update licensing.");
                }
            }

            return new CheckResult(true, "README size and LICENSE content verified.");

        } catch (IOException e) {
            return new CheckResult(false, "IO Error reading files: " + e.getMessage());
        }
    }
}