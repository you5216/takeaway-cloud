package com.takeaway.common.utils;

import cn.hutool.core.date.DatePattern;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间工具类。
 */
public final class DateUtil {

    private static final DateTimeFormatter DEFAULT_FORMATTER =
            DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);

    private DateUtil() {
    }

    public static String format(LocalDateTime time) {
        return time == null ? null : time.format(DEFAULT_FORMATTER);
    }

    public static LocalDateTime parse(String time) {
        return time == null ? null : LocalDateTime.parse(time, DEFAULT_FORMATTER);
    }

    public static String now() {
        return cn.hutool.core.date.DateUtil.now();
    }
}
