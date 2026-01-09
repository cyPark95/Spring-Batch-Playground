package pcy.study.playground.batch;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Job {

    private final TaskLet taskLet;
    private final JobExecutionListener jobExecutionListener;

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
