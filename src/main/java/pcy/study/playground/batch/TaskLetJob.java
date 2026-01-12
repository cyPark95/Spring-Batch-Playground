package pcy.study.playground.batch;

import lombok.Builder;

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
