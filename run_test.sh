#!/bin/bash

# Run Vite frontend tests
echo "Running Vite frontend tests..."
cd frontend && npm test
FRONTEND_EXIT=$?

# Run backend tests
echo "Running backend tests..."
cd ../backend && ./gradlew test
BACKEND_EXIT=$?

# Return to root directory
cd ..

# Check if any tests failed
if [ $FRONTEND_EXIT -ne 0 ] || [ $BACKEND_EXIT -ne 0 ]; then
    echo "Tests failed!"
    exit 1
else
    echo "All tests passed!"
    exit 0
fi