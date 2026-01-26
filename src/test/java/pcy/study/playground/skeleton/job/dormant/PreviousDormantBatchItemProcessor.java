package pcy.study.playground.skeleton.job.dormant;

import pcy.study.playground.skeleton.core.batch.ItemProcessor;
import pcy.study.playground.skeleton.domain.customer.Customer;

import java.time.LocalDate;

public class PreviousDormantBatchItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        if (customer.isComingDormantInAWeek(LocalDate.now())) {
            return customer;
        }

        return null;
    }
}
