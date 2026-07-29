package yong.splearn.application.enrollment.required;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import lombok.RequiredArgsConstructor;
import yong.splearn.domain.course.Course;
import yong.splearn.domain.enrollment.Enrollment;
import yong.splearn.domain.member.Member;
import yong.splearn.support.test.BaseRepositoryTest;

@DataJpaTest
@RequiredArgsConstructor
class EnrollmentRepositoryTest extends BaseRepositoryTest {
    @Test
    void saveAndFindId() {
        Member member = prepareActiveMember();
        Course course = preparePublishedCourse();

        Enrollment enroll = Enrollment.enroll(member, course);

        enroll = enrollmentRepository.save(enroll);

        assertThat(enroll.getId()).isNotNull();

        entityManager.flush();
        entityManager.clear();

        Enrollment found = enrollmentRepository.findById(enroll.getId()).orElseThrow();

        assertThat(found).isEqualTo(enroll);
    }

    @Test
    void findByMemberId() {
        Member member1 = prepareActiveMember();
        Member member2 = prepareActiveMember();

        Enrollment enrollment1_1 = prepareEnrollment(member1, preparePublishedCourse());
        Enrollment enrollment1_2 = prepareEnrollment(member1, preparePublishedCourse());
        Enrollment enrollment2 = prepareEnrollment(member2, preparePublishedCourse());

        List<Enrollment> enrollments1 = enrollmentRepository.findByMemberId(member1.getId());
        assertThat(enrollments1).hasSize(2).containsExactly(enrollment1_1, enrollment1_2);

        List<Enrollment> enrollments2 = enrollmentRepository.findByMemberId(member2.getId());
        assertThat(enrollments2).hasSize(1).containsExactly(enrollment2);
    }

    @Test
    void findByMemberIdAndCourseId() {
        Member member1 = prepareActiveMember();
        Member member2 = prepareActiveMember();

        Course course1 = preparePublishedCourse();
        Course course2 = preparePublishedCourse();

        Enrollment enrollment1 = prepareEnrollment(member1, course1);
        Enrollment enrollment2 = prepareEnrollment(member2, course2);

        assertThat(enrollmentRepository.findByMemberIdAndCourseId(member1.getId(), course1.getId())
                                       .orElseThrow()).isEqualTo(enrollment1);

        assertThat(enrollmentRepository.findByMemberIdAndCourseId(member2.getId(), course2.getId())
                                       .orElseThrow()).isEqualTo(enrollment2);

        assertThat(enrollmentRepository.findByMemberIdAndCourseId(member1.getId(), course2.getId())
                                       .isPresent()).isFalse();
    }
}