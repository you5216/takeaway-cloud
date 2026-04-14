package com.takeaway.common.result;

import java.lang.annotation.*;

/**
 * 标记接口无需统一包装。
 * 仅在文件下载、第三方回调等特殊场景使用。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreResponseWrap {
}
