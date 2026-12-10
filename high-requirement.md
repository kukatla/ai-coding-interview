
Generic Coupon service  for ecommerce website



Different types of coupons
<!-- 1. % based discount - with upper limit for the discount (max 500 rupees) -->
2. Flat discount
3. Cart attributes based Coupon  (min cart - 500)
<!-- 5. user attribute based Coupon (new user, region) -->
6. Single Use coupon 
7. Product attribute based Coupon


Entities
- Coupon
    - Max Discount value
    - Type : Flat, Percentage
    - single_use: true,
    - conditions : {
        "cart_attributes" : {
            "min_cart_value" : 1000
        },
        "product_attributes" : {
            "vendor" : "amul"
        },
        "user_attributes" : {
            "region" : "Bangalore"
        }
    }

UserCoupons
-  user_id : coupon_id

User

Cart
- Product


# APIs / interface

1.
 /api/v1/users/<user_id>/cart/{cart_id}/checkCouponElibility
    {
        "coupon" : "",
        "cart_id" : '',
    }
    {

    }
}

2. POST /api/v1/coupons - create coupon

3. POST /api/v1/cart 

4. api/v1/users/<user_id>/markCouponUsed
{
    "coupon" : "",
    "user_id" : ""
}
