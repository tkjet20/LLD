package org.example.InMemoryDB;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class KeyValueStoreImpl implements KeyValueStore{

  private final HashMap<String, HashMap<String, Record>> recordByKeyMap = new HashMap<>();

  public KeyValueStoreImpl(){}

  @Override
  public void set(int timestamp, String key, String field, int value) {
    recordByKeyMap.computeIfAbsent(key, k -> new HashMap<>()).put(field, new Record(field, value, timestamp, null));
  }

  @Override
  public boolean compareAndSet(int timestamp, String key, String field, int expectedValue, int newValue){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    if(recordMap != null){
      Record record = recordMap.get(field);
      if(record != null && record.value.equals(expectedValue)){
        recordMap.put(field, new Record(field, newValue, timestamp, null));
        return true;
      }
    }
    return false;
  }

  @Override
  public boolean compareAndDelete(int timestamp, String key, String field, int expectedValue){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    if(recordMap != null){
      Record record = recordMap.get(field);
      if(record != null && record.value.equals(expectedValue)){
        recordMap.remove(field);
        return true;
      }
    }
    return false;
  }

  @Override
  public Integer get(int timestamp, String key, String field){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    if(recordMap != null){
      Record record = recordMap.get(field);
      if(record != null) return record.value;
    }
    return null;
  }

  @Override
  public List<String> scan(int timestamp, String key){
    List<String> res = scanHelper(timestamp, key, null);
//    HashMap<String, Integer> record = recordMap.get(key);
//    List<String> list = new ArrayList<>();
//    if(record != null){
//      List<Map.Entry<String, Integer>> entryList = new ArrayList<>(record.entrySet());
//      entryList.sort((a,b) -> a.getKey().compareTo(b.getKey()));
//      for(Map.Entry<String, Integer> entry : entryList){
//        String val = entry.getKey() + "(" + entry.getValue() + ")";
//        list.add(val);
//      }
//    }
    return res;
  }

  @Override
  public List<String> scanByPrefix(int timestamp, String key, String prefix){
    List<String> res = scanHelper(timestamp, key, prefix);
//    HashMap<String, Integer> record = recordMap.get(key);
//    List<String> list = new ArrayList<>();
//
//    if(record != null){
//      List<Map.Entry<String, Integer>> entryList = new ArrayList<>(record.entrySet());
//      entryList.sort((a,b) -> a.getKey().compareTo(b.getKey()));
//
//      for(Map.Entry<String, Integer> entry : entryList){
//        if(entry.getKey().startsWith(prefix)){
//          String val = entry.getKey() + "(" + record.get(entry.getKey()) + ")";
//          list.add(val);
//        }
//      }
//    }
    return res;
  }

  private List<String> scanHelper(int timestamp, String key, String prefix){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    if(recordMap == null) return Collections.emptyList();

    List<String> list = recordMap.entrySet().stream()
        .filter(e -> prefix == null || e.getKey().startsWith(prefix))
        .filter(e -> e.getValue().expiryTime == null || timestamp < e.getValue().expiryTime)
        .sorted(Map.Entry.comparingByKey())
        .map(e -> e.getKey() + "(" + e.getValue().value + ")")
        .collect(Collectors.toList());

    return list;
  }

  public void setWithTTL(int timestamp, String key, String field, int value, int ttl){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    Integer expiryTime = timestamp + ttl;
    recordByKeyMap.computeIfAbsent(key, k -> new HashMap<>()).put(field, new Record(field, value, timestamp, expiryTime));
  }

  public boolean compareAndSetWithTTL(int timestamp, String key, String field, int expectedValue, int newValue, int ttl){
    HashMap<String, Record> recordMap = recordByKeyMap.get(key);
    if(recordMap != null){
      Record record = recordMap.get(field);
      if(record == null || (record.expiryTime != null && record.expiryTime < timestamp)) return false;
      if(record != null && record.value.equals(expectedValue)){
        Integer expiryTime = timestamp + ttl;
        recordMap.put(field, new Record(field, newValue, timestamp, expiryTime));
        return true;
      }
    }
    return false;
  }
}
