package yong.splearn.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import yong.splearn.application.member.MemberModifyService;
import yong.splearn.application.member.required.EmailSender;
import yong.splearn.application.member.required.MemberRepository;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;
import yong.splearn.domain.member.MemberStatus;
import yong.splearn.domain.member.Profile;
import yong.splearn.domain.shared.Email;

class MemberRegisterManualTest {
    @Test
    void registerTestStub() {
        MemberRegister memberRegister = new MemberModifyService(
                new MemberFinderStub(),
                new MemberRepositoryStub(),
                new EmailSenderStub(),
                MemberFixture.createPasswordEncoder()
        );

        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void registerTestMock() {
        EmailSenderMock emailSenderMock = new EmailSenderMock();

        MemberRegister memberRegister = new MemberModifyService(
                new MemberFinderStub(),
                new MemberRepositoryStub(),
                emailSenderMock,
                MemberFixture.createPasswordEncoder()
        );

        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);

        assertThat(emailSenderMock.getTos()).hasSize(1);
        assertThat(emailSenderMock.getTos().getFirst()).isEqualTo(member.getEmail());
    }

    @Test
    void registerTestMockito() {
        EmailSender emailSenderMock = Mockito.mock(EmailSender.class);

        MemberRegister memberRegister = new MemberModifyService(
                new MemberFinderStub(),
                new MemberRepositoryStub(),
                emailSenderMock,
                MemberFixture.createPasswordEncoder()
        );

        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        assertThat(member.getId()).isNotNull();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);

        Mockito.verify(emailSenderMock).send(Mockito.eq(member.getEmail()), any(), any());
    }

    @Test
    void activateStub() {
        MemberRegister memberRegister = new MemberModifyService(
                new MemberFinderStub(),
                new MemberRepositoryStub(),
                new EmailSenderStub(),
                MemberFixture.createPasswordEncoder()
        );

        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());

        member = memberRegister.activate(member.getId());

        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    @Test
    void activateMockito() {
        MemberFinder memberFinder = Mockito.mock(MemberFinder.class);
        MemberRepository memberRepository = Mockito.mock(MemberRepository.class);
        EmailSender emailSender = Mockito.mock(EmailSender.class);

        Member member = Member.register(MemberFixture.createMemberRegisterRequest().toInfo(),
                MemberFixture.createPasswordEncoder());

        ReflectionTestUtils.setField(member, "id", 1L);

        Mockito.when(memberFinder.find(member.getId()))
                .thenReturn(member);

        MemberRegister memberRegister = new MemberModifyService(
                memberFinder,
                memberRepository,
                emailSender,
                MemberFixture.createPasswordEncoder()
        );

        memberRegister.activate(member.getId());

        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    static class MemberFinderStub implements MemberFinder {
        @Override
        public Member find(Long memberId) {
            Member member = Member.register(MemberFixture.createMemberRegisterRequest().toInfo(),
                    MemberFixture.createPasswordEncoder());

            ReflectionTestUtils.setField(member, "id", memberId);

            return member;
        }
    }

    static class MemberRepositoryStub implements MemberRepository {
        @Override
        public Member save(Member member) {
            ReflectionTestUtils.setField(member, "id", 1L);
            return member;
        }

        @Override
        public Optional<Member> findByEmail(Email email) {
            return Optional.empty();
        }

        @Override
        public Optional<Member> findById(Long memberId) {
            return Optional.empty();
        }

        @Override
        public Optional<Member> findByProfile(Profile profile) {
            return Optional.empty();
        }
    }

    static class EmailSenderStub implements EmailSender {
        @Override
        public void send(Email email, String subject, String body) {
        }
    }

    static class EmailSenderMock implements EmailSender {
        List<Email> tos = new ArrayList<>();

        @Override
        public void send(Email email, String subject, String body) {
            tos.add(email);
        }

        public List<Email> getTos() {
            return this.tos;
        }
    }
}