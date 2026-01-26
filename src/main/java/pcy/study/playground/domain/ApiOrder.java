package pcy.study.playground.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ApiOrder {

    private String id;
    private Long customerId;
    private String url;
    private State state;
    private String createdAt;

    public enum State {
        SUCCESS,
        FAIL,
        ;
    }

    public ApiOrder(String id, Long customerId, String url, State state, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.url = url;
        this.state = state;
        this.createdAt = createdAt;
    }
}
