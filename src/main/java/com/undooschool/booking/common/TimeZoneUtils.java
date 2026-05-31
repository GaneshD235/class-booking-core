package com.undooschool.booking.common;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class TimeZoneUtils {

  private TimeZoneUtils() {}

  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  public static String toZonedString(Instant instant, String timeZone) {
    return FORMATTER.format(instant.atZone(ZoneId.of(timeZone)));
  }

  public static Instant toUtcInstant(LocalDateTime localDateTime, String timeZone) {
    return localDateTime.atZone(ZoneId.of(timeZone)).toInstant();
  }
}
