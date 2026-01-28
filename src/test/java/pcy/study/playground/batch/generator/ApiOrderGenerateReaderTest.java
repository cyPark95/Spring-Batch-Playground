package pcy.study.playground.batch.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiOrderGenerateReaderTest {

    @DisplayName("totalCount만큼 true를 반환하고 그 이상 호출 시 null을 반환한다.")
    @Test
    void read_returnsTrueUpToTotalCountThenNull() throws Exception {
        // given
        ApiOrderGenerateReader reader = new ApiOrderGenerateReader("3");

        // when
        // then
        assertThat(reader.read()).isTrue();
        assertThat(reader.read()).isTrue();
        assertThat(reader.read()).isTrue();
        assertThat(reader.read()).isNull();
    }

    @DisplayName("totalCount가 0일 경우, 항상 null을 반환한다.")
    @Test
    void read_returnsNullWhenTotalCountIsZero() throws Exception {
        // given
        ApiOrderGenerateReader reader = new ApiOrderGenerateReader("0");

        // when
        // then
        assertThat(reader.read()).isNull();
        assertThat(reader.read()).isNull();
    }
}
