package yong.splearn.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EmailTest {
    @Test
    void equality() {
        var email1 = new Email("yong@gmail.com");
        var email2 = new Email("yong@gmail.com");

        assertThat(email1).isEqualTo(email2);
    }

}