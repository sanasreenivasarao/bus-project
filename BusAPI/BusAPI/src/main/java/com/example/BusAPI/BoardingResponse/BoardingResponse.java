package com.example.BusAPI.BoardingResponse;

public class BoardingResponse {

    private int sequence;
    private String bookingId;

    public BoardingResponse(int sequence, String bookingId) {
        this.sequence = sequence;
        this.bookingId = bookingId;
    }

    public int getSequence() {
        return sequence;
    }

    public String getBookingId() {
        return bookingId;
    }
}
