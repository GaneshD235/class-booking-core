package com.undooschool.booking.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddSessionRequest {

  @NotNull(message = "Start time cannot be null")
  private LocalDateTime startTime;

  @NotNull(message = "End time cannot be null")
  private LocalDateTime endTime;
}
