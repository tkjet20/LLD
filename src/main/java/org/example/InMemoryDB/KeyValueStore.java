package org.example.InMemoryDB;

import java.util.List;

public interface KeyValueStore {

  default void set(int timestamp, String key, String field, int value) {
    throw new UnsupportedOperationException();
  }

  // Updates the field to newValue if current value equals expectedValue
  default boolean compareAndSet(int timestamp, String key, String field, int expectedValue, int newValue) {
    throw new UnsupportedOperationException();
  }

  // Deletes the field if current value equals expectedValue
  default boolean compareAndDelete(int timestamp, String key, String field, int expectedValue) {
    throw new UnsupportedOperationException();
  }

  // Returns the value for the field in the record of key, or null if missing
  default Integer get(int timestamp, String key, String field) {
    throw new UnsupportedOperationException();
  }

  List<String> scan(int timestamp, String key);

  List<String> scanByPrefix(int timestamp, String key, String prefix);

  void setWithTTL(int timestamp, String key, String field, int value, int ttl);

  boolean compareAndSetWithTTL(int timestamp, String key, String field,
      int expectedValue, int newValue, int ttl);

}
