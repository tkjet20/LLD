package org.example.Bank;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class BankImpl implements BankSystem{

  HashMap<String, Account> accounts = new HashMap<>();
  Map<Integer, List<ScheduledPayment>> scheduledPayments = new TreeMap<>();

  public BankImpl(){}

  @Override
  public Optional<Boolean> createAccount(int timestamp, String accountId) {
    processScheduledTransactions(timestamp);
    boolean created = !accounts.containsKey(accountId);
    accounts.computeIfAbsent(accountId, k -> new Account(accountId));
    return Optional.of(created);
  }

  @Override
  public Optional<Integer> deposit(int timestamp, int amount, String accountId) {
    processScheduledTransactions(timestamp);
    if(!accounts.containsKey(accountId)) return Optional.empty();
    Account account = accounts.get(accountId);
    int balance = account.deposit(amount);
    return Optional.of(balance);
  }

  @Override
  public Optional<String> transfer(int timestamp, String srcAccountId, String destAccountId, int amount) {
    processScheduledTransactions(timestamp);
    if(srcAccountId.equals(destAccountId) || !accounts.containsKey(srcAccountId) || !accounts.containsKey(destAccountId) || accounts.get(srcAccountId).balance < amount) return Optional.of("");

    Account srcAccount = accounts.get(srcAccountId);
    Account destAccount = accounts.get(destAccountId);

    srcAccount.withdraw(amount);
    destAccount.deposit(amount);

    return Optional.of(srcAccountId);
  }

  @Override
  public Optional<String[]> topActivity(int timestamp, int n) {
    processScheduledTransactions(timestamp);
    List<Map.Entry<String, Account>> list = new ArrayList<>(accounts.entrySet());
    list.sort((a,b) -> Integer.compare(b.getValue().totalTransactionValue, a.getValue().totalTransactionValue));

    int values = Math.min(n, list.size());

    String[] res = new String[values];

    for(int i=0; i<values; i++) {
      String key = list.get(i).getKey();
      String val = key + "(" + list.get(i).getValue().totalTransactionValue + ")";
      res[i] = val;
    }

    return Optional.of(res);
  }

  @Override
  public Optional<String> schedulePayment(int timestamp, String accountId, int amount, int delay){
    processScheduledTransactions(timestamp);
    String paymentId = "payment" + (scheduledPayments.size()+1);
    int payAt = timestamp + delay;

    ScheduledPayment scheduledPayment = new ScheduledPayment(paymentId, payAt, amount, accountId);
    scheduledPayments.computeIfAbsent(payAt, k -> new ArrayList<>()).add(scheduledPayment);

    return Optional.of(paymentId);
  }

  @Override
  public boolean cancelPayment(int timestamp, String accountId, String paymentId){
    processScheduledTransactions(timestamp);

    for(List<ScheduledPayment> scheduledPaymentList : scheduledPayments.values()){
      for(ScheduledPayment scheduledPayment : scheduledPaymentList){
        if(paymentId.equals(scheduledPayment.paymentId) && (scheduledPayment.accountId.equals(accountId))){
          scheduledPayment.isCancelled = true;
          return true;
        }
      }
    }
    return false;
  }

  private void processScheduledTransactions(int timestamp){
    Iterator<Map.Entry<Integer, List<ScheduledPayment>>> it = scheduledPayments.entrySet().iterator();

    while(it.hasNext()){
      Map.Entry<Integer, List<ScheduledPayment>> entry = it.next();
      if(timestamp < entry.getKey()) break;

      List<ScheduledPayment> pendingPaymentsList = new ArrayList<>();

      List<ScheduledPayment> scheduledPaymentList = entry.getValue();
      for(ScheduledPayment scheduledPayment : scheduledPaymentList){
        Account account = accounts.get(scheduledPayment.accountId);
        if(account == null || scheduledPayment.isCancelled || account.balance < scheduledPayment.amount) {
          pendingPaymentsList.add(scheduledPayment);
          continue;
        }

        account.withdraw(scheduledPayment.amount);

      }
      if(pendingPaymentsList.isEmpty()) it.remove();
      else entry.setValue(pendingPaymentsList);
    }
  }

}
