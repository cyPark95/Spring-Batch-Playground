package pcy.study.playground.batch.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FakeEmailProvider implements EmailProvider {

    @Override
    public void send(String email, String title, String body) {
        log.info("Email[{}] 전송 완료! \n[{}] \n{}", email, title, body);
    }
}
