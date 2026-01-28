package pcy.study.playground.batch.group;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.batch.item.Chunk;
import org.springframework.test.util.ReflectionTestUtils;
import pcy.study.playground.batch.support.EmailProvider;
import pcy.study.playground.domain.ServicePolicy;
import pcy.study.playground.domain.SettleGroup;
import pcy.study.playground.domain.repository.CustomerRepository;
import pcy.study.playground.domain.repository.FakeCustomerRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SettleGroupMailWriterTest {

    private SettleGroupMailWriter writer;

    private CustomerRepository customerRepository;
    private EmailProvider mockEmailProvider;


    @BeforeEach
    void setUp() {
        customerRepository = new FakeCustomerRepository();
        mockEmailProvider = mock(EmailProvider.class);
        writer = new SettleGroupMailWriter(customerRepository, mockEmailProvider);
    }

    @DisplayName("SettleGroup 리스트를 받아 고객에게 정산 메일을 올바르게 발송한다.")
    @Test
    void write_sendsCorrectSettlementEmailToCustomer() throws Exception {
        // given
        long customerId = 0L;
        LocalDate today = LocalDate.now();
        SettleGroup group1 = new SettleGroup(customerId, ServicePolicy.A.getId(), 5L, 50L);
        ReflectionTestUtils.setField(group1, "createdAt", today.atStartOfDay());
        SettleGroup group2 = new SettleGroup(customerId, ServicePolicy.B.getId(), 3L, 30L);
        ReflectionTestUtils.setField(group2, "createdAt", today.atStartOfDay());
        List<SettleGroup> settleGroups = List.of(group1, group2);

        Chunk<List<SettleGroup>> chunk = new Chunk<>(Collections.singletonList(settleGroups));

        // when
        writer.write(chunk);

        // then
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        verify(mockEmailProvider, times(1)).send(emailCaptor.capture(), titleCaptor.capture(), messageCaptor.capture());

        assertThat(emailCaptor.getValue()).isEqualTo("A@company.com");
        assertThat(titleCaptor.getValue()).isEqualTo("유료 API 과금 안내");

        String message = messageCaptor.getValue();
        assertThat(message).contains("안녕하세요. A사 고객님.");
        assertThat(message).contains("총 8 건을 사용하셨으며, 80 원의 비용이 발생했습니다.");
        assertThat(message).contains("\"/service/a\" - 총 사용수 : 5, 총 비용 : 50");
        assertThat(message).contains("\"/service/b\" - 총 사용수 : 3, 총 비용 : 30");
    }
}
