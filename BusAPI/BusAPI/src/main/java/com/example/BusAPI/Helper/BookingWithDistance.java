package com.example.BusAPI.Helper;

public class BookingWithDistance {
    private String bookingId;
    private int distance;

    public BookingWithDistance(String bookingId, int distance) {
        this.bookingId = bookingId;
        this.distance = distance;
    }

    public String getBookingId() { return bookingId; }
    public int getDistance() { return distance; }
}

