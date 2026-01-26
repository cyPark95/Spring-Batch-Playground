package pcy.study.playground.skeleton.core.tasklet;

import lombok.Builder;
import pcy.study.playground.skeleton.core.batch.*;

public class TaskLetJob extends AbstractJob {

    private final Tasklet taskLet;

    public TaskLetJob(Tasklet taskLet, JobExecutionListener jobExecutionListener) {
        super(jobExecutionListener);
        this.taskLet = taskLet;
    }

    @Builder
    public TaskLetJob(ItemReader<?> itemReader, ItemProcessor<?, ?> itemProcessor, ItemWriter<?> itemWriter, JobExecutionListener jobExecutionListener) {
        super(jobExecutionListener);
        this.taskLet = new SimpleTasklet(itemReader, itemProcessor, itemWriter);
    }

    @Override
    public void doExecute() {
        taskLet.execute();
    }
}
