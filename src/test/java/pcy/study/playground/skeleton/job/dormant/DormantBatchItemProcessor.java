package pcy.study.playground.skeleton.job.dormant;

import pcy.study.playground.skeleton.core.batch.ItemProcessor;
import pcy.study.playground.skeleton.domain.customer.Customer;

import java.time.LocalDate;

public class DormantBatchItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        if (customer.isDormant(LocalDate.now())) {
            customer.changeDormant();
            return customer;
        }

        return null;
    }
}
