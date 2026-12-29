package com.shingu.roadmap.member.event;

/** 회원 탈퇴가 커밋된 뒤 정리할 정보. 프로필 이미지가 없으면 null */
public record MemberWithdrawnEvent(String profileImageUrl) { }
