package pcy.study.playground.batch.support;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersInvalidException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DateFormatJobParametersValidatorTest {

    private DateFormatJobParametersValidator validator;

    private JobParameters mockJobParameters;

    @BeforeEach
    void setUp() {
        mockJobParameters = mock(JobParameters.class);
    }

    @DisplayName("모든 Job 파라미터가 유효한 날짜 형식일 때 예외를 발생시키지 않는다.")
    @Test
    void validate_validDateFormats_noExceptionThrown() {
        // given
        String[] names = {"targetDate"};
        validator = new DateFormatJobParametersValidator(names);

        when(mockJobParameters.getString("targetDate")).thenReturn("20240101");

        // when
        // then
        assertDoesNotThrow(() -> validator.validate(mockJobParameters));
    }

    @DisplayName("하나라도 유효하지 않은 날짜 형식의 Job 파라미터가 있을 때 예외를 발생시킨다.")
    @Test
    void validate_invalidDateFormat_exceptionThrown() {
        // given
        String[] names = {"targetDate"};
        validator = new DateFormatJobParametersValidator(names);

        when(mockJobParameters.getString("targetDate")).thenReturn("2024-01-01");

        // when
        // then
        assertThrows(JobParametersInvalidException.class, () -> validator.validate(mockJobParameters));
    }

    @DisplayName("검증 대상 Job 파라미터가 누락되었을 때 예외를 발생시킨다.")
    @Test
    void validate_missingJobParameter_exceptionThrown() {
        // given
        String[] names = {"targetDate"};
        validator = new DateFormatJobParametersValidator(names);

        // when
        // then
        assertThrows(JobParametersInvalidException.class, () -> validator.validate(mockJobParameters));
    }

    @DisplayName("여러 파라미터 중 일부가 잘못된 형식일 때 예외를 발생시킨다.")
    @Test
    void validate_someInvalidDateFormats_exceptionThrown() {
        // given
        String[] names = {"targetDate", "invalidDate"};
        validator = new DateFormatJobParametersValidator(names);

        when(mockJobParameters.getString("targetDate")).thenReturn("20240101");
        when(mockJobParameters.getString("invalidDate")).thenReturn("invalid");

        // when & then
        assertThrows(JobParametersInvalidException.class, () -> validator.validate(mockJobParameters));
    }
}
