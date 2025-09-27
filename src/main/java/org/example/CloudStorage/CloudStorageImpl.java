package org.example.CloudStorage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class CloudStorageImpl implements CloudStorage{

  final HashMap<String, File> cloudStorage = new HashMap<>();
  final HashMap<String, User> userMap = new HashMap<>();

  public CloudStorageImpl(){}

  @Override
  public boolean addFile(String name, int size){
    userMap.putIfAbsent("admin", new User("admin", Integer.MAX_VALUE));
    return cloudStorage.putIfAbsent(name, new File(name, size, "admin")) == null;
  }

  @Override
  public String getFileSize(String name){
    File file = cloudStorage.get(name);
    if(file == null) return "";
    return String.valueOf(file.size);
  }

  @Override
  public String deleteFile(String name){
    File file = cloudStorage.get(name);
    if(file == null) return "";
    String res = String.valueOf(file.size);
    User user = userMap.get(file.owner);
    if(user != null){
      user.fileList.remove(file.name);
      user.addToTotalCapacityCount(-file.size);
      cloudStorage.remove(name);
    }
    return res;
  }

  @Override
  public String getNLargest(String prefix, int n){
    List<File> fileList = new ArrayList<>(cloudStorage.values());

    String res = fileList.stream()
        .filter(e -> e.name.startsWith(prefix))
        .sorted((a,b) -> {
          Integer compareSize = Integer.compare(b.size, a.size);
          return compareSize != 0 ? compareSize : a.name.compareTo(b.name);
        })
        .limit(n)
        .map(e -> e.name + "(" + e.size + ")")
        .collect(Collectors.joining(","));

//    String val = fileList.stream()
//        .sorted(Comparator
//            .comparingInt(File::getSize).reversed()
//            .thenComparing(Comparator.comparing(e -> e.name)))
//        .limit(n)
//        .map(e -> e.name + "(" + e.size + ")")
//        .collect(Collectors.joining(","));
    return res;
  }

  public boolean addUser(String userId, long capacity){
    return userMap.putIfAbsent(userId, new User(userId, capacity)) == null;
  }

  public String addFileBy(String userId, String name, int size){
    User user = userMap.get(userId);
    if(user != null){
      if(user.totalFilesSize + size <= user.capacity){
        boolean isNewFile = cloudStorage.putIfAbsent(name, new File(name, size, userId)) == null;
        if(!isNewFile) return "";
        user.fileList.add(name);
        user.addToTotalCapacityCount(size);
        return String.valueOf(user.capacity - user.totalFilesSize);
      }
    }
    return "";
  }

  public String mergeUser(String userId1, String userId2){
    User user1 = userMap.get(userId1);
    User user2 = userMap.get(userId2);
    if(user1 == null || user2 == null || (user1.userId.equals(user2.userId)) || (user1.totalFilesSize + user2.totalFilesSize > user1.capacity)) return "";

    cloudStorage.values().forEach(file -> {
      if(file.owner.equals(userId2)) file.owner = userId1;
    });

    user1.fileList.addAll(user2.fileList);
    user1.totalFilesSize += user2.totalFilesSize;
    userMap.remove(user2.userId);

    return String.valueOf(user1.capacity - user1.totalFilesSize);
  }
}
