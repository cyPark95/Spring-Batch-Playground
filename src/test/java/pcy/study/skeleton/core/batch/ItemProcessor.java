package pcy.study.skeleton.core.batch;

public interface ItemProcessor<I, O> {

    O process(I item);
}
