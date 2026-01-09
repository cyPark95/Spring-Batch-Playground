package pcy.study.playground.email;

public interface EmailProvider {

    void send(String emailAddress, String title, String body);
}
