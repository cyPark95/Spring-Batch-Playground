package pcy.study.playground.batch.group;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.CompositeItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.SettleGroup;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SettleGroupStepConfiguration {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Step settleGroupStep(
            SettleGroupReader settleGroupReader,
            SettleGroupProcessor settleGroupProcessor,
            ItemWriter<List<SettleGroup>> settleGroupWriter
    ) {
        return new StepBuilder("settleGroupStep", jobRepository)
                .<Customer, List<SettleGroup>>chunk(100, transactionManager)
                .reader(settleGroupReader)
                .processor(settleGroupProcessor)
                .writer(settleGroupWriter)
                .build();
    }

    @Bean
    public ItemWriter<List<SettleGroup>> settleGroupWriter(
            SettleGroupDBWriter settleGroupDBWriter,
            SettleGroupMailWriter settleGroupMailWriter
    ) {
        return new CompositeItemWriter<>(
                settleGroupDBWriter,
                settleGroupMailWriter
        );
    }
}
