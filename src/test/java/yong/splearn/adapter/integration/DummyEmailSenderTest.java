package yong.splearn.adapter.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.StdIo;
import org.junitpioneer.jupiter.StdOut;

import yong.splearn.domain.shared.Email;

class DummyEmailSenderTest {
    @Test
    @StdIo
    void dummyEmailSender(StdOut out) {
        DummyEmailSender dummyEmailSender = new DummyEmailSender();

        dummyEmailSender.send(new Email("yong@gmail.com"), "subject", "body");

        assertThat(out.capturedLines()[0]).isEqualTo("DummyEmail sender: Email[address=yong@gmail.com]");
    }
}