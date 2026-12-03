package accounts.services.interest;

import accounts.BankAccount;
import accounts.SavingAccount;

public class CalculateInterestService {

    private static final float INTEREST_RATE = 0.05f;
    private static final float TAX_RATE = 0.05f;

    public double calculateInterest(BankAccount savingAccount){
        if (savingAccount == null){
            throw new IllegalArgumentException("Account cannot be null");
        }

        double interest = savingAccount.getBalance() * INTEREST_RATE;
        double tax = interest * TAX_RATE;

        return interest - tax;
    }

}
