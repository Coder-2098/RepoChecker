#!/bin/bash

# RRC Test Harness
# This script sets up test scenarios (Good Repo vs Bad Repo) to verify the RRC tool.

GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "🧪 Starting RRC Test Harness..."

# 1. Setup a "Bad" Repository (Missing files, short README)
echo "---------------------------------------------------"
echo "Scenario 1: The 'Bad' Repo (Should FAIL)"
echo "---------------------------------------------------"
mkdir -p test_bad_repo
touch test_bad_repo/README.md # Empty file (fails size check)
# No LICENSE, No build.gradle

echo "Running RRC against 'test_bad_repo'..."
./RRCWrapper.sh ./test_bad_repo

if [ $? -eq 1 ]; then
    echo -e "${GREEN}✅ Test Passed: Tool correctly identified the bad repo.${NC}"
else
    echo -e "${RED}❌ Test Failed: Tool should have failed but didn't.${NC}"
fi

# 2. Setup a "Good" Repository (All files present and correct)
echo "---------------------------------------------------"
echo "Scenario 2: The 'Good' Repo (Should PASS)"
echo "---------------------------------------------------"
mkdir -p test_good_repo

# Create README > 100 bytes
for i in {1..20}; do echo "This is a line of text to make the file longer than 100 bytes." >> test_good_repo/README.md; done

# Create LICENSE with Apache-2.0
echo "Licensed under the Apache-2.0 License." > test_good_repo/LICENSE

# Create other required files
touch test_good_repo/build.gradle
touch test_good_repo/CONTRIBUTING.md
touch test_good_repo/AUTHORS
touch test_good_repo/CHANGELOG

# Create a clean config file (No secrets)
echo "db.host=localhost" > test_good_repo/db_details.properties

echo "Running RRC against 'test_good_repo'..."
./RRCWrapper.sh ./test_good_repo

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Test Passed: Tool correctly approved the good repo.${NC}"
else
    echo -e "${RED}❌ Test Failed: Tool rejected a valid repo.${NC}"
fi

# 3. Setup a "Secret Violation" Repository
echo "---------------------------------------------------"
echo "Scenario 3: The 'Leaky' Repo (Secrets Check)"
echo "---------------------------------------------------"
mkdir -p test_leaky_repo
cp -r test_good_repo/* test_leaky_repo/
echo "api_key=12345-SECRET" > test_leaky_repo/db_details.properties

echo "Running RRC against 'test_leaky_repo'..."
./RRCWrapper.sh ./test_leaky_repo

if [ $? -eq 1 ]; then
    echo -e "${GREEN}✅ Test Passed: Tool caught the exposed secret.${NC}"
else
    echo -e "${RED}❌ Test Failed: Tool missed the secret.${NC}"
fi


echo "---------------------------------------------------"
echo "Scenario 4: The 'ACTUAL' repo (Should PASS)"
echo "---------------------------------------------------"
echo "Running RRC against 'actual_repo'..."
./RRCWrapper.sh .

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Test Passed: Tool correctly approved the good repo.${NC}"
else
    echo -e "${RED}❌ Test Failed: Tool rejected a valid repo.${NC}"
fi

echo "---------------------------------------------------"
echo "🧹 Cleanup..."
rm -rf test_bad_repo test_good_repo test_leaky_repo
echo "Done."