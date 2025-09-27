package org.example.CloudStorage;

public class File {
    String name;
    int size;
    String owner;

    public File(String name, int size, String user){
      this.name = name;
      this.size = size;
      this.owner = user;
    }

    public int getSize(){
      return this.size;
    }
}
