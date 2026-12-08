package com.g2kmedia.youpress.video;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoRepository extends JpaRepository<Video, String> {
    List<Video> findByStatus(VideoStatus status);
    List<Video> findByStatusOrderByUploadDateDesc(VideoStatus status, Pageable pageable);
}
