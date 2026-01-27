package pcy.study.playground.batch.group;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.repository.CustomerRepository;

import java.util.Collections;
import java.util.Iterator;

@Component
@RequiredArgsConstructor
public class SettleGroupReader implements ItemReader<Customer> {

    private final CustomerRepository customerRepository;

    private Iterator<Customer> iterator = Collections.emptyIterator();
    private int pageNo = 0;

    @Nullable
    @Override
    public Customer read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        if (iterator.hasNext()) {
            return iterator.next();
        }

        iterator = customerRepository.findAll(PageRequest.of(pageNo++, 10)).iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        return iterator.next();
    }
}
