package com.undooschool.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private Long id;
    private String parentId;
    private OfferingResponse offering;
    private String status;
    private String bookedAt;
}
