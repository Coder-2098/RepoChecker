package com.vibe.rrc;

import java.nio.file.Path;

/**
 * Strategy Interface for Repo Readiness Checks.
 * Any new check (License, Readme, Secrets) must implement this.
 */
public interface RepoCheck {
    
    /**
     * Executes the check logic.
     * @param repoPath The root path of the repository to check.
     * @return CheckResult containing status and message.
     */
    CheckResult execute(Path repoPath);

    /**
     * Name of the check for reporting.
     */
    String getName();

    // Helper class for result
    record CheckResult(boolean passed, String message) {}
}