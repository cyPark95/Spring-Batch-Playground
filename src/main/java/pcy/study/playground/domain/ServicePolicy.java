package pcy.study.playground.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ServicePolicy {

    A(1L, "/service/a", 10),
    B(2L, "/service/b", 10),
    C(3L, "/service/c", 10),
    D(4L, "/service/d", 15),
    E(5L, "/service/e", 15),
    F(6L, "/service/f", 10),
    G(7L, "/service/g", 10),
    H(8L, "/service/h", 10),
    I(9L, "/service/i", 10),
    J(10L, "/service/j", 10),
    K(11L, "/service/k", 10),
    L(12L, "/service/l", 12),
    M(13L, "/service/m", 12),
    N(14L, "/service/n", 12),
    O(15L, "/service/o", 10),
    P(16L, "/service/p", 10),
    Q(17L, "/service/q", 10),
    R(18L, "/service/r", 10),
    S(19L, "/service/s", 10),
    T(20L, "/service/t", 10),
    U(21L, "/service/u", 10),
    V(22L, "/service/v", 10),
    W(23L, "/service/w", 19),
    X(24L, "/service/x", 19),
    Y(25L, "/service/y", 19),
    Z(26L, "/service/z", 19),
    ;

    private final Long id;
    private final String url;
    private final Integer fee;

    public static ServicePolicy findByUrl(String url) {
        return Arrays.stream(values())
                .filter(it -> it.url.equals(url))
                .findFirst()
                .orElseThrow();
    }

    public static ServicePolicy findById(Long id) {
        return Arrays.stream(values())
                .filter(it -> it.id.equals(id))
                .findFirst()
                .orElseThrow();
    }
}
