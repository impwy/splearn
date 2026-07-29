package yong.splearn.domain.enrollment;

import static yong.splearn.domain.course.CourseFixture.createPublishCourse;
import static yong.splearn.domain.member.MemberFixture.createActiveMember;

import jakarta.annotation.Nullable;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.member.Member;

public class EnrollmentFixture {
    public static Enrollment createEnrollment(@Nullable Member member, @Nullable Course course) {
        return Enrollment.enroll(
                member == null ? createActiveMember() : member,
                course == null ? createPublishCourse() : course
        );
    }

    public static Enrollment createEnrollment() {
        return createEnrollment(null, null);
    }

}
