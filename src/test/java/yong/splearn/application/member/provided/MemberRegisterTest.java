package yong.splearn.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import yong.splearn.SplearnTestConfiguration;
import yong.splearn.domain.member.DuplicatedEmailException;
import yong.splearn.domain.member.DuplicatedProfileException;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;
import yong.splearn.domain.member.MemberInfoUpdateRequest;
import yong.splearn.domain.member.MemberRegisterRequest;
import yong.splearn.domain.member.MemberStatus;

@SpringBootTest
@Transactional
@Import(SplearnTestConfiguration.class)
record MemberRegisterTest(MemberRegister memberRegister, EntityManager entityManager) {

    @Test
    void register() {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void duplicateEmailFail() {
        memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThatThrownBy(() -> memberRegister.register(MemberFixture.createMemberRegisterRequest()))
                .isInstanceOf(DuplicatedEmailException.class);
    }

    @Test
    void activate() {
        Member member = registerMember();

        member = memberRegister.activate(member.getId());

        entityManager.flush();

        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(member.getDetail().getActivatedAt()).isNotNull();
    }

    @Test
    void deactivate() {
        Member member = registerMember();

        member = memberRegister.activate(member.getId());

        entityManager.flush();
        entityManager.clear();

        member = memberRegister.deactivate(member.getId());

        assertThat(member.getStatus()).isEqualTo(MemberStatus.DEACTIVATED);
        assertThat(member.getDetail().getDeactivatedAt()).isNotNull();
    }


    @Test
    void updateInfo() {
        Member member = registerMember();

        memberRegister.activate(member.getId());
        entityManager.flush();
        entityManager.clear();

        member = memberRegister.updateInfo(member.getId(),
                                           new MemberInfoUpdateRequest("Yong5", "yong100", "자기소개"));

        assertThat(member.getDetail().getProfile().address()).isEqualTo("yong100");
    }

    @Test
    void updateInfoFail() {
        Member member = registerMember();
        memberRegister.activate(member.getId());
        memberRegister.updateInfo(member.getId(), new MemberInfoUpdateRequest("Yong5", "yong100", "자기소개"));

        Member member2 = registerMember("yong1@gmail.com");
        memberRegister.activate(member2.getId());
        entityManager.flush();
        entityManager.clear();

        // member2는 기존의 member와 같은 프로필 주소를 사용할 수 없다
        assertThatThrownBy(() -> {
            memberRegister.updateInfo(member2.getId(), new MemberInfoUpdateRequest("Yong6", "yong100", "소개"));
        }).isInstanceOf(DuplicatedProfileException.class);

        // 다른 프로필 주소로는 변경 가능
        memberRegister.updateInfo(member2.getId(), new MemberInfoUpdateRequest("Yong6", "yong101", "소개"));

        // 기존 프로필 주소 변경 가능
        memberRegister.updateInfo(member.getId(), new MemberInfoUpdateRequest("Yong6", "yong100", "소개"));

        // 프로필 주소 중복 허용하지 않음
        assertThatThrownBy(() -> {
            memberRegister.updateInfo(member.getId(), new MemberInfoUpdateRequest("Yong6", "yong101", "소개"));
        }).isInstanceOf(DuplicatedProfileException.class);

        // 프로필 주소를 제거하는 것 가능
        memberRegister.updateInfo(member.getId(), new MemberInfoUpdateRequest("Yong6", "", "소개"));
        memberRegister.updateInfo(member2.getId(), new MemberInfoUpdateRequest("Yong6", "", "소개"));
        entityManager.flush();
    }

    @Test
    void memberRegisterRequestFail() {
        checkValidation(new MemberRegisterRequest("yong@gmail.com", "yong", "longsecret"));
        checkValidation(new MemberRegisterRequest("yong@gmail.com", "yong--------------------", "longsecret"));
        checkValidation(new MemberRegisterRequest("yonggmail.com", "yong-----", "longsecret"));
    }

    private Member registerMember() {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        entityManager.flush();
        entityManager.clear();

        return member;
    }

    private Member registerMember(String email) {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest(email));
        entityManager.flush();
        entityManager.clear();

        return member;
    }

    private void checkValidation(MemberRegisterRequest invalid) {
        assertThatThrownBy(() -> memberRegister.register(invalid))
            .isInstanceOf(ConstraintViolationException.class);
    }
}
