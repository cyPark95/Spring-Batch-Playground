package pcy.study.skeleton.domain.email;

public interface EmailProvider {

    void send(String emailAddress, String title, String body);
}
