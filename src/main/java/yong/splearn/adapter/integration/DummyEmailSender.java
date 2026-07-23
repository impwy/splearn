package yong.splearn.adapter.integration;

import org.springframework.stereotype.Component;
import yong.splearn.application.member.required.EmailSender;
import yong.splearn.domain.shared.Email;

@Component
public class DummyEmailSender implements EmailSender {
    @Override
    public void send(Email email, String subject, String body) {
        System.out.println("DummyEmail sender: " + email);
    }
}
