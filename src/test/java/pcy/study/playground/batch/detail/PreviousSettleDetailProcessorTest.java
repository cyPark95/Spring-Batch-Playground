package pcy.study.playground.batch.detail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pcy.study.playground.domain.ApiOrder;
import pcy.study.playground.domain.ServicePolicy;

import static org.assertj.core.api.Assertions.assertThat;

class PreviousSettleDetailProcessorTest {

    private PreviousSettleDetailProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new PreviousSettleDetailProcessor();
    }

    @DisplayName("성공 상태의 ApiOrder를 Key 객체로 변환한다.")
    @Test
    void process_success() throws Exception {
        // given
        ApiOrder successOrder = new ApiOrder("1", 100L, "/service/a", ApiOrder.State.SUCCESS, "2026-01-28 12:00:00");
        ServicePolicy expectedPolicy = ServicePolicy.findByUrl("/service/a");

        // when
        Key result = processor.process(successOrder);

        // then
        assertThat(result).isNotNull();
        assertThat(result.customerId()).isEqualTo(100L);
        assertThat(result.serviceId()).isEqualTo(expectedPolicy.getId());
    }

    @DisplayName("실패 상태의 ApiOrder는 null을 반환하여 필터링한다.")
    @Test
    void process_fail() throws Exception {
        // given
        ApiOrder failedOrder = new ApiOrder("-1", 0L, "/service/invalid", ApiOrder.State.FAIL, "2026-01-28 12:00:00");

        // when
        Key result = processor.process(failedOrder);

        // then
        assertThat(result).isNull();
    }
}
