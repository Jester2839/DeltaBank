import accounts.BankAccount;
import accounts.serialization.BankAccountGsonSerializer;
import accounts.serialization.BankAccountSerializer;
import accounts.services.BankAccountService;
import accounts.services.CurrencyConverterService;
import accounts.services.IBankAccountService;
import accounts.services.interest.InterestGateService;
import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import com.google.inject.Inject;
import di.Container;
import di.ContainerFactory;
import notifier.ConsoleNotifierService;
import notifier.EmailNotifierService;
import notifier.NotifierService;
import observer.TransactionEvent;
import observer.TransferService;
import person.AccountOwner;
import person.services.AccountOwnerService;
import transactions.liseners.LargeTransactionLisener;
import transactions.liseners.NotifierLisener;
import transactions.liseners.TransactionLogLisener;
import transfer.DepositTransferService;
import transfer.TransferLoggerService;
import transfer.TransferTransferService;
import transfer.WithdrawTransferService;

import java.time.Duration;

public class App {

    @Inject private AccountOwnerService accountOwnerService;
    @Inject private NotifierService notifierService;
    @Inject private CurrencyConverterService currencyConverterService;
    @Inject private BankAccountService bankAccountService;
    @Inject private ConsoleNotifierService consoleNotifierService;
    @Inject private EmailNotifierService emailNotifierService;
    @Inject private BankAccountGsonSerializer bankAccountGsonSerializer;
    @Inject private DepositTransferService depositTransferService;
    @Inject private WithdrawTransferService withdrawTransferService;
    @Inject private  TransferTransferService transferTransferService;
    @Inject private TransferLoggerService transferLoggerService;
    @Inject private InterestGateService interestGateService;
    @Inject private TransferService transferService;
    @Inject private TransactionLogLisener transactionLogLisener;



    public void run(){
        // vytvorim container
        ContainerFactory containerFactory = new ContainerFactory();
        Container container = containerFactory.createContainer();



        AccountOwner accountOwner = this.accountOwnerService.createAccountOwner("Petr", "Banan");


        CurrencyConverterService currencyConverterService = this.currencyConverterService;


        IBankAccountService bankAccountService = this.bankAccountService;
//        IBankAccountService bankAccouontWithLoggerService = this.bankAccountWithLoggerService;
//        IBankAccountService bankAccouontWithLoggerWithTimeService = this.bankAccountWithLoggerWithTimeService;
//        IBankAccountService bankAccouontWithLoggerAndWithTimeService = container.bankAccountWithLoggerAndWithTimeService;

        IO.println("Original");
        BankAccount businessAccount = bankAccountService.createBussinesBankAccount(accountOwner, 10000, "CZK");
        IO.println("Ni nenapíše");
        IO.println("==========");
        IO.println("LOGGER");
        BankAccount currentAccount = bankAccountService.createCurrentBankAccount(accountOwner, 1000, "EUR");
        IO.println("==========");
        IO.println("TIME");
        BankAccount savingAccount = bankAccountService.createSavingBankAccount(accountOwner, 1000, "USD");
        IO.println("==========");
        IO.println("ALL");
        BankAccount studenAccount = bankAccountService.createStudentBankAccount(accountOwner, 1000, "DELTA", "EUR");
        IO.println("==========");

        // Zbytek Aplikace
        BankAccountSerializer bankAccountGsonSerializer = this.bankAccountGsonSerializer;

        String bankAccountGson = bankAccountGsonSerializer.serializeAll(bankAccountService.getBankAccounts());


        IO.println("");
        IO.println(bankAccountGson);


        IO.println();

        // jedna instance loggeru sdilena vsemi transferr sluzbami, aby historie byla kompletni
        TransferLoggerService transferLoggerService = this.transferLoggerService;

//        DepositTransferService depositTransferService = this.depositTransferService;
//        WithdrawTransferService withdrawTransferService = this.withdrawTransferService;
//        TransferTransferService transferTransferService = this.transferTransferService;

        // cely vystup jde pres notifier - staci vymenit implementaci a vystup vypada jinak
        NotifierService consoleNotifierService = this.consoleNotifierService;
        NotifierService emailNotifierService = this.emailNotifierService;

        //////////////////////////////////////////////////////////////////////////////////////

        TransferService transferService = this.transferService;
        TransactionLogLisener transactionLogLisener = this.transactionLogLisener;

        transferService.subscribe(transactionLogLisener);
        transferService.subscribe(new NotifierLisener(this.emailNotifierService));
        transferService.subscribe(new LargeTransactionLisener(250));

        //////////////////////////////////////////////////////////////////////////////////////

        consoleNotifierService.notify("--- Prevod 100 z business account (poplatek 0.3%) ---");
        printBalance("business pred", businessAccount, "GBP", currencyConverterService, consoleNotifierService);
        printBalance("current pred", currentAccount, "GBP", currencyConverterService, consoleNotifierService);
        transferService.transferToAccount(businessAccount, currentAccount, 100);
        printBalance("business po", businessAccount, "GBP", currencyConverterService, consoleNotifierService);
        printBalance("current po", currentAccount, "GBP", currencyConverterService, consoleNotifierService);
        emailNotifierService.notify("Prevod 100 z business account na current account probehl");

        IO.println();

        consoleNotifierService.notify("--- Prevod 200 ze student account (bez poplatku) ---");
        transferService.transferToAccount(studenAccount, savingAccount, 200);
        printBalance("student po", studenAccount, "GBP", currencyConverterService, consoleNotifierService);
        printBalance("saving po", savingAccount, "GBP", currencyConverterService, consoleNotifierService);

        IO.println();

        consoleNotifierService.notify("--- Neplatny vstup (prevod na stejny ucet) ---");
        try {
            transferService.transferToAccount(currentAccount, currentAccount, 50);
        } catch (IllegalArgumentException e) {
            emailNotifierService.notify("CHYBA: " + e.getMessage());
        }

        IO.println();

        consoleNotifierService.notify("--- Vklad 500 na current account ---");
        printBalance("current pred vkladem", currentAccount, "GBP", currencyConverterService, consoleNotifierService);
        transferService.addToBalance(currentAccount, 500);
        printBalance("current po vkladu", currentAccount, "GBP", currencyConverterService, consoleNotifierService);

        IO.println();

        consoleNotifierService.notify("--- Vyber 100 z current account ---");
        printBalance("current pred vyberem", studenAccount, "GBP", currencyConverterService, consoleNotifierService);
        transferService.withdraw(studenAccount, 100);
        printBalance("current po vyberu", studenAccount, "GBP", currencyConverterService, consoleNotifierService);

        IO.println();

        // historie transakci ulozena v TransferLoggerService
        transferLoggerService.printAllTransactions();

        IO.println();
        transferLoggerService.printTransactionsByAccount(currentAccount.getAccountNumber());


//        while (true){
//            interestGateService.AddInterest();
//
//            try {
//                Thread.sleep(60_000);
//            } catch (InterruptedException e){
//                Thread.currentThread().interrupt();
//                break;
//            }
//
//            notifierService.notify("Úrok přidán...");
//            printBalance("Výpis z účtu: " + savingAccount.getAccountNumber(), savingAccount, "GBP", currencyConverterService, notifierService);
//        }

        // whisp
        Scheduler scheduler = new Scheduler();
        scheduler.schedule("pripisovani_uroku", () -> {
            interestGateService.AddInterest();
            notifierService.notify("Úrok přidán...");
            printBalance("Výpis z účtu: " + savingAccount.getAccountNumber(), savingAccount, "GBP", currencyConverterService, notifierService);
        }, Schedules.fixedDelaySchedule(Duration.ofSeconds(60)));

    }

    private static void printBalance(String label, BankAccount bankAccount, String targetCurrency, CurrencyConverterService converter, NotifierService notifierService){
        double originalBalance = bankAccount.getBalance();
        String accountCurrency = bankAccount.getCurrency();
        double convertedBalance = converter.convert(originalBalance, accountCurrency, targetCurrency);

        notifierService.notify(String.format("%s: %.2f %s (přepočet: %.2f %s)", label, originalBalance, accountCurrency, convertedBalance, targetCurrency));
    }
}

