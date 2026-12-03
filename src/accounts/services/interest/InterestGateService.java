package accounts.services.interest;

import accounts.BankAccount;
import accounts.SavingAccount;
import accounts.StudentAccount;
import accounts.services.BankAccountService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import transfer.DepositTransferService;

import java.util.ArrayList;
import java.util.List;

public class InterestGateService {

    @Inject
    private BankAccountService bankAccountService;
    @Inject
    private DepositTransferService depositTransferService;
    @Inject
    private CalculateInterestService calculateInterestService;


    public List<BankAccount> GetSavingAcc(){
        List<BankAccount> saveAccounts = new ArrayList<>();
        for (BankAccount bankAcc : bankAccountService.getBankAccounts()){
            if (bankAcc instanceof SavingAccount) {
                saveAccounts.add(bankAcc);
            }
        }
        return saveAccounts;
    }

    public void AddInterest(){
        for (BankAccount acc : this.GetSavingAcc()){
            depositTransferService.deposit(acc, calculateInterestService.calculateInterest(acc));
        }
    }
}
