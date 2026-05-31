package com.undooschool.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookOfferingRequest {

  @NotBlank(message = "Parent ID cannot be blank")
  private String parentId;

  @NotBlank(message = "Parent timezone cannot be blank")
  private String parentTimeZone;
}
