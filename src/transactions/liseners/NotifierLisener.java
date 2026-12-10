package transactions.liseners;

import notifier.EmailNotifierService;
import observer.Observer;
import observer.TransactionEvent;

public class NotifierLisener implements Observer<TransactionEvent> {

    EmailNotifierService notifier;

    public NotifierLisener(EmailNotifierService notifier){
        this.notifier = notifier;
    }
    @Override
    public void update(TransactionEvent event){
        IO.println("------------- SAMALALEJKUM HALABALABUM!!!!"+" - "+ event.type() + " - " + event.amount());
    }
}
