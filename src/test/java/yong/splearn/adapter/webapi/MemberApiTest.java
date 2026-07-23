package yong.splearn.adapter.webapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static yong.splearn.adapter.AssertThatUtils.equalsTo;
import static yong.splearn.adapter.AssertThatUtils.notNull;

import java.io.UnsupportedEncodingException;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;
import yong.splearn.adapter.webapi.dto.MemberInfoUpdateResponse;
import yong.splearn.adapter.webapi.dto.MemberRegisterResponse;
import yong.splearn.application.member.provided.MemberRegister;
import yong.splearn.application.member.required.MemberRepository;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;
import yong.splearn.domain.member.MemberInfoUpdateRequest;
import yong.splearn.application.member.provided.MemberRegisterRequest;
import yong.splearn.domain.member.MemberStatus;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@RequiredArgsConstructor
class MemberApiTest {
    final MockMvcTester mvcTester;
    final ObjectMapper objectMapper;
    final MemberRepository memberRepository;
    final MemberRegister memberRegister;

    @Test
    void register() throws UnsupportedEncodingException {
        MemberRegisterRequest request = MemberFixture.createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post().uri("/api/members").contentType(MediaType.APPLICATION_JSON)
                                        .content(requestJson).exchange();
        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.memberId", notNull())
                .hasPathSatisfying("$.email", equalsTo(request));

        MemberRegisterResponse response =
                objectMapper.readValue(result.getResponse().getContentAsString(), MemberRegisterResponse.class);

        Member member = memberRepository.findById(response.memberId()).orElseThrow();

        assertThat(member.getEmail().address()).isEqualTo(request.email());
        assertThat(member.getNickname()).isEqualTo(request.nickname());
        assertThat(member.getStatus()).isEqualTo(MemberStatus.PENDING);
    }

    @Test
    void duplicateEmail() {
        memberRegister.register(MemberFixture.createMemberRegisterRequest());

        MemberRegisterRequest request = MemberFixture.createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post().uri("/api/members").contentType(MediaType.APPLICATION_JSON)
                                        .content(requestJson).exchange();

        assertThat(result)
                .apply(print())
                .hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void updateInfo() throws UnsupportedEncodingException {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        memberRegister.activate(member.getId());

        MemberInfoUpdateRequest request = new MemberInfoUpdateRequest("yong1", "yong1", "introduction");
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post()
                                        .uri("/api/members/update/{memberId}", member.getId())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestJson)
                                        .exchange();
        assertThat(result)
                .apply(print())
                .hasStatusOk();

        MemberInfoUpdateResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(), MemberInfoUpdateResponse.class);

        assertThat(member.getNickname()).isEqualTo(response.nickname());
        assertThat(member.getDetail().getProfile().address()).isEqualTo(request.profileAddress());
    }


    @Test
    void updateInfoDuplicateProfileFail() {
        Member member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        memberRegister.activate(member.getId());

        Member member2 = memberRegister.register(MemberFixture.createMemberRegisterRequest("pwy@gmail.com"));
        memberRegister.activate(member2.getId());

        MemberInfoUpdateRequest memberInfoUpdateRequest =
                new MemberInfoUpdateRequest("yong1", "yong1", "introduction");
        memberRegister.updateInfo(member.getId(), memberInfoUpdateRequest);

        MemberInfoUpdateRequest request = memberInfoUpdateRequest;
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post()
                                        .uri("/api/members/update/{memberId}", member2.getId())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(requestJson)
                                        .exchange();
        assertThat(result)
                .apply(print())
                .hasStatus(HttpStatus.CONFLICT);
    }
}
