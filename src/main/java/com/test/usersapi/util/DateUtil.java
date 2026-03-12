package com.test.usersapi.util;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final String MADAGASCAR_TIMEZONE = "Indian/Antananarivo";
    private static final String DATE_FORMAT = "dd-MM-yyyy HH:mm";

    public static String getCurrentTimeMadagascar() {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of(MADAGASCAR_TIMEZONE));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
        return now.format(formatter);
    }
}