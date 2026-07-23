package yong.splearn.adapter.webapi.dto;

import yong.splearn.domain.member.Member;

public record MemberInfoUpdateResponse(Long memberId, String nickname, String profileAddress,
                                       String introduction) {
    public static MemberInfoUpdateResponse of(Member member) {
        return new MemberInfoUpdateResponse(member.getId(), member.getNickname(),
                                            member.getDetail().getProfile().address(),
                                            member.getDetail().getIntroduction());
    }
}
