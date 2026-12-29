package com.shingu.roadmap.member.repository;

import com.shingu.roadmap.member.domain.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    boolean existsByProfileImageUrlEndingWith(String filename);
}
