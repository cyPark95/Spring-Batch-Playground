package pcy.study.playground.application.dormant;

import org.springframework.stereotype.Component;
import pcy.study.playground.batch.ItemProcessor;
import pcy.study.playground.customer.Customer;

@Component
public class PreviousDormantBatchItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        if (customer.isDormantTargetBeforeWeek()) {
            return customer;
        }

        return null;
    }
}
