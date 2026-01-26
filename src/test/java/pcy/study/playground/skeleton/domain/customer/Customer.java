package pcy.study.playground.skeleton.domain.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString
public class Customer {

    public static final int DORMANT_THRESHOLD_DAYS = 365;
    public static final int DORMANT_NOTIFICATION_DAYS = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    private LocalDateTime createAt;

    private LocalDateTime loginAt;

    private Status status;

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
        this.createAt = LocalDateTime.now();
        this.loginAt = LocalDateTime.now();
        this.status = Status.NORMAL;
    }

    public boolean isDormant(LocalDate referenceDate) {
        return referenceDate
                .minusDays(DORMANT_THRESHOLD_DAYS)
                .isAfter(this.loginAt.toLocalDate());
    }

    public boolean isComingDormantInAWeek(LocalDate referenceDate) {
        return referenceDate
                .minusDays(DORMANT_THRESHOLD_DAYS)
                .plusDays(DORMANT_NOTIFICATION_DAYS)
                .isEqual(this.loginAt.toLocalDate());
    }

    public void changeDormant() {
        this.status = Status.DORMANT;
    }

    public enum Status {
        NORMAL,
        DORMANT,
        ;
    }
}

