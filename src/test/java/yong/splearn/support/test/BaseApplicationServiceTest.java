package yong.splearn.support.test;

import org.springframework.beans.factory.annotation.Autowired;

import yong.splearn.application.course.provided.CourseCreator;
import yong.splearn.application.instructor.provided.InstructorApplication;
import yong.splearn.application.member.provided.MemberRegister;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;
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

    @Autowired
    CourseCreator courseCreator;

    protected Member member;
    protected Instructor instructor;
    protected Course course;

    protected Instructor prepareInstructor() {
        prepareMember();

        this.instructor = instructorApplication.apply(InstructorFixture.createApplyRequest(member));
        this.instructor.approve();

        return this.instructor;
    }

    protected Member prepareMember() {
        this.member = memberRegister.register(MemberFixture.createMemberRegisterRequest());
        this.member.activate();

        return this.member;
    }

    protected Course prepareCourse() {
        prepareInstructor();

        this.course = courseCreator.create(CourseFixture.createCourseCreateRequest(instructor.getId(), null));
        this.course.updateInfo(CourseFixture.createCourseInfoUpdateRequest(null, null).toInfo());

        return this.course;
    }
}
