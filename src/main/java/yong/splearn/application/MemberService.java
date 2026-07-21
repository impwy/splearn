package yong.splearn.application;

import org.springframework.stereotype.Service;
import yong.splearn.application.provided.MemberRegister;
import yong.splearn.application.required.EmailSender;
import yong.splearn.application.required.MemberRepository;
import yong.splearn.domain.Member;
import yong.splearn.domain.MemberRegisterRequest;
import yong.splearn.domain.PasswordEncoder;

@Service
public class MemberService implements MemberRegister {
    private final MemberRepository memberRepository;
    private final EmailSender emailSender;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, EmailSender emailSender,
                         PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Member register(MemberRegisterRequest registerRequest) {
        // check

        Member member = Member.register(registerRequest, passwordEncoder);

        memberRepository.save(member);

        emailSender.send(member.getEmail(), "등록을 완료해주세요", "아래 링크를 클릭해서 등록을 완료해주세요");

        return member;
    }
}
