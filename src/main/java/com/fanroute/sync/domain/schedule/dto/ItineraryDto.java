package com.fanroute.sync.domain.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.fanroute.sync.domain.schedule.entity.ItineraryItemType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ItineraryDto {
  private ItineraryDto() {}

  public record CreateItemRequest(@NotNull ItineraryItemType type, LocalTime scheduledTime,
      @NotBlank String title, Integer durationMinutes, Long placeId) {}
  public record UpdateItemRequest(LocalTime scheduledTime, @NotBlank String title,
      Integer durationMinutes, Long placeId) {}
  public record ReorderRequest(@NotNull List<Long> itemIds) {}
  public record AddPlaceRequest(
      @NotNull Long placeId, @NotNull LocalTime scheduledTime) {}
  public record AddTemplateRequest(@NotNull Long templateId) {}
  public record ItemResponse(Long id, int sortOrder, LocalTime scheduledTime, ItineraryItemType type,
      String title, Integer durationMinutes, Long placeId, Long concertId, boolean fixed,
      @Schema(description = "연결된 장소 또는 공연장의 위도 (좌표 없으면 null)", nullable = true)
      Double latitude,
      @Schema(description = "연결된 장소 또는 공연장의 경도 (좌표 없으면 null)", nullable = true)
      Double longitude) {}
  public record DayResponse(Long itineraryDayId, LocalDate date, boolean concertDay,
      List<ItemResponse> items) {}
}
