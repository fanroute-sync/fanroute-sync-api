package com.fanroute.sync.domain.place.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.fanroute.sync.domain.place.entity.Place;
import com.fanroute.sync.domain.place.entity.PlaceCategory;

public interface PlaceRepository extends JpaRepository<Place, Long> {

  Optional<Place> findByContentId(String contentId);

  Page<Place> findByCategory(PlaceCategory category, Pageable pageable);

  /** pattern은 소문자로 감싼 LIKE 패턴(%검색어%). 이름 또는 주소에서 찾습니다. */
  @Query("select p from Place p where (:category is null or p.category = :category) "
      + "and (lower(p.name) like :pattern or lower(p.address) like :pattern)")
  Page<Place> search(@Param("category") PlaceCategory category,
      @Param("pattern") String pattern, Pageable pageable);

  List<Place> findByCategoryNotAndLatitudeIsNotNullAndLongitudeIsNotNull(PlaceCategory category);
}
