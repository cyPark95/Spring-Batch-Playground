package pcy.study.playground.application.dormant;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pcy.study.playground.batch.Job;
import pcy.study.playground.batch.Step;
import pcy.study.playground.batch.StepJobBuilder;

@Configuration
public class DormantBatchConfiguration {

    @Bean
    public Job dormantBatchJob(
            Step previousDormantBatchStep,
            Step dormantBatchStep,
            DormantBatchJobExecutionListener dormantBatchJobExecutionListener
    ) {
        return new StepJobBuilder()
                .start(previousDormantBatchStep)
                .next(dormantBatchStep)
                .listener(dormantBatchJobExecutionListener)
                .build();
    }

    @Bean
    public Step dormantBatchStep(
            AllCustomerItemReader dormantBatchItemReader,
            DormantBatchItemProcessor dormantBatchItemProcessor,
            DormantBatchItemWriter dormantBatchItemWriter
    ) {
        return Step.builder()
                .itemReader(dormantBatchItemReader)
                .itemProcessor(dormantBatchItemProcessor)
                .itemWriter(dormantBatchItemWriter)
                .build();
    }

    @Bean
    public Step previousDormantBatchStep(
            AllCustomerItemReader previousDormantBatchItemReader,
            PreviousDormantBatchItemProcessor previousDormantBatchItemProcessor,
            PreviousDormantBatchItemWriter previousDormantBatchItemWriter
    ) {
        return Step.builder()
                .itemReader(previousDormantBatchItemReader)
                .itemProcessor(previousDormantBatchItemProcessor)
                .itemWriter(previousDormantBatchItemWriter)
                .build();
    }
}
