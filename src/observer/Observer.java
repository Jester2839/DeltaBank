package observer;

public interface Observer<E> {
    void update(TransactionEvent event);
}
