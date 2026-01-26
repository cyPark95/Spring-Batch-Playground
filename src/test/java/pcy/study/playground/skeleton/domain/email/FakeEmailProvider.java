package pcy.study.playground.skeleton.domain.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FakeEmailProvider implements EmailProvider {

    @Override
    public void send(String emailAddress, String title, String body) {
        log.info("send email to {} with title {} and body {}", emailAddress, title, body);
    }
}
