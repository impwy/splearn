package yong.splearn.application.member;

import lombok.RequiredArgsConstructor;
import yong.splearn.application.member.provided.MemberFinder;
import yong.splearn.application.member.required.MemberRepository;
import yong.splearn.domain.member.Member;
import yong.splearn.support.stereotype.ApplicationService;

@ApplicationService
@RequiredArgsConstructor
public class MemberQueryService implements MemberFinder {
    private final MemberRepository memberRepository;

    @Override
    public Member find(Long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(
                () -> new IllegalArgumentException("회원을 찾을 수 없습니다. id:" + memberId));

        return member;
    }
}
