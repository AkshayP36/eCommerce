package com.akshay.product.constants;

import java.time.Duration;

public class CacheConstants {

    private CacheConstants(){};

    public static final String PRODUCT_KEY_PREFIX = "PRODUCT::";
    public static final String CATEGORY_KEY_PREFIX= "CATEGORY::";
    public static final String ORDER_KEY_PREFIX= "ORDER::";

    public static final String IDEMPOTENCY_KEY_PREFIX= "IDEMPOTENCY::";

    public static final Duration PRODUCT_TTL = Duration.ofMinutes(10);
    public static final Duration CATEGORY_TTL= Duration.ofMinutes(10);
    public static final Duration ORDER_TTL = Duration.ofMinutes(10);
    public static final Duration IDEMPOTENCY_TTL= Duration.ofSeconds(30);
}
