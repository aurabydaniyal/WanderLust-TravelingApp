package com.example.visionlensai;

import java.text.NumberFormat;
import java.util.Locale;

public final class PriceUtils {

    private PriceUtils() {
    }

    public static double parsePrice(String priceStr) {
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return 0.0;
        }
        try {
            String cleaned = priceStr.replaceAll("[^0-9.]", "");
            if (cleaned.isEmpty()) {
                return 0.0;
            }
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.US);
        if (Math.abs(amount - Math.round(amount)) < 0.01) {
            format.setMaximumFractionDigits(0);
            return "$" + format.format(Math.round(amount));
        } else {
            format.setMinimumFractionDigits(2);
            format.setMaximumFractionDigits(2);
            return "$" + format.format(amount);
        }
    }

    public static String normalizePriceDisplay(String rawInput) {
        double parsed = parsePrice(rawInput);
        if (parsed > 0) {
            return formatCurrency(parsed);
        }
        return rawInput != null && !rawInput.trim().isEmpty() ? rawInput.trim() : "$0";
    }
}
