package org.example.CloudStorage;

import java.util.ArrayList;
import java.util.List;

public class User {
    String userId;
    long capacity;
    List<String> fileList;
    long totalFilesSize;

    public User(String userId, long capacity){
        this.userId = userId;
        this.capacity = capacity;
        this.fileList = new ArrayList<>();
    }

    public boolean overCapacity(){
        return totalFilesSize > capacity;
    }

    public void addToTotalCapacityCount(int fileSize){
        this.totalFilesSize += fileSize;
    }

}
