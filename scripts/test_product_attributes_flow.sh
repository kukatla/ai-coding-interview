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

# 1. Create Coupon with product_attributes: { "vendor": "amul" }
coupon_req='{
  "code": "AMUL100",
  "type": "flat",
  "discount_value": 100,
  "max_discount_value": 100,
  "single_use": false,
  "conditions": {
    "product_attributes": {
      "vendor": "amul"
    }
  }
}'
call_api "Step 1: Create Coupon (AMUL100 with vendor=amul)" "POST" "/api/v1/coupons" "${coupon_req}" "201"

# 2. Create Cart with non-Amul product (product_id=3: Whole Wheat Bread, vendor=britannia)
non_amul_cart_req='{
  "cart": [
    {
      "product_id": 3,
      "quantity": 2
    }
  ]
}'
call_api "Step 2: Create Cart with Non-Amul Product (vendor=britannia)" "POST" "/api/users/1/v1/cart" "${non_amul_cart_req}" "201"
NON_AMUL_CART_ID=$(echo "${LAST_RESPONSE}" | python3 -c "import sys, json; print(json.load(sys.stdin)['cart']['cart_id'])")

# 3. Check Eligibility for Non-Amul Cart (expect eligible=false)
non_amul_elig_req="{
  \"coupon\": \"AMUL100\",
  \"cart_id\": ${NON_AMUL_CART_ID}
}"
call_api "Step 3: Check Eligibility for Non-Amul Cart (expect eligible=false)" "POST" "/api/v1/users/1/cart/${NON_AMUL_CART_ID}/checkCouponElibility" "${non_amul_elig_req}" "200"

python3 - "${LAST_RESPONSE}" << 'PY'
import json, sys
resp = json.loads(sys.argv[1])
assert resp["status"] == "SUCCESS"
assert resp["eligible"] is False, f"Expected eligible=False: {resp}"
assert float(resp["discount_amount"]) == 0.00
print("Verified Step 3: Non-Amul cart is NOT eligible for AMUL100")
PY
echo ""

# 4. Create Cart with Amul product (product_id=2: Amul Butter, vendor=amul)
amul_cart_req='{
  "cart": [
    {
      "product_id": 2,
      "quantity": 1
    }
  ]
}'
call_api "Step 4: Create Cart with Amul Product (vendor=amul)" "POST" "/api/users/1/v1/cart" "${amul_cart_req}" "201"
AMUL_CART_ID=$(echo "${LAST_RESPONSE}" | python3 -c "import sys, json; print(json.load(sys.stdin)['cart']['cart_id'])")

# 5. Check Eligibility for Amul Cart (expect eligible=true, discount=100.00)
amul_elig_req="{
  \"coupon\": \"AMUL100\",
  \"cart_id\": ${AMUL_CART_ID}
}"
call_api "Step 5: Check Eligibility for Amul Cart (expect eligible=true)" "POST" "/api/v1/users/1/cart/${AMUL_CART_ID}/checkCouponElibility" "${amul_elig_req}" "200"

python3 - "${LAST_RESPONSE}" << 'PY'
import json, sys
resp = json.loads(sys.argv[1])
assert resp["status"] == "SUCCESS"
assert resp["eligible"] is True, f"Expected eligible=True: {resp}"
assert float(resp["cart_total"]) == 250.00
assert float(resp["discount_amount"]) == 100.00
assert float(resp["final_amount"]) == 150.00
print("Verified Step 5: Amul cart IS eligible for AMUL100 (discount=100.00, final_amount=150.00)")
PY
