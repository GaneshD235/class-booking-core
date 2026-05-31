package com.undooschool.booking.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfferingResponse {

  private Long id;
  private Long courseId;
  private String teacherId;
  private String title;
  private String description;
  private String timeZone;
  private List<SessionResponse> sessions;
}
