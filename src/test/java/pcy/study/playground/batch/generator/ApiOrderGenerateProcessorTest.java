package pcy.study.playground.batch.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import pcy.study.playground.domain.ApiOrder;
import pcy.study.playground.domain.ServicePolicy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static java.util.stream.LongStream.range;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class ApiOrderGenerateProcessorTest {

    private ApiOrderGenerateProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new ApiOrderGenerateProcessor();
    }

    @DisplayName("랜덤 ApiOrder가 정의된 규칙에 맞게 생성되는지 반복적으로 검증한다.")
    @RepeatedTest(100)
    void process_generatesValidRandomApiOrder() throws Exception {
        // when
        ApiOrder result = processor.process(true);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();

        List<Long> customerIds = range(0, 20).boxed().toList();
        assertThat(result.getCustomerId()).isIn(customerIds);

        assertThat(Arrays.stream(ServicePolicy.values())
                .anyMatch(servicePolicy -> servicePolicy.getUrl().equals(result.getUrl())))
                .isTrue();

        assertThat(result.getState()).isIn(ApiOrder.State.SUCCESS, ApiOrder.State.FAIL);

        assertThat(result.getCreatedAt()).isNotNull();

        LocalDate createdAtDate = LocalDate.parse(result.getCreatedAt().substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd"));
        assertThat(createdAtDate).isEqualTo(LocalDate.now());

        assertThatCode(() -> DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse(result.getCreatedAt())).doesNotThrowAnyException();
    }
}
