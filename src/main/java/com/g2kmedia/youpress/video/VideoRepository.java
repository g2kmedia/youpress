package com.g2kmedia.youpress.video;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface VideoRepository extends JpaRepository<Video, String> {
    List<Video> findByStatus(VideoStatus status);
    List<Video> findByStatusOrderByUploadDateDesc(VideoStatus status, Pageable pageable);

    @Query("SELECT v FROM Video v JOIN FETCH v.channel WHERE v.status = :status and (v.nextRetryDate is null or v.nextRetryDate <= :now)")
    List<Video> findDueByStatusWithChannel(@Param("status") VideoStatus status, @Param("now") Instant now);
}
