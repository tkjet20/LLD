package org.example.Bank;

public class ScheduledPayment {
    String paymentId;
    int payAt;
    int amount;
    String accountId;
    boolean isCancelled;


    ScheduledPayment(String paymentId, int payAt, int amount, String accountId){
      this.paymentId = paymentId;
      this.payAt = payAt;
      this.amount = amount;
      this.accountId = accountId;
      this.isCancelled = false;
    }
}
