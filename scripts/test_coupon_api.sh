#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

echo "=== 1. Create flat coupon with conditions (POST /api/v1/coupons) ==="
resp1=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/coupons" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "FLAT10",
    "type": "flat",
    "discount_value": 10,
    "max_discount_value": 500,
    "single_use": true,
    "conditions": {
      "cart_attributes": {
        "min_cart_value": 1000
      },
      "product_attributes": {
        "vendor": "amul"
      },
      "user_attributes": {
        "region": "Bangalore"
      }
    }
  }')
echo "$resp1"
echo "$resp1" | grep -q "HTTP_STATUS:201"
echo "$resp1" | grep -q '"status":"SUCCESS"'

echo ""
echo "=== 2. Create percentage coupon ==="
resp2=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/coupons" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "SAVE20",
    "type": "percentage",
    "discount_value": 20,
    "max_discount_value": 500,
    "single_use": false
  }')
echo "$resp2"
echo "$resp2" | grep -q "HTTP_STATUS:201"
echo "$resp2" | grep -q '"status":"SUCCESS"'

echo ""
echo "=== 3. Failure case: duplicate coupon code (expect 409 FAILURE) ==="
resp3=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/coupons" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "FLAT10",
    "type": "flat",
    "discount_value": 50
  }')
echo "$resp3"
echo "$resp3" | grep -q "HTTP_STATUS:409"
echo "$resp3" | grep -q '"status":"FAILURE"'

echo ""
echo "=== 4. Failure case: percentage > 100 (expect 400 FAILURE) ==="
resp4=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/coupons" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "INVALIDPCT",
    "type": "percentage",
    "discount_value": 150
  }')
echo "$resp4"
echo "$resp4" | grep -q "HTTP_STATUS:400"
echo "$resp4" | grep -q '"status":"FAILURE"'

echo ""
echo "All Coupon Creation API tests passed!"
