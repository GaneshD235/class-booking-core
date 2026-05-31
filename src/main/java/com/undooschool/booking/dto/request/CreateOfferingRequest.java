package com.undooschool.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOfferingRequest {

  @NotNull(message = "Course ID cannot be null")
  private Long courseId;

  @NotBlank(message = "Teacher ID cannot be blank")
  private String teacherId;

  @NotBlank(message = "Title cannot be blank")
  private String title;

  private String description;

  @NotBlank(message = "Timezone cannot be blank")
  private String timeZone;
}
