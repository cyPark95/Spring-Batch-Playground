package pcy.study.playground.skeleton.domain.email;

public interface EmailProvider {

    void send(String emailAddress, String title, String body);
}
