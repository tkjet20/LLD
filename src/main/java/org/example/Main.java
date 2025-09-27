package org.example;

import java.util.Map;
import org.example.Bank.Account;
import org.example.Bank.BankImpl;
import org.example.Bank.BankSystem;

public class Main {

  public static void main(String[] args) {
    BankSystem bank = new BankImpl();
    bank.createAccount(1, "account1");
    bank.createAccount(2, "account2");

    bank.deposit(3, 500, "account1");

    bank.transfer(4, "account1", "account2", 100);

    bank.topActivity(5, 5);

  }
}