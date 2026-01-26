package pcy.study.playground.skeleton.core.batch;

public interface ItemProcessor<I, O> {

    O process(I item);
}
