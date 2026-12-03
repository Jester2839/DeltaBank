package accounts;

import person.AccountOwner;

public class SavingAccount extends BankAccount{

    public SavingAccount(String uuid, AccountOwner accountOwner, String accountNumber, String currency) {
        super(uuid, accountOwner, accountNumber, currency);
    }

    public SavingAccount(String uuid, AccountOwner accountOwner, String accountNumber, double balance, String currency) {
        super(uuid, accountOwner, accountNumber, balance, currency);
    }
}
