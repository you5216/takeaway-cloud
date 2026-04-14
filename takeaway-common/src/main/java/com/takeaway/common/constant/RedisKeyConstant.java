package com.takeaway.common.constant;

/**
 * Redis key 前缀统一管理。
 */
public final class RedisKeyConstant {

    private RedisKeyConstant() {
    }

    public static final String LOGIN_TOKEN_PREFIX = "takeaway:login:token:";
    public static final String USER_CART_PREFIX = "takeaway:cart:user:";
    public static final String VERIFY_CODE_PREFIX = "takeaway:verify:code:";
}
