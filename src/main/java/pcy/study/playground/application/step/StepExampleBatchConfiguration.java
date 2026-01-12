package pcy.study.playground.application.step;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pcy.study.playground.batch.Job;
import pcy.study.playground.batch.Step;
import pcy.study.playground.batch.StepJobBuilder;
import pcy.study.playground.batch.TaskLet;

@Configuration
public class StepExampleBatchConfiguration {

    @Bean
    public Job stepExampleBatchJob(Step step1, Step step2, Step step3) {
        return new StepJobBuilder()
                .start(step1)
                .next(step2)
                .next(step3)
                .build();
    }

    @Bean
    public Step step1() {
        TaskLet taskLet = () -> System.out.println("Step1");
        return new Step(taskLet);
    }

    @Bean
    public Step step2() {
        TaskLet taskLet = () -> System.out.println("Step2");
        return new Step(taskLet);
    }

    @Bean
    public Step step3() {
        TaskLet taskLet = () -> System.out.println("Step3");
        return new Step(taskLet);
    }
}
