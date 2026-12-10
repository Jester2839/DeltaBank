package transactions.liseners;

import observer.Observer;
import observer.TransactionEvent;

public class LargeTransactionLisener implements Observer<TransactionEvent> {

    private double limit;

    public LargeTransactionLisener(double limit){
        this.limit = limit;
    }
    @Override
    public void update(TransactionEvent event){
        if (event.amount() > limit){
            IO.println("SAMALALEJKUM HALABALABUM!!!!"+" - "+ event.type() + " - " + event.amount() + " - " + limit);
        }
    }

}
