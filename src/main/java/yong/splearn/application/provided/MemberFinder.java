package yong.splearn.application.provided;

import yong.splearn.domain.Member;

/**
 * 회원을 조회한다.
 */
public interface MemberFinder {
    Member find(Long memberId);
}
