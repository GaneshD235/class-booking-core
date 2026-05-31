package com.undooschool.booking.payload.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaginatedResult<T> {
  private List<T> results;
  private int page;
  private int size;
  private long totalCount;
  private int totalPages;
}
