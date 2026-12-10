#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

echo "=== 1. Create a coupon requiring min_cart_value = 500 ==="
curl -sS -X POST "${BASE_URL}/api/v1/coupons" \
  -H "Content-Type: application/json" \
  -d '{
    "code": "CART500",
    "type": "flat",
    "discount_value": 100,
    "max_discount_value": 100,
    "single_use": false,
    "conditions": {
      "cart_attributes": {
        "min_cart_value": 500
      }
    }
  }'
echo ""

echo "=== 2. Create a cart below min_cart_value (1 x 60 + 1 x 250 = 310) ==="
small_cart_resp=$(curl -sS -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 1, "quantity": 1 },
      { "product_id": 2, "quantity": 1 }
    ]
  }')
echo "$small_cart_resp"
small_cart_id=$(echo "$small_cart_resp" | python3 -c "import sys, json; print(json.load(sys.stdin)['cart']['cart_id'])")

echo "=== 3. Check eligibility on small cart (expect eligible=false) ==="
ineligible_resp=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/users/1/cart/${small_cart_id}/checkCouponElibility" \
  -H "Content-Type: application/json" \
  -d "{
    \"coupon\": \"CART500\",
    \"cart_id\": ${small_cart_id}
  }")
echo "$ineligible_resp"
echo "$ineligible_resp" | grep -q "HTTP_STATUS:200"
echo "$ineligible_resp" | grep -q '"eligible":false'

echo ""
echo "=== 4. Create a cart meeting min_cart_value (3 x 250 = 750) ==="
eligible_cart_resp=$(curl -sS -X POST "${BASE_URL}/api/users/1/v1/cart" \
  -H "Content-Type: application/json" \
  -d '{
    "cart": [
      { "product_id": 2, "quantity": 3 }
    ]
  }')
echo "$eligible_cart_resp"
eligible_cart_id=$(echo "$eligible_cart_resp" | python3 -c "import sys, json; print(json.load(sys.stdin)['cart']['cart_id'])")

echo "=== 5. Check eligibility on eligible cart (expect eligible=true, discount=100.00) ==="
eligible_resp=$(curl -sS -w "\nHTTP_STATUS:%{http_code}" -X POST "${BASE_URL}/api/v1/users/1/cart/${eligible_cart_id}/checkCouponElibility" \
  -H "Content-Type: application/json" \
  -d "{
    \"coupon\": \"CART500\",
    \"cart_id\": ${eligible_cart_id}
  }")
echo "$eligible_resp"
echo "$eligible_resp" | grep -q "HTTP_STATUS:200"
echo "$eligible_resp" | grep -q '"eligible":true'
echo "$eligible_resp" | grep -q '"discount_amount":100.00'

echo ""
echo "All Coupon Eligibility API tests passed!"
