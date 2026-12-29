package it.arcana.sakura.chibi;

public class PackUpdateTest {
  public static void main(String[] args){
    if(PackUpdate.needed(20,0)||PackUpdate.needed(20,21)||PackUpdate.needed(20,20)
       ||!PackUpdate.needed(20,19)||PackUpdate.completed(15,15)||PackUpdate.completed(15,0)
       ||!PackUpdate.completed(15,22)||!PackUpdate.completed(0,22))throw new AssertionError();
    System.out.println("OK pack update, missing pack, retry and cancellation");
  }
}
