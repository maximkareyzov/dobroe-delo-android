package com.dobroedelo.charity.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FormatUtils {

    private static final Locale RU = new Locale("ru", "RU");

    private FormatUtils() {
    }

    public static String formatRubles(long amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(RU);
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return df.format(amount) + " ₽";
    }

    public static String formatDonorsCount(int count) {
        int mod100 = count % 100;
        int mod10 = count % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return count + " человек помогли";
        }
        if (mod10 == 1) {
            return count + " человек помог";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return count + " человека помогли";
        }
        return count + " человек помогли";
    }

    public static String formatDaysLeft(int days) {
        if (days <= 0) return "Сбор завершается";
        int mod100 = days % 100;
        int mod10 = days % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return "Осталось " + days + " дней";
        }
        if (mod10 == 1) {
            return "Остался " + days + " день";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return "Осталось " + days + " дня";
        }
        return "Осталось " + days + " дней";
    }

    public static String formatShortDate(long timestampMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("d MMM", RU);
        return sdf.format(new Date(timestampMs));
    }

    public static String formatReceiptDate(long timestampMs) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", RU);
        return sdf.format(new Date(timestampMs));
    }

    public static String formatRelativeTime(long timestampMs, long nowMs) {
        long diffMinutes = Math.max(0L, (nowMs - timestampMs) / 60_000L);
        if (diffMinutes < 1) return "только что";
        if (diffMinutes < 60) return diffMinutes + " мин назад";
        long diffHours = diffMinutes / 60L;
        if (diffHours < 24) return diffHours + " ч назад";
        return formatShortDate(timestampMs);
    }
}
