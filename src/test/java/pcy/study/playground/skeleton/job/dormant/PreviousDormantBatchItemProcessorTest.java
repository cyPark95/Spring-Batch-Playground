package pcy.study.playground.skeleton.job.dormant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import pcy.study.playground.skeleton.domain.customer.Customer;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PreviousDormantBatchItemProcessorTest {

    private PreviousDormantBatchItemProcessor previousDormantBatchItemProcessor;

    @BeforeEach
    void setup() {
        previousDormantBatchItemProcessor = new PreviousDormantBatchItemProcessor();
    }

    @Test
    @DisplayName("로그인 날짜가 휴면 전환 1주일 전이면 Customer를 반환해야 한다.")
    void should_ReturnCustomer_When_LoginDateIsOneWeekBeforeDormant() {
        // given
        Customer customer = new Customer("pcy", "pcy@study.com");
        LocalDateTime loginAt = LocalDateTime.now().minusDays(Customer.DORMANT_THRESHOLD_DAYS - Customer.DORMANT_NOTIFICATION_DAYS);
        ReflectionTestUtils.setField(customer, "loginAt", loginAt);

        // when
        Customer result = previousDormantBatchItemProcessor.process(customer);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(customer);
    }

    @Test
    @DisplayName("로그인 날짜가 휴면 전환 1주일 전이 아니면 null을 반환해야 한다.")
    void should_ReturnNull_When_LoginDateIsNotOneWeekBeforeDormant() {
        // given
        Customer customer = new Customer("pcy", "pcy@study.com");

        // when
        Customer result = previousDormantBatchItemProcessor.process(customer);

        // then
        assertThat(result).isNull();
    }
}
