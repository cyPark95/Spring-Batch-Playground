package pcy.study.playground.batch.detail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreviousSettleDetailWriterTest {

    private PreviousSettleDetailWriter writer;

    private StepExecution mockStepExecution;
    private ExecutionContext executionContext;

    @BeforeEach
    void setUp() {
        writer = new PreviousSettleDetailWriter();
        mockStepExecution = mock(StepExecution.class);
        executionContext = new ExecutionContext();

        // Mock StepExecution이 ExecutionContext를 반환하도록 설정
        when(mockStepExecution.getExecutionContext()).thenReturn(executionContext);

        // writer의 beforeStep 호출 (내부적으로 stepExecution을 설정)
        writer.beforeStep(mockStepExecution);
    }

    @DisplayName("write 호출 시 Key 객체들의 카운트가 snapshots 맵에 올바르게 집계된다.")
    @Test
    void write_aggregatesKeyCountsCorrectly() throws Exception {
        // given
        ConcurrentMap<Key, Long> snapshots = (ConcurrentMap<Key, Long>) executionContext.get("snapshots");

        Key key1 = new Key(1L, 100L);
        Key key2 = new Key(2L, 200L);
        Key key3 = new Key(1L, 100L);
        Key key4 = new Key(3L, 300L);

        Chunk<Key> chunk1 = new Chunk<>(List.of(key1, key2));
        Chunk<Key> chunk2 = new Chunk<>(List.of(key3, key4));

        // when
        writer.write(chunk1);

        // then
        assertThat(snapshots).hasSize(2);
        assertThat(snapshots).containsEntry(key1, 1L);
        assertThat(snapshots).containsEntry(key2, 1L);

        // when
        writer.write(chunk2);

        // then
        assertThat(snapshots).hasSize(3);
        assertThat(snapshots).containsEntry(key1, 2L);
        assertThat(snapshots).containsEntry(key2, 1L);
        assertThat(snapshots).containsEntry(key4, 1L);
    }
}
