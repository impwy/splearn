package yong.splearn.application.member;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import yong.splearn.application.member.provided.LoginFailedException;
import yong.splearn.application.member.provided.MemberAuthenticator;
import yong.splearn.application.member.provided.MemberLoginRequest;
import yong.splearn.application.member.required.MemberRepository;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.PasswordEncoder;
import yong.splearn.domain.shared.Email;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class MemberAuthenticationService implements MemberAuthenticator {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Member login(MemberLoginRequest loginRequest) throws LoginFailedException {
        Member member = memberRepository.findByEmail(new Email(loginRequest.email()))
                                        .orElseThrow(LoginFailedException::new);

        if (!member.isActive()) {
            throw new LoginFailedException();
        }

        if (!member.verifyPassword(loginRequest.password(), passwordEncoder)) {
            throw new LoginFailedException();
        }

        return member;
    }
}
