package it.arcana.sakura.chibi;
public class LunaTest {
  public static void main(String[] args){
    if(!Luna.matches("org.chromium.webapk.a3f8730c36ff65b23_v2","Luna")
      ||!Luna.matches("org.chromium.webapk.example","Amazon Luna")
      ||Luna.matches("org.chromium.webapk.example","Amazon Shopping")
      ||Luna.matches("com.example","Amazon Luna"))throw new AssertionError();
    System.out.println("OK Luna WebAPK");
  }
}
