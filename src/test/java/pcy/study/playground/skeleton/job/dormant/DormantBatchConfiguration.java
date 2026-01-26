package pcy.study.playground.skeleton.job.dormant;

import org.springframework.context.annotation.Bean;
import pcy.study.playground.skeleton.core.batch.*;
import pcy.study.playground.skeleton.core.batch.builder.StepJobBuilder;
import pcy.study.playground.skeleton.domain.customer.Customer;
import pcy.study.playground.skeleton.domain.customer.CustomerRepository;
import pcy.study.playground.skeleton.domain.email.EmailProvider;
import pcy.study.playground.skeleton.domain.email.FakeEmailProvider;

public class DormantBatchConfiguration {

    @Bean
    public Job job(
            Step previousStep,
            Step step,
            JobExecutionListener jobExecutionListener
    ) {
        return new StepJobBuilder()
                .start(previousStep)
                .next(step)
                .listener(jobExecutionListener)
                .build();
    }

    @Bean
    public Step step(
            ItemReader<Customer> itemReader,
            ItemProcessor<Customer, Customer> itemProcessor,
            ItemWriter<Customer> itemWriter
    ) {
        return Step.builder()
                .itemReader(itemReader)
                .itemProcessor(itemProcessor)
                .itemWriter(itemWriter)
                .build();
    }

    @Bean
    public Step previousStep(
            ItemReader<Customer> itemReader,
            ItemProcessor<Customer, Customer> previousItemProcessor,
            ItemWriter<Customer> previousItemWriter
    ) {
        return Step.builder()
                .itemReader(itemReader)
                .itemProcessor(previousItemProcessor)
                .itemWriter(previousItemWriter)
                .build();
    }

    @Bean
    public JobExecutionListener jobExecutionListener(EmailProvider emailProvider) {
        return new DormantBatchJobExecutionListener(emailProvider);
    }

    @Bean
    public ItemReader<Customer> itemReader(CustomerRepository customerRepository) {
        return new AllCustomerItemReader(customerRepository);
    }

    @Bean
    public ItemProcessor<Customer, Customer> itemProcessor() {
        return new DormantBatchItemProcessor();
    }

    @Bean
    public ItemWriter<Customer> itemWriter(CustomerRepository customerRepository, EmailProvider emailProvider) {
        return new DormantBatchItemWriter(customerRepository, emailProvider);
    }

    @Bean
    public ItemProcessor<Customer, Customer> previousItemProcessor() {
        return new PreviousDormantBatchItemProcessor();
    }

    @Bean
    public ItemWriter<Customer> previousItemWriter(EmailProvider emailProvider) {
        return new PreviousDormantBatchItemWriter(emailProvider);
    }

    @Bean
    public EmailProvider emailProvider() {
        return new FakeEmailProvider();
    }
}
