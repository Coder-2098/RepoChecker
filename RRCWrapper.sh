#!/bin/bash

# RRC - Repo Readiness Checker Wrapper
# This script compiles the Java tool (if needed) and runs it against the target directory.

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
NC='\033[0m' # No Color

TARGET_DIR="${1:-.}" # Default to current directory if no arg provided

echo "🚀 Starting Repo Readiness Checker..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo -e "${RED}Error: Java is not installed.${NC}"
    exit 1
fi

# Build the project (Simplification: In prod, we would download a pre-built JAR)
# checking if target jar exists, if not build it
JAR_PATH="./target/repo-readiness-checker-1.0-SNAPSHOT.jar"

if [ ! -f "$JAR_PATH" ]; then
    echo "📦 Building RRC tool..."
    mvn clean package -q -DskipTests
    if [ $? -ne 0 ]; then
         echo -e "${RED}Build failed! Do you have Maven installed?${NC}"
         exit 1
    fi
fi

# Run the JAR
java -jar "$JAR_PATH" "$TARGET_DIR"
EXIT_CODE=$?

# Pass the Java exit code to the shell
exit $EXIT_CODE