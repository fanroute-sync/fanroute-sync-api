package com.fanroute.sync.domain.place.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.fanroute.sync.domain.place.entity.Place;
import com.fanroute.sync.domain.place.entity.PlaceCategory;
import com.fanroute.sync.support.AbstractRepositoryTest;

class PlaceRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private PlaceRepository placeRepository;

  @Test
  @DisplayName("contentId로 장소를 조회한다")
  void findsByContentId() {
    placeRepository.saveAndFlush(createPlace("126508", PlaceCategory.ACCOMMODATION));

    assertThat(placeRepository.findByContentId("126508")).isPresent();
    assertThat(placeRepository.findByContentId("없는ID")).isEmpty();
  }

  @Test
  @DisplayName("카테고리로 필터링해서 조회한다")
  void findsByCategory() {
    placeRepository.saveAndFlush(createPlace("126508", PlaceCategory.ACCOMMODATION));
    placeRepository.saveAndFlush(createPlace("126509", PlaceCategory.ATTRACTION));

    Page<Place> page = placeRepository.findByCategory(
        PlaceCategory.ACCOMMODATION, PageRequest.of(0, 20));

    assertThat(page.getContent()).hasSize(1);
    assertThat(page.getContent().get(0).getContentId()).isEqualTo("126508");
  }

  @Test
  @DisplayName("검색어로 이름이나 주소를 대소문자 구분 없이 찾고, 카테고리 필터와 함께 쓴다")
  void searchesByNameOrAddress() {
    placeRepository.saveAndFlush(createPlace("1", PlaceCategory.ATTRACTION, "감천문화마을", "부산 사하구"));
    placeRepository.saveAndFlush(createPlace("2", PlaceCategory.RESTAURANT, "Haeundae Grill", "부산 해운대구"));
    placeRepository.saveAndFlush(createPlace("3", PlaceCategory.ATTRACTION, "해운대해수욕장", "부산 해운대구"));

    assertThat(placeRepository.search(null, "%감천%", PageRequest.of(0, 20)).getContent())
        .extracting(Place::getContentId).containsExactly("1");
    assertThat(placeRepository.search(null, "%haeundae%", PageRequest.of(0, 20)).getContent())
        .extracting(Place::getContentId).containsExactly("2");
    assertThat(placeRepository.search(null, "%해운대%", PageRequest.of(0, 20)).getContent())
        .extracting(Place::getContentId).containsExactlyInAnyOrder("2", "3");
    assertThat(placeRepository.search(PlaceCategory.ATTRACTION, "%해운대%", PageRequest.of(0, 20)).getContent())
        .extracting(Place::getContentId).containsExactly("3");
  }

  private Place createPlace(String contentId, PlaceCategory category) {
    return createPlace(contentId, category, "테스트 장소", "부산");
  }

  private Place createPlace(String contentId, PlaceCategory category, String name, String address) {
    return Place.create(
        contentId, category, "32", name, address, null, null, 35.1, 129.0, null, null, null,
        null, "26", null, null, null, null, null, null, Instant.now());
  }
}
