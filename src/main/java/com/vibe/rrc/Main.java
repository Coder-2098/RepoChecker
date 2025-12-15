package com.vibe.rrc;

import com.vibe.rrc.checks.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: rrc <path-to-repo>");
            System.exit(1);
        }

        Path repoPath = Paths.get(args[0]);
        System.out.println("🔍 Running Repo Readiness Checks on: " + repoPath.toAbsolutePath());
        System.out.println("-----------------------------------------------------");

        // 1. Register Strategies
        List<RepoCheck> checks = new ArrayList<>();
        checks.add(new ExistenceCheck());
        checks.add(new ContentComplianceCheck());
        checks.add(new SecretCheck());
        // checks.add(new AuthorCheck()); // Placeholder for future expansion

        // 2. Execute Strategies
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
        
        // 3. Exit with Status Code
        if (allPassed) {
            System.out.println("🎉 Repo is Ready!");
            System.exit(0);
        } else {
            System.out.println("⚠️ Repo needs work.");
            System.exit(1);
        }
    }
}