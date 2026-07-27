package yong.splearn.adapter.webapi;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import yong.splearn.adapter.webapi.dto.MemberInfoUpdateResponse;
import yong.splearn.adapter.webapi.dto.MemberRegisterResponse;
import yong.splearn.application.member.provided.MemberRegister;
import yong.splearn.application.member.provided.MemberRegisterRequest;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberInfoUpdateRequest;
import yong.splearn.support.stereotype.WebApiAdapter;

@WebApiAdapter
@RestController
@RequiredArgsConstructor
public class MemberApi {
    private final MemberRegister memberRegister;

    @PostMapping("/api/members")
    public MemberRegisterResponse register(@RequestBody @Valid MemberRegisterRequest request) {
        Member member = memberRegister.register(request);

        return MemberRegisterResponse.of(member);
    }

    @PostMapping("/api/members/update/{memberId}")
    public MemberInfoUpdateResponse update(@RequestBody @Valid MemberInfoUpdateRequest request,
                                           @PathVariable Long memberId) {
        Member member = memberRegister.updateInfo(memberId, request);

        return MemberInfoUpdateResponse.of(member);
    }
}
