#!/bin/bash

# Navigate to backend directory and run tests
cd "$(dirname "$0")" || exit 1

./gradlew test
BACKEND_EXIT=$?

if [ $BACKEND_EXIT -ne 0 ]; then
    echo "Backend tests failed!"
    exit 1
else
    echo "All backend tests passed!"
    exit 0
fi