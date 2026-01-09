package pcy.study.playground.batch;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SimpleTaskLet<I, O> implements TaskLet {

    private final ItemReader<I> itemReader;
    private final ItemProcessor<I, O> itemProcessor;
    private final ItemWriter<O> itemWriter;

    @Override
    public void execute() {
        int pageNo = 0;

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
