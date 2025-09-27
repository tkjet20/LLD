package org.example.CloudStorage;

public interface CloudStorage {
  boolean addFile(String name, int size);

  String getFileSize(String name);

  String deleteFile(String name);

  String getNLargest(String prefix, int n);

  boolean addUser(String userId, long capacity);

  String addFileBy(String userId, String name, int size);

  String mergeUser(String userId1, String userId2);
}
