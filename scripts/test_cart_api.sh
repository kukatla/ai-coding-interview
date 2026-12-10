#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

echo "=== 1. Create cart with product_id list and optional quantity (POST /api/users/1/v1/cart) ==="
resp1=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1 },
      { "product_id": 2, "quantity": 3 }
    ]
  }')
echo "$resp1"
echo "$resp1" | grep -q "HTTP_STATUS:201"
echo "$resp1" | grep -q '"status":"SUCCESS"'

echo ""
echo "=== 2. Create cart via /api/v1/users/1/cart with duplicate product aggregation ==="
resp2=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/users/1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1, "quantity": 2 },
      { "product_id": 1, "quantity": 1 }
    ]
  }')
echo "$resp2"
echo "$resp2" | grep -q "HTTP_STATUS:201"
echo "$resp2" | grep -q '"quantity":3'
echo "$resp2" | grep -q '"total_value":180.00'

echo ""
echo "=== 3. Failure case: non-existent user (expect 404 FAILURE) ==="
resp3=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/users/999/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1 }
    ]
  }')
echo "$resp3"
echo "$resp3" | grep -q "HTTP_STATUS:404"
echo "$resp3" | grep -q '"status":"FAILURE"'

echo ""
echo "=== 4. Failure case: non-existent product_id (expect 404 FAILURE) ==="
resp4=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1 },
      { "product_id": 999, "quantity": 2 }
    ]
  }')
echo "$resp4"
echo "$resp4" | grep -q "HTTP_STATUS:404"
echo "$resp4" | grep -q '"status":"FAILURE"'

echo ""
echo "=== 5. Failure case: invalid quantity = 0 (expect 400 FAILURE) ==="
resp5=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1, "quantity": 0 }
    ]
  }')
echo "$resp5"
echo "$resp5" | grep -q "HTTP_STATUS:400"
echo "$resp5" | grep -q '"status":"FAILURE"'

echo ""
echo "=== 6. Failure case: empty cart array (expect 400 FAILURE) ==="
resp6=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": []
  }')
echo "$resp6"
echo "$resp6" | grep -q "HTTP_STATUS:400"
echo "$resp6" | grep -q '"status":"FAILURE"'

echo ""
echo "All Cart API tests passed!"
