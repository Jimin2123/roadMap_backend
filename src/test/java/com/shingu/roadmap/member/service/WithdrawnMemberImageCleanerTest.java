package com.shingu.roadmap.member.service;

import com.shingu.roadmap.common.service.ImageService;
import com.shingu.roadmap.member.event.MemberWithdrawnEvent;
import com.shingu.roadmap.member.repository.ProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class WithdrawnMemberImageCleanerTest {

    private static final String FILE = "5a5a7717-0ce8-4edc-bd82-33bdcf66a63d.png";

    private final ImageService imageService = mock(ImageService.class);
    private final ProfileRepository profileRepository = mock(ProfileRepository.class);
    private final WithdrawnMemberImageCleaner cleaner = new WithdrawnMemberImageCleaner(imageService, profileRepository);

    @Test
    @DisplayName("탈퇴 회원이 올린 이미지를 삭제한다")
    void deletesOwnImage() throws Exception {
        cleaner.deleteProfileImage(new MemberWithdrawnEvent("http://localhost:8080/api/v1/images/" + FILE));

        verify(imageService).deleteImage(FILE);
    }

    @Test
    @DisplayName("다른 회원이 쓰는 이미지는 지우지 않는다")
    void keepsImageUsedByAnotherMember() {
        when(profileRepository.existsByProfileImageUrlEndingWith(FILE)).thenReturn(true);

        cleaner.deleteProfileImage(new MemberWithdrawnEvent("http://localhost:8080/images/" + FILE));

        verifyNoInteractions(imageService);
    }

    @Test
    @DisplayName("업로드 형식이 아닌 주소는 무시한다")
    void ignoresUnexpectedPath() {
        cleaner.deleteProfileImage(new MemberWithdrawnEvent("http://localhost:8080/images/../../application.yml"));

        verifyNoInteractions(imageService);
    }
}
