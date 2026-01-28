package pcy.study.playground.batch.group;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepExecution;
import org.springframework.test.util.ReflectionTestUtils;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.SettleGroup;
import pcy.study.playground.domain.repository.SettleGroupRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SettleGroupProcessorTest {

    private SettleGroupProcessor processor;

    private JobParameters mockJobParameters;
    private StepExecution mockStepExecution;
    private SettleGroupRepository mockSettleGroupRepository;

    @BeforeEach
    void setUp() {
        mockSettleGroupRepository = mock(SettleGroupRepository.class);
        processor = new SettleGroupProcessor(mockSettleGroupRepository);
        mockStepExecution = mock(StepExecution.class);
        mockJobParameters = mock(JobParameters.class);

        // Mock StepExecution이 JobParameters를 반환하도록 설정
        when(mockStepExecution.getJobParameters()).thenReturn(mockJobParameters);

        // processor의 beforeStep 호출 (내부적으로 stepExecution을 설정)
        processor.beforeStep(mockStepExecution);
    }

    @DisplayName("고객 정보를 받아 해당 고객의 SettleGroup 리스트를 반환한다.")
    @Test
    void process_returnsSettleGroupListForCustomer() throws Exception {
        // given
        long customerId = 1L;
        Customer customer = new Customer(customerId, "customer", "customer@email.com");

        String targetDate = "20240507";
        when(mockJobParameters.getString("targetDate")).thenReturn(targetDate);

        LocalDate end = LocalDate.parse(targetDate, DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDate start = end.minusDays(6);

        SettleGroup settleGroup = new SettleGroup(customerId, 100L, 5L, 500L);
        ReflectionTestUtils.setField(settleGroup, "createdAt", start.atTime(12, 30));
        List<SettleGroup> settleGroups = Collections.singletonList(settleGroup);

        when(mockSettleGroupRepository.findGroupByCustomerIdAndServiceId(start, end, customerId)).thenReturn(settleGroups);

        // when
        List<SettleGroup> result = processor.process(customer);

        // then
        assertThat(result).isEqualTo(settleGroups);
    }
}
