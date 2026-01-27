package pcy.study.playground.batch.detail;

import lombok.NonNull;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.Nullable;
import pcy.study.playground.domain.ApiOrder;
import pcy.study.playground.domain.ServicePolicy;

public class PreviousSettleDetailProcessor implements ItemProcessor<ApiOrder, Key> {

    @Nullable
    @Override
    public Key process(@NonNull ApiOrder item) throws Exception {
        if(item.getState() == ApiOrder.State.FAIL) {
            return null;
        }

        ServicePolicy servicePolicy = ServicePolicy.findByUrl(item.getUrl());
        return new Key(item.getCustomerId(), servicePolicy.getId());
    }
}
