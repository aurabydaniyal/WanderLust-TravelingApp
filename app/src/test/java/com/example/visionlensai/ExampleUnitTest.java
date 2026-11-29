package com.example.visionlensai;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExampleUnitTest {
    @Test
    public void priceUtils_parsesAndFormatsCorrectly() {
        assertEquals(1499.0, PriceUtils.parsePrice("$1,499"), 0.01);
        assertEquals(1250.50, PriceUtils.parsePrice("$1,250.50"), 0.01);
        assertEquals(0.0, PriceUtils.parsePrice(""), 0.01);
        assertEquals("$4,497", PriceUtils.formatCurrency(1499.0 * 3));
        assertEquals("$1,250.50", PriceUtils.formatCurrency(1250.5));
        assertEquals("$1,890", PriceUtils.normalizePriceDisplay("1890"));
    }

    @Test
    public void productAndBookingModels_preserveFields() {
        Product product = new Product(1, "Lake Como", "Italy", "Europe", "7 Days", "$1,499",
                "Desc", 0, "tour_lake_como", "", "https://maps.google.com", 50);
        assertEquals(1, product.getId());
        assertEquals(50, product.getTotalSeats());
        assertEquals("tour_lake_como", product.getImageResName());

        Booking booking = new Booking(10, "WL-123456", "student@edu.com", "Ali",
                1, "Lake Como", "Italy", "2026-12-10", 3, 1499.0, 4497.0,
                DatabaseHelper.STATUS_RESERVED, "", "2026-11-21 14:00");
        assertEquals("WL-123456", booking.bookingNumber);
        assertEquals(3, booking.seats);
        assertEquals(4497.0, booking.totalPrice, 0.01);
    }
}
