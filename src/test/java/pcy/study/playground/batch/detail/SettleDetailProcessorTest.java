package pcy.study.playground.batch.detail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepExecution;
import pcy.study.playground.domain.ServicePolicy;
import pcy.study.playground.domain.SettleDetail;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SettleDetailProcessorTest {

    private SettleDetailProcessor processor;

    private StepExecution mockStepExecution;
    private JobParameters mockJobParameters;

    @BeforeEach
    void setUp() {
        processor = new SettleDetailProcessor();
        mockStepExecution = mock(StepExecution.class);
        mockJobParameters = mock(JobParameters.class);

        // Mock StepExecution이 JobParameters를 반환하도록 설정
        when(mockStepExecution.getJobParameters()).thenReturn(mockJobParameters);

        // processor의 beforeStep 호출 (내부적으로 stepExecution을 설정)
        processor.beforeStep(mockStepExecution);
    }

    @DisplayName("KeyAndCount를 SettleDetail로 변환하고 금액을 정확히 계산한다.")
    @Test
    void process_convertsAndCalculatesCorrectly() throws Exception {
        // given
        Long customerId = 1L;
        Long serviceId = ServicePolicy.A.getId();
        Long count = 5L;
        String targetDate = "20240507";

        Key key = new Key(customerId, serviceId);
        KeyAndCount item = new KeyAndCount(key, count);

        when(mockJobParameters.getString("targetDate")).thenReturn(targetDate);

        // when
        SettleDetail result = processor.process(item);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getServiceId()).isEqualTo(serviceId);
        assertThat(result.getCount()).isEqualTo(count);
        assertThat(result.getFee()).isEqualTo(ServicePolicy.A.getFee() * count);
        assertThat(result.getTargetDate()).isEqualTo(LocalDate.parse(targetDate, DateTimeFormatter.ofPattern("yyyyMMdd")));
    }

    @DisplayName("다른 서비스 ID에 대해 SettleDetail을 올바르게 생성한다.")
    @Test
    void process_withDifferentServiceId() throws Exception {
        // given
        Long customerId = 2L;
        Long serviceId = ServicePolicy.D.getId();
        Long count = 3L;
        String targetDate = "20240508";

        Key key = new Key(customerId, serviceId);
        KeyAndCount item = new KeyAndCount(key, count);

        when(mockJobParameters.getString("targetDate")).thenReturn(targetDate);

        // when
        SettleDetail result = processor.process(item);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getServiceId()).isEqualTo(serviceId);
        assertThat(result.getCount()).isEqualTo(count);
        assertThat(result.getFee()).isEqualTo(ServicePolicy.D.getFee() * count);
        assertThat(result.getTargetDate()).isEqualTo(LocalDate.parse(targetDate, DateTimeFormatter.ofPattern("yyyyMMdd")));
    }
}
