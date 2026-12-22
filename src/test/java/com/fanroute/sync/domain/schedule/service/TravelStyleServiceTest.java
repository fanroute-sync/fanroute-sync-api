package com.fanroute.sync.domain.schedule.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fanroute.sync.domain.schedule.dto.TripPlanDto;
import com.fanroute.sync.domain.schedule.entity.TravelIntensityType;
import com.fanroute.sync.domain.schedule.entity.CompanionType;
import com.fanroute.sync.domain.schedule.entity.TravelMbtiType;
import com.fanroute.sync.domain.schedule.entity.TripPlan;
import com.fanroute.sync.domain.schedule.repository.TripPlanRepository;
import com.fanroute.sync.support.UserFixture;

@ExtendWith(MockitoExtension.class)
class TravelStyleServiceTest {

  @Mock
  private TripPlanRepository tripPlanRepository;

  @Test
  @DisplayName("여행 강도, 복수 동행, 여행 MBTI를 저장한다")
  void updatesTravelStyle() {
    TripPlan tripPlan = TripPlan.create(UserFixture.activeUser(), null,
        Instant.parse("2026-09-01T00:00:00Z"), Instant.parse("2026-09-03T09:00:00Z"), null,
        List.of(), List.of("맛집"));
    when(tripPlanRepository.findByIdAndUserId(1L, null)).thenReturn(Optional.of(tripPlan));

    TripPlanDto.TravelStyleResponse response = service().update(UserFixture.activeUser(), 1L,
        new TripPlanDto.UpdateTravelStyleRequest(TravelIntensityType.TIGHT,
            List.of(CompanionType.FRIEND, CompanionType.CHILD), TravelMbtiType.FOOD_EXPLORER));

    assertThat(response.travelIntensity()).isEqualTo(TravelIntensityType.TIGHT);
    assertThat(response.companions()).containsExactly(CompanionType.FRIEND, CompanionType.CHILD);
    assertThat(response.travelMbti()).isEqualTo(TravelMbtiType.FOOD_EXPLORER);
    assertThat(tripPlan.getPreferences()).containsExactly("맛집");
  }

  @Test
  @DisplayName("여행 스타일 조회 시 영속성 컬렉션 프록시가 아닌 복사본 리스트를 반환한다")
  void getsTravelStyleWithDetachedCompanionsCopy() {
    TripPlan tripPlan = TripPlan.create(UserFixture.activeUser(), null,
        Instant.parse("2026-09-01T00:00:00Z"), Instant.parse("2026-09-03T09:00:00Z"), null,
        List.of(CompanionType.FRIEND), List.of());
    when(tripPlanRepository.findByIdAndUserId(1L, null)).thenReturn(Optional.of(tripPlan));

    TripPlanDto.TravelStyleResponse response = service().get(UserFixture.activeUser(), 1L);

    assertThat(response.travelIntensity()).isNull();
    assertThat(response.companions()).containsExactly(CompanionType.FRIEND);
    assertThat(response.companions()).isNotSameAs(tripPlan.getCompanions());
    assertThat(response.travelMbti()).isNull();
  }

  private TravelStyleService service() {
    return new TravelStyleService(tripPlanRepository);
  }
}
