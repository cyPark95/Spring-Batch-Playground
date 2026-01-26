package pcy.study.playground.skeleton.core.tasklet;

import lombok.RequiredArgsConstructor;
import pcy.study.playground.skeleton.core.batch.ItemProcessor;
import pcy.study.playground.skeleton.core.batch.ItemReader;
import pcy.study.playground.skeleton.core.batch.ItemWriter;

@RequiredArgsConstructor
public class SimpleTasklet<I, O> implements Tasklet {

    private final ItemReader<I> itemReader;
    private final ItemProcessor<I, O> itemProcessor;
    private final ItemWriter<O> itemWriter;

    @Override
    public void execute() {

        while (true) {
            I read = itemReader.read();
            if (read == null) {
                break;
            }

            O process = itemProcessor.process(read);
            if (process == null) {
                continue;
            }

            itemWriter.write(process);
        }
    }
}
