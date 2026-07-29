package yong.splearn.support.test;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import yong.splearn.application.course.required.CourseRepository;
import yong.splearn.application.enrollment.required.EnrollmentRepository;
import yong.splearn.application.instructor.required.InstructorRepository;
import yong.splearn.application.member.required.MemberRepository;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.course.CourseFixture;
import yong.splearn.domain.enrollment.Enrollment;
import yong.splearn.domain.enrollment.EnrollmentFixture;
import yong.splearn.domain.instructor.Instructor;
import yong.splearn.domain.instructor.InstructorFixture;
import yong.splearn.domain.member.Member;
import yong.splearn.domain.member.MemberFixture;

@DataJpaTest
public class BaseRepositoryTest {
    @Autowired
    protected EntityManager entityManager;

    @Autowired
    protected EnrollmentRepository enrollmentRepository;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    InstructorRepository instructorRepository;

    @Autowired
    CourseRepository courseRepository;

    protected Member member;

    protected Instructor instructor;

    protected Course course;

    protected Enrollment enrollment;

    protected Course preparePublishedCourse() {
        prepareCourse(null, null);

        this.course.submitForReview();
        this.course.publish();

        return this.course;
    }

    protected Course prepareCourse() {
        return prepareCourse(null, null);
    }

    protected Course prepareCourse(@Nullable Instructor instructor, @Nullable String title) {
        if (instructor == null ) prepareActiveInstructor();

        this.course = courseRepository.save(CourseFixture.createCourse(
                instructor == null ? this.instructor : instructor, title));
        this.course.updateInfo(CourseFixture.createCourseInfoUpdateRequest(title, null).toInfo());

        return this.course;
    }

    protected Instructor prepareActiveInstructor() {
        this.member = prepareActiveMember();
        this.instructor = instructorRepository.save(InstructorFixture.createActiveInstructor(this.member));

        return this.instructor;
    }

    protected Instructor prepareActiveInstructor(Member member) {
        this.instructor = instructorRepository.save(InstructorFixture.createActiveInstructor(member));
        return this.instructor;
    }

    protected Member prepareActiveMember() {
        this.member = memberRepository.save(MemberFixture.createActiveMember());
        return this.member;
    }

    protected Enrollment prepareEnrollment(Member member, Course course) {
        this.enrollment = enrollmentRepository.save(EnrollmentFixture.createEnrollment(member, course));
        return this.enrollment;
    }

    protected Statistics prepareStatistics() {
        Statistics statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class)
                                             .getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        return statistics;
    }
}
