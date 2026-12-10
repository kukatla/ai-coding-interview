
Generic Coupon service  for ecommerce website



Different types of coupons

2. Flat discount
3. Cart attributes based Coupon  (min cart - 500)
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
-  state: used
-  used_counter : 1


interface CouponTypeStrategy { // implemented SingleUse, Flat, Percentage
    calculateDiscount(Cart cart)
    getMaximumDiscount()
}


class SinglUse implements CouponTypeStrategy {

}

interface CouponDiscountStrategy { 

    
}




User


Cart
- Product


# APIs / interface

Check COupon eligiliby 
Given a coupon Code and cart_ID check if the coupon can be applied or not based the the user attributes and cart attributes
 /api/v1/users/<user_id>/cart/{cart_id}/checkCouponElibility
    {
        "coupon" : "",
        "cart_id" : '',
    }
}

2. POST /api/v1/coupons - create coupon
{
    "code": "FLAT10",
    "type": "flat",
    "discount_value": 10,
    coupon_type : "flat/single",
    "coupon_attributes" : {
        "min_cart_value" : 500,
        "flat_discount" : 100,
        "no_of_times" : 1
    },
    "max_discount_value": 500,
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
}


3. POST /api/users/user_id/v1/cart
{
    cart : [
        {
            "product_id":1
        },
        {
            "product_id":2
        }
    ]
}

4. api/v1/users/<user_id>/markCoupon
{
    "coupon" : "FLAT10",
    "status" : "available/used",
}
