package yong.splearn.support.test;

import org.springframework.beans.factory.annotation.Autowired;

import yong.splearn.application.instructor.provided.InstructorApplication;
import yong.splearn.application.member.provided.MemberRegister;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.domain.instructor.InstructorFixture;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;
import yong.splearn.support.stereotype.ApplicationServiceTest;

@ApplicationServiceTest
public class BaseApplicationServiceTest {
    @Autowired
    MemberRegister memberRegister;

    @Autowired
    InstructorApplication instructorApplication;

    protected Member member;
    protected Instructor instructor;

    protected Instructor prepareInstructor() {
        this.member = prepareMember();

        this.instructor = instructorApplication.apply(InstructorFixture.createApplyRequest(member));
        this.instructor.approve();

        return instructor;
    }

    protected Member prepareMember() {
        this.member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        this.member.activate();
        return this.member;
    }
}
