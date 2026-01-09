package pcy.study.playground.batch;

public interface ItemProcessor<I, O> {

    O process(I item);
}
