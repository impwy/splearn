package yong.splearn.application.member.provided;

import jakarta.validation.Valid;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberInfoUpdateRequest;

/**
 * 회원의 등록과 관련된 기능을 제공한다.
 */
public interface MemberRegister {
    Member register(@Valid MemberRegisterRequest registerRequest);

    Member activate(Long memberId);

    Member deactivate(Long memberId);

    Member updateInfo(Long memberId, @Valid MemberInfoUpdateRequest memberInfoUpdateRequest);
}
