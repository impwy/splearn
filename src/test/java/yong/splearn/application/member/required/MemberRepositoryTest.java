package yong.splearn.application.member.required;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static yong.splearn.domain.member.MemberFixture.createMemberRegisterRequest;
import static yong.splearn.domain.member.MemberFixture.createPasswordEncoder;

import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberRegisterInfo;
import yong.splearn.domain.member.MemberStatus;

@DataJpaTest
@RequiredArgsConstructor
class MemberRepositoryTest {
    final MemberRepository memberRepository;
    final EntityManager entityManager;

    @Test
    void createMember() {
        Member member = Member.register(createMemberRegisterRequest().toInfo(), createPasswordEncoder());

        assertThat(member.getId()).isNull();

        memberRepository.save(member);

        assertThat(member.getId()).isNotNull();

        entityManager.flush();
        entityManager.clear();

        Member found = memberRepository.findById(member.getId()).orElseThrow();
        assertThat(found.getStatus()).isEqualTo(MemberStatus.PENDING);
        assertThat(found.getDetail().getRegisteredAt()).isNotNull();
    }

    @Test
    void duplicateEmailFail() {
        MemberRegisterInfo registerInfo = createMemberRegisterRequest().toInfo();
        Member member = Member.register(registerInfo, createPasswordEncoder());
        memberRepository.save(member);

        Member member2 = Member.register(registerInfo, createPasswordEncoder());
        assertThatThrownBy(() -> memberRepository.save(member2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}