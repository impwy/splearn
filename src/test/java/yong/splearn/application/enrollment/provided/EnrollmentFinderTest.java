package yong.splearn.application.enrollment.provided;

import org.springframework.beans.factory.annotation.Autowired;

import lombok.RequiredArgsConstructor;
import yong.splearn.support.stereotype.ApplicationServiceTest;
import yong.splearn.support.test.BaseRepositoryTest;

@ApplicationServiceTest
@RequiredArgsConstructor
class EnrollmentFinderTest extends BaseRepositoryTest {
    @Autowired
    EnrollmentFinder enrollmentFinder;


}