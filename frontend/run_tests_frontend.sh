#!/bin/bash

# Navigate to frontend directory and run tests
cd "$(dirname "$0")" || exit 1

npm test
FRONTEND_EXIT=$?

if [ $FRONTEND_EXIT -ne 0 ]; then
    echo "Frontend tests failed!"
    exit 1
else
    echo "All frontend tests passed!"
    exit 0
fi