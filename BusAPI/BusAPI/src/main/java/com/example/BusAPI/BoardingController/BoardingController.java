package com.example.BusAPI.BoardingController;

import com.example.BusAPI.BoardingResponse.BoardingResponse;
import com.example.BusAPI.Helper.BookingWithDistance;
import com.example.BusAPI.Request.BookingRequest;
import org.springframework.web.bind.annotation.*;

import java.util.*;


@RestController
@RequestMapping("/boarding")
@CrossOrigin(origins = "http://localhost:3000")
public class BoardingController {

    private static final int MAX_BUS_ROWS = 20;

    @PostMapping("/sequence")
    public Map<String, Object> getBoardingSequence(@RequestBody List<BookingRequest> bookings) {

        List<BookingWithDistance> validList = new ArrayList<>();
        List<Map<String, String>> invalidList = new ArrayList<>();

        if (bookings == null) {
            return createResponse(validList, invalidList);
        }

        for (BookingRequest b : bookings) {
            if (b == null || b.getSeats() == null || b.getSeats().isEmpty()) {
                Map<String, String> errorRecord = new HashMap<>();
                errorRecord.put("bookingId", b == null ? "UNKNOWN" : String.valueOf(b.getBookingId()));
                errorRecord.put("status", "INVALID_SEAT");
                errorRecord.put("invalidSeat", "NO_SEAT_PROVIDED");
                invalidList.add(errorRecord);
                continue;
            }

            boolean isInvalid = false;
            String invalidSeat = null;
            List<Integer> rows = new ArrayList<>();

            for (String seat : b.getSeats()) {
                int row = extractRowNumber(seat);
                if (row == -1) {
                    isInvalid = true;
                    invalidSeat = seat == null ? "NULL_SEAT" : seat;
                    break;
                } else {
                    rows.add(row);
                }
            }

            if (isInvalid) {
                Map<String, String> errorRecord = new HashMap<>();
                errorRecord.put("bookingId", String.valueOf(b.getBookingId()));
                errorRecord.put("status", "INVALID_SEAT");
                errorRecord.put("invalidSeat", invalidSeat);
                invalidList.add(errorRecord);
                continue;
            }

            int maxRow = rows.stream().mapToInt(Integer::intValue).max().orElse(0);
            validList.add(new BookingWithDistance(String.valueOf(b.getBookingId()), maxRow));
        }

        validList.sort(Comparator
                .comparingInt(BookingWithDistance::getDistance).reversed()
                .thenComparing(BookingWithDistance::getBookingId));

        List<BoardingResponse> sequenced = new ArrayList<>();
        int seq = 1;
        for (BookingWithDistance item : validList) {
            sequenced.add(new BoardingResponse(seq++, item.getBookingId()));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("valid", sequenced);
        response.put("invalid", invalidList);
        return response;
    }


    private int extractRowNumber(String seat) {
        if (seat == null) return -1;

        String num = seat.replaceAll("[^0-9]", "");

        if (num.isEmpty()) {
            return -1;
        }

        int row;
        try {
            row = Integer.parseInt(num);
        } catch (NumberFormatException e) {
            return -1;
        }

        if (row < 1 || row > MAX_BUS_ROWS) {
            return -1;
        }

        return row;
    }

    private Map<String, Object> createResponse(List<BookingWithDistance> validList, List<Map<String, String>> invalidList){
        Map<String, Object> response = new HashMap<>();
        response.put("valid", Collections.emptyList());
        response.put("invalid", invalidList == null ? Collections.emptyList() : invalidList);
        return response;
    }
}
