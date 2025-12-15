package com.vibe.rrc;

import com.vibe.rrc.checks.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: rrc <path-to-repo>");
            System.exit(1);
        }

        Path repoPath = Paths.get(args[0]);
        System.out.println("🔍 Running Repo Readiness Checks on: " + repoPath.toAbsolutePath());
        System.out.println("-----------------------------------------------------");

        // 1. Load Configuration (with Fallback)
        List<String> requiredFiles = loadRequiredFiles(repoPath);

        // 2. Register Strategies
        List<RepoCheck> checks = new ArrayList<>();
        // Pass the loaded configuration to the check
        checks.add(new ExistenceCheck(requiredFiles));
        checks.add(new ContentComplianceCheck());
        checks.add(new SecretCheck());

        // 3. Execute Strategies
        boolean allPassed = true;
        
        for (RepoCheck check : checks) {
            RepoCheck.CheckResult result = check.execute(repoPath);
            
            if (result.passed()) {
                System.out.println("✅ [PASS] " + check.getName() + ": " + result.message());
            } else {
                System.out.println("❌ [FAIL] " + check.getName() + ": " + result.message());
                allPassed = false;
            }
        }

        System.out.println("-----------------------------------------------------");
        
        // 4. Exit with Status Code
        if (allPassed) {
            System.out.println("🎉 Repo is Ready!");
            System.exit(0);
        } else {
            System.out.println("⚠️ Repo needs work.");
            System.exit(1);
        }
    }

    /**
     * Helper method to load required files from rrc_config.txt.
     * Returns a default list if the config file is missing or empty.
     */
    private static List<String> loadRequiredFiles(Path repoPath) {
        Path configPath = repoPath.resolve("rrc_config.txt");
        List<String> defaultList = List.of(
            "README.md", 
            "LICENSE", 
            "build.gradle", 
            "CONTRIBUTING.md", 
            "AUTHORS", 
            "CHANGELOG"
        );

        if (Files.exists(configPath)) {
            try (Stream<String> lines = Files.lines(configPath)) {
                List<String> configList = lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#")) // Ignore empty lines and comments
                    .collect(Collectors.toList());
                
                if (!configList.isEmpty()) {
                    System.out.println("📄 Loaded custom file requirements from rrc_config.txt");
                    return configList;
                }
            } catch (IOException e) {
                System.err.println("⚠️ Error reading rrc_config.txt, using defaults: " + e.getMessage());
            }
        }
        
        System.out.println("ℹ️ Using default file requirements.");
        return defaultList;
    }
}