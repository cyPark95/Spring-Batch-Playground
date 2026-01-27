package pcy.study.playground.batch.support;

public interface EmailProvider {

    void send(String emailAddress, String title, String body);
}
