package observer;


public interface Subject<E> {
    void subscribe(Observer<E> observer);
    void unsubscribe(Observer<E> observer);
    void notifyObservers(TransactionEvent event);
}
