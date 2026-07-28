package yong.splearn.application.course.provided;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import yong.splearn.domain.course.CourseUpdateInfo;

public record CourseInfoUpdateRequest(
        @NotBlank @Size(min = 2, max = 100) String title,
        @Size(max = 500) String description
) {
    public CourseUpdateInfo toInfo() {
        return new CourseUpdateInfo(title, description);
    }
}
