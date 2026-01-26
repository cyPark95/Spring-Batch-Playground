package pcy.study.playground.skeleton.core.batch;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class AbstractJob implements Job {

    private final JobExecutionListener jobExecutionListener;

    @Override
    public JobExecution execute() {
        JobExecution jobExecution = new JobExecution();
        jobExecution.start();

        jobExecutionListener.beforeJob(jobExecution);

        try {
            doExecute();
            jobExecution.complete();
        } catch (Exception e) {
            jobExecution.fail();
        }

        jobExecutionListener.afterJob(jobExecution);

        return jobExecution;
    }

    public abstract void doExecute();
}
