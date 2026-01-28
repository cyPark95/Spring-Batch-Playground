package pcy.study.playground.batch.detail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.ExecutionContext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SettleDetailReaderTest {

    private SettleDetailReader reader;

    private StepExecution mockStepExecution;
    private JobExecution mockJobExecution;
    private ExecutionContext executionContext;

    private ConcurrentMap<Key, Long> snapshots;

    @BeforeEach
    void setUp() {
        reader = new SettleDetailReader();
        mockStepExecution = mock(StepExecution.class);
        mockJobExecution = mock(JobExecution.class);
        executionContext = new ExecutionContext();

         // Mock 객체들의 연동 설정
         when(mockStepExecution.getJobExecution()).thenReturn(mockJobExecution);
         when(mockJobExecution.getExecutionContext()).thenReturn(executionContext);

         // 테스트 데이터 준비
         snapshots = new ConcurrentHashMap<>();
         snapshots.put(new Key(1L, 100L), 2L);
         snapshots.put(new Key(2L, 200L), 3L);
         snapshots.put(new Key(3L, 300L), 1L);

         // JobExecutionContext에 snapshots 데이터 삽입
         executionContext.put("snapshots", snapshots);

         // reader의 beforeStep 호출 (내부적으로 iterator 초기화)
         reader.beforeStep(mockStepExecution);
    }

    @DisplayName("read() 호출 시 snapshots 맵의 데이터를 KeyAndCount 객체로 올바르게 반환한다.")
    @Test
    void read_returnsKeyAndCountObjects() throws Exception {
        // when
        // then
        KeyAndCount item1 = reader.read();
        assertThat(item1).isNotNull();
        assertThat(snapshots.entrySet()).contains(Map.entry(item1.key(), item1.count()));

        KeyAndCount item2 = reader.read();
        assertThat(item2).isNotNull();
        assertThat(snapshots.entrySet()).contains(Map.entry(item2.key(), item2.count()));

        KeyAndCount item3 = reader.read();
        assertThat(item3).isNotNull();
        assertThat(snapshots.entrySet()).contains(Map.entry(item3.key(), item3.count()));

        KeyAndCount item4 = reader.read();
        assertThat(item4).isNull();
    }

    @DisplayName("snapshots 맵이 비어있을 경우 read() 호출 시 항상 null을 반환한다.")
    @Test
    void read_returnsNullWhenSnapshotsIsEmpty() throws Exception {
        // given
        snapshots.clear();
        reader.beforeStep(mockStepExecution);

        // when
        // then
        KeyAndCount item = reader.read();
        assertThat(item).isNull();
    }
}
