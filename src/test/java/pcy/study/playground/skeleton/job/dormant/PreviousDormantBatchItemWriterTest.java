package pcy.study.playground.skeleton.job.dormant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pcy.study.playground.skeleton.domain.customer.Customer;
import pcy.study.playground.skeleton.domain.email.EmailProvider;

import static org.mockito.Mockito.*;

class PreviousDormantBatchItemWriterTest {

    private PreviousDormantBatchItemWriter previousDormantBatchItemWriter;
    private EmailProvider emailProvider;

    @BeforeEach
    void setup() {
        this.emailProvider = mock(EmailProvider.class);
        this.previousDormantBatchItemWriter = new PreviousDormantBatchItemWriter(emailProvider);
    }

    @Test
    @DisplayName("1주일 뒤 휴면 계정 전환 예정자라면, 이메일을 전송해야 한다.")
    void should_SendEmail_When_CustomerIsDormantTargetBeforeWeek() {
        // given
        Customer customer = new Customer("pcy", "pcy@study.com");

        // when
        previousDormantBatchItemWriter.write(customer);

        // then
        verify(emailProvider, atLeastOnce()).send(anyString(), anyString(), anyString());
    }
}
