package pcy.study.playground.batch.detail;

import lombok.NonNull;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class PreviousSettleDetailWriter implements ItemWriter<Key>, StepExecutionListener {

    private StepExecution stepExecution;

    @Override
    public void write(@NonNull Chunk<? extends Key> chunk) throws Exception {
        ConcurrentMap<Key, Long> snapshots = (ConcurrentMap<Key, Long>) stepExecution.getExecutionContext().get("snapshots");
        chunk.forEach(it -> snapshots.compute(it, (key, value) -> (value == null) ? 1 : value + 1));
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;

        ConcurrentMap<Key, Long> snapshots = new ConcurrentHashMap<>();
        stepExecution.getExecutionContext().put("snapshots", snapshots);
    }
}
