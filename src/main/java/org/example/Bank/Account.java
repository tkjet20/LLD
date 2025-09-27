package org.example.Bank;

public class Account {
    String accountId;
    int balance;
    int totalTransactionValue;

    Account(String accountId){
      this.accountId = accountId;
      this.balance = 0;
      this.totalTransactionValue = 0;
    }

    public int deposit(int amount){
      totalTransactionValue += amount;
      balance += amount;
      return balance;
    }

    public int withdraw(int amount){
      totalTransactionValue += amount;
      balance -= amount;
      return balance;
    }
}
