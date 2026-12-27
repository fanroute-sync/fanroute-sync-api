package com.fanroute.sync.domain.schedule.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.fanroute.sync.domain.schedule.entity.ItineraryItem;
import com.fanroute.sync.domain.schedule.repository.ItineraryItemRepository;

/**
 * 일차의 표시 순서는 sortOrder입니다. 새 항목은 사용자가 정한 기존 순서를 유지한 채,
 * 시간이 더 늦은 첫 항목 앞에 끼워 넣고(시간이 없으면 맨 뒤) 1부터 다시 번호를 매깁니다.
 */
final class ItineraryItemOrdering {

  private ItineraryItemOrdering() {
  }

  /** existing은 sortOrder 순서여야 합니다. added는 아직 저장 전이어야 하며, 호출 후 저장합니다. */
  static void placeNewItems(ItineraryItemRepository repository, List<ItineraryItem> existing,
      List<ItineraryItem> added) {
    List<ItineraryItem> ordered = merge(existing, added);
    // (day, sort_order) 유니크 제약: 기존 항목을 음수로 먼저 비켜 둔 뒤 다시 매긴다
    for (int index = 0; index < existing.size(); index++) {
      existing.get(index).changeSortOrder(-(index + 1));
    }
    if (!existing.isEmpty()) {
      repository.flush();
    }
    for (int index = 0; index < ordered.size(); index++) {
      ordered.get(index).changeSortOrder(index + 1);
    }
  }

  static List<ItineraryItem> merge(List<ItineraryItem> existing, List<ItineraryItem> added) {
    List<ItineraryItem> result = new ArrayList<>(existing);
    List<ItineraryItem> byTime = added.stream()
        .sorted(Comparator.comparing(ItineraryItem::getScheduledTime,
            Comparator.nullsLast(Comparator.naturalOrder())))
        .toList();
    for (ItineraryItem item : byTime) {
      int position = result.size();
      if (item.getScheduledTime() != null) {
        for (int index = 0; index < result.size(); index++) {
          if (result.get(index).getScheduledTime() != null
              && result.get(index).getScheduledTime().isAfter(item.getScheduledTime())) {
            position = index;
            break;
          }
        }
      }
      result.add(position, item);
    }
    return result;
  }
}
