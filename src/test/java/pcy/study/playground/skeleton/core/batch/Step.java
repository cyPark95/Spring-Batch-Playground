package pcy.study.playground.skeleton.core.batch;

import lombok.Builder;
import pcy.study.playground.skeleton.core.tasklet.SimpleTasklet;
import pcy.study.playground.skeleton.core.tasklet.Tasklet;

public class Step {

    private final Tasklet taskLet;

    public Step(Tasklet taskLet) {
        this.taskLet = taskLet;
    }

    @Builder
    public Step(ItemReader<?> itemReader, ItemProcessor<?, ?> itemProcessor, ItemWriter<?> itemWriter) {
        this.taskLet = new SimpleTasklet(itemReader, itemProcessor, itemWriter);
    }

    public void execute() {
        taskLet.execute();
    }
}
