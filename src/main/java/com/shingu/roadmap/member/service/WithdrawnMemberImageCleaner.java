package com.shingu.roadmap.member.service;

import com.shingu.roadmap.common.service.ImageService;
import com.shingu.roadmap.member.event.MemberWithdrawnEvent;
import com.shingu.roadmap.member.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 탈퇴한 회원의 프로필 이미지 파일을 삭제합니다.
 * 파일 삭제는 되돌릴 수 없으므로 탈퇴가 커밋된 뒤에만 실행합니다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WithdrawnMemberImageCleaner {

    // ImageService 가 만든 "/images/{UUID}.{확장자}" 만 허용한다. URL 은 회원이 임의로 보낼 수 있는 값이다.
    private static final Pattern UPLOADED_IMAGE =
            Pattern.compile("/images/([0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.[A-Za-z]{3,4})$");

    private final ImageService imageService;
    private final ProfileRepository profileRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void deleteProfileImage(MemberWithdrawnEvent event) {
        if (event.profileImageUrl() == null) return;

        Matcher matcher = UPLOADED_IMAGE.matcher(event.profileImageUrl());
        if (!matcher.find()) return;

        String filename = matcher.group(1);
        try {
            // 다른 회원의 이미지 주소를 자기 프로필에 넣고 탈퇴해 지우는 것을 막는다.
            if (profileRepository.existsByProfileImageUrlEndingWith(filename)) return;
            imageService.deleteImage(filename);
        } catch (Exception e) {
            log.error("탈퇴 회원의 프로필 이미지 삭제 실패: {}", filename, e);
        }
    }
}
