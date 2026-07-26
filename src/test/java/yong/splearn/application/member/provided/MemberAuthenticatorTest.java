package yong.splearn.application.member.provided;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import jakarta.transaction.Transactional;
import yong.splearn.SplearnTestConfiguration;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;

@SpringBootTest
@Transactional
@Import(SplearnTestConfiguration.class)
class MemberAuthenticatorTest {
    @Autowired
    private MemberAuthenticator memberAuthenticator;

    @Autowired
    private MemberRegister memberRegister;

    @Test
    void login() {
        MemberRegisterRequest registerRequest = MemberFixture.createMemberRegisterRequest();
        Member member = memberRegister.register(registerRequest);
        member.activate();

        Member loggedInMember = memberAuthenticator.login(
                new MemberLoginRequest(registerRequest.email(), registerRequest.password()));

        assertThat(loggedInMember).isEqualTo(member);
    }

    @Test
    void loginFailedNotActive() {
        MemberRegisterRequest registerRequest = MemberFixture.createMemberRegisterRequest();
        memberRegister.register(registerRequest);

        assertThatThrownBy(() -> {
            memberAuthenticator.login(
                    new MemberLoginRequest(registerRequest.email(), registerRequest.password()));
        }).isInstanceOf(LoginFailedException.class);
    }

    @Test
    void loginFailedEmailNotExist() {
        MemberRegisterRequest registerRequest = MemberFixture.createMemberRegisterRequest();
        memberRegister.register(registerRequest).activate();

        assertThatThrownBy(() -> {
            memberAuthenticator.login(
                    new MemberLoginRequest("notexist@email.com", registerRequest.password()));
        }).isInstanceOf(LoginFailedException.class);
    }

    @Test
    void loginFailedWrongPassword() {
        MemberRegisterRequest registerRequest = MemberFixture.createMemberRegisterRequest();
        memberRegister.register(registerRequest).activate();

        assertThatThrownBy(() -> {
            memberAuthenticator.login(
                    new MemberLoginRequest(registerRequest.email(), "wrongpassword"));
        }).isInstanceOf(LoginFailedException.class);
    }
}