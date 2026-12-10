#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

pretty_json() {
  python3 -c 'import sys, json; print(json.dumps(json.load(sys.stdin), indent=2))'
}

call_api() {
  local title="$1"
  local method="$2"
  local path="$3"
  local body="$4"
  local expected_status="$5"

  echo "=================================================================="
  echo "${title}"
  echo "=================================================================="
  echo "Request: ${method} ${BASE_URL}${path}"
  echo "Request Body:"
  echo "${body}" | pretty_json
  echo ""

  local raw
  raw=$(curl -sS -w "\n%{http_code}" -X "${method}" "${BASE_URL}${path}" \
    -H "Content-Type: application/json" \
    -d "${body}")

  local http_status
  http_status=$(echo "${raw}" | tail -n 1)
  local resp_body
  resp_body=$(echo "${raw}" | sed '$d')

  echo "Response Status: ${http_status}"
  echo "Response Body:"
  echo "${resp_body}" | pretty_json
  echo ""

  if [[ "${http_status}" != "${expected_status}" ]]; then
    echo "ERROR: Expected HTTP ${expected_status}, got ${http_status}" >&2
    exit 1
  fi

  LAST_RESPONSE="${resp_body}"
}

# 1. Create a New Coupon (FLAT200)
coupon_req='{
  "code": "FLAT200",
  "type": "flat",
  "discount_value": 200,
  "max_discount_value": 200,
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
}'
call_api "Step 1: Create Coupon (FLAT200)" "POST" "/api/v1/coupons" "${coupon_req}" "201"

# 2. Create Cart with 2 Products (2x Amul Butter @ 250 + 1x Amul Pure Ghee @ 650 = 1150.00)
cart_req='{
  "cart": [
    {
      "product_id": 2,
      "quantity": 2
    },
    {
      "product_id": 4,
      "quantity": 1
    }
  ]
}'
call_api "Step 2: Create Cart with 2 Products (user_id=1)" "POST" "/api/users/1/v1/cart" "${cart_req}" "201"
CART_ID=$(echo "${LAST_RESPONSE}" | python3 -c "import sys, json; print(json.load(sys.stdin)['cart']['cart_id'])")

# 3. Check Coupon Eligibility for the Created Cart
eligibility_req="{
  \"coupon\": \"FLAT200\",
  \"cart_id\": ${CART_ID}
}"
call_api "Step 3: Check Coupon Eligibility (user_id=1, cart_id=${CART_ID})" "POST" "/api/v1/users/1/cart/${CART_ID}/checkCouponElibility" "${eligibility_req}" "200"

python3 - "${LAST_RESPONSE}" << 'PY'
import json, sys
resp = json.loads(sys.argv[1])
assert resp["status"] == "SUCCESS", f"Unexpected status: {resp}"
assert resp["eligible"] is True, f"Expected eligible=True: {resp}"
assert float(resp["cart_total"]) == 1150.00, f"Unexpected cart_total: {resp}"
assert float(resp["discount_amount"]) == 200.00, f"Unexpected discount_amount: {resp}"
assert float(resp["final_amount"]) == 950.00, f"Unexpected final_amount: {resp}"
print("Assertions passed: FLAT200 is eligible, discount=200.00, final_amount=950.00")
PY
