package pcy.study.playground.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter
@ToString
public class Customer {

    public static final int YEAR_IN_DAYS = 365;
    public static final int WEEK_IN_DAYS = 7;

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

    public boolean isDormant() {
        return LocalDate.now().minusDays(YEAR_IN_DAYS).isAfter(this.loginAt.toLocalDate());
    }

    public boolean isDormantTargetBeforeWeek() {
        return LocalDate.now()
                .minusDays(YEAR_IN_DAYS)
                .plusDays(WEEK_IN_DAYS)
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
