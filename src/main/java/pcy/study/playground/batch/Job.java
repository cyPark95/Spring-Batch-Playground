package pcy.study.playground.batch;

import lombok.Builder;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Job {

    private final TaskLet taskLet;
    private final JobExecutionListener jobExecutionListener;

    @Builder
    public Job(ItemReader<?> itemReader, ItemProcessor<?, ?> itemProcessor, ItemWriter<?> itemWriter, JobExecutionListener jobExecutionListener) {
        this.taskLet = new SimpleTaskLet(itemReader, itemProcessor, itemWriter);
        this.jobExecutionListener = jobExecutionListener;
    }

    public JobExecution execute() {
        JobExecution jobExecution = new JobExecution();
        jobExecution.start();

        jobExecutionListener.beforeJob(jobExecution);

        try {
            taskLet.execute();
            jobExecution.complete();
        } catch (Exception e) {
            jobExecution.fail();
        }

        jobExecutionListener.afterJob(jobExecution);

        return jobExecution;
    }
}
