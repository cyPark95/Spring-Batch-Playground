package pcy.study.playground.skeleton.core.batch.builder;

import pcy.study.playground.skeleton.core.batch.JobExecution;
import pcy.study.playground.skeleton.core.batch.JobExecutionListener;
import pcy.study.playground.skeleton.core.batch.Step;
import pcy.study.playground.skeleton.core.batch.StepJob;

import java.util.ArrayList;
import java.util.List;

public class StepJobBuilder {

    private final List<Step> steps = new ArrayList<>();
    private JobExecutionListener jobExecutionListener;

    public StepJobBuilder start(Step step) {
        if (steps.isEmpty()) {
            this.steps.add(step);
        } else {
            this.steps.set(0, step);
        }
        return this;
    }

    public StepJobBuilder next(Step step) {
        steps.add(step);
        return this;
    }

    public StepJobBuilder listener(JobExecutionListener jobExecutionListener) {
        this.jobExecutionListener = jobExecutionListener;
        return this;
    }

    public StepJob build() {
        if (this.jobExecutionListener == null) {
            this.jobExecutionListener = new JobExecutionListener() {

                @Override
                public void beforeJob(JobExecution jobExecution) {
                }

                @Override
                public void afterJob(JobExecution jobExecution) {
                }
            };
        }

        return new StepJob(steps, jobExecutionListener);
    }
}
