package org.example.Bank;

import java.util.List;
import java.util.Optional;

public interface BankSystem {
  // Stage 1: basic account ops
  default Optional<Boolean> createAccount(int timestamp, String accountId) {
    return Optional.empty();
  }

  default Optional<Integer> deposit(int timestamp, int amount, String accountId) {
    return Optional.empty();
  }

  default Optional<String> transfer(int timestamp, String srcAccountId, String destAccountId, int amount) {
    return Optional.empty();
  }

  // Stage 2: ranking accounts
  default Optional<String[]> topActivity(int timestamp, int n) {
    return Optional.empty();
  }

  // Stage 3: scheduled payments
  default Optional<String> schedulePayment(int timestamp, String accountId, int amount, int delay) {
    return Optional.empty();
  }

  default boolean cancelPayment(int timestamp, String accountId, String paymentId) {
    return false;
  }
}
