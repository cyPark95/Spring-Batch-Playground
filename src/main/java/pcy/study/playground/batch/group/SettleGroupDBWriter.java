package pcy.study.playground.batch.group;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import pcy.study.playground.domain.SettleGroup;
import pcy.study.playground.domain.repository.SettleGroupRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SettleGroupDBWriter implements ItemWriter<List<SettleGroup>> {

    private final SettleGroupRepository settleGroupRepository;

    @Override
    public void write(@NonNull Chunk<? extends List<SettleGroup>> chunk) throws Exception {
        List<SettleGroup> settleGroups = new ArrayList<>();
        chunk.forEach(settleGroups::addAll);
        settleGroupRepository.saveAll(settleGroups);
    }
}
