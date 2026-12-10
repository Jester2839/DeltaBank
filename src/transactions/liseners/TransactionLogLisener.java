package transactions.liseners;

import com.google.inject.Inject;
import notifier.ConsoleNotifierService;
import notifier.EmailNotifierService;
import observer.Observer;
import observer.TransactionEvent;

public class TransactionLogLisener implements Observer<TransactionEvent> {
    @Inject
    ConsoleNotifierService consoleNotifierService;
    @Override
    public void update(TransactionEvent event){
        IO.println("SAMALALEJKUM HALABALABUM!!!!"+" - "+ event.type() + " - " + event.amount());
    }
}
