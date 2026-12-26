package com.fanroute.sync.domain.schedule.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fanroute.sync.domain.schedule.entity.ItineraryItem;
import com.fanroute.sync.domain.schedule.entity.ItineraryItemType;
import com.fanroute.sync.domain.schedule.repository.ItineraryItemRepository;

class ItineraryItemOrderingTest {

  @Test
  @DisplayName("새 항목은 시간이 더 늦은 첫 항목 앞에, 시간이 없으면 맨 뒤에 들어간다")
  void insertsNewItemsByTime() {
    ItineraryItem breakfast = item("아침", 1, LocalTime.of(9, 0));
    ItineraryItem concert = item("공연", 2, LocalTime.of(19, 0));
    ItineraryItem lunch = item("점심", 0, LocalTime.of(12, 0));
    ItineraryItem memo = item("메모", 0, null);

    assertThat(ItineraryItemOrdering.merge(List.of(breakfast, concert), List.of(memo, lunch)))
        .containsExactly(breakfast, lunch, concert, memo);
  }

  @Test
  @DisplayName("사용자가 바꾼 기존 순서는 그대로 두고 1부터 다시 번호를 매긴다")
  void keepsManualOrderAndRenumbers() {
    ItineraryItemRepository repository = mock(ItineraryItemRepository.class);
    ItineraryItem cafe = item("카페", 1, LocalTime.of(15, 0));
    ItineraryItem gallery = item("갤러리", 2, LocalTime.of(10, 0));
    ItineraryItem dinner = item("저녁", 0, LocalTime.of(18, 0));

    ItineraryItemOrdering.placeNewItems(repository, List.of(cafe, gallery), List.of(dinner));

    assertThat(List.of(cafe.getSortOrder(), gallery.getSortOrder(), dinner.getSortOrder()))
        .containsExactly(1, 2, 3);
    verify(repository).flush();
  }

  private ItineraryItem item(String title, int sortOrder, LocalTime time) {
    return ItineraryItem.create(null, sortOrder, time, ItineraryItemType.CUSTOM, null, null, title, 60);
  }
}
