#!/bin/bash

echo "==================================="
echo "Running Backend Tests..."
echo "==================================="
./backend/run_tests_backend.sh
BACKEND_EXIT=$?

echo ""
echo "==================================="
echo "Running Frontend Tests..."
echo "==================================="
./frontend/run_tests_frontend.sh
FRONTEND_EXIT=$?

echo ""
echo "==================================="
if [ $BACKEND_EXIT -ne 0 ] || [ $FRONTEND_EXIT -ne 0 ]; then
    echo "❌ Some tests failed!"
    exit 1
else
    echo "✅ All tests passed!"
    exit 0
fi