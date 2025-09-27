package org.example.InMemoryDB;

import java.util.HashMap;

public class Record {

  String field;
  Integer value;
  Integer timestamp;
  Integer expiryTime;


  public Record(String field, Integer value, int timestamp, Integer expiryTime){
    this.field = field;
    this.value = value;
    this.timestamp = timestamp;
    this.expiryTime = expiryTime;
  }

}
