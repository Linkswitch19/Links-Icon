package it.arcana.sakura.chibi;
import java.io.*;
import java.net.URL;
public class ApkDownloadTest {
 public static void main(String[] args)throws Exception{
   if(!ApkDownload.allowed(new URL("https://release-assets.githubusercontent.com/a")))throw new AssertionError();
   for(String u:new String[]{"http://github.com/a","https://github.com.evil.org","https://evil@github.com","https://example.com"})
     if(ApkDownload.allowed(new URL(u)))throw new AssertionError();
   for(int[] c:new int[][]{{4,4,5,1},{4,-1,5,1},{3,4,5,0},{6,-1,5,0},{0,-1,5,0}}){
     ByteArrayOutputStream out=new ByteArrayOutputStream();
     try{ApkDownload.copy(new ByteArrayInputStream(new byte[c[0]]),out,c[1],c[2]);if(c[3]==0||out.size()!=c[0])throw new AssertionError();}
     catch(IOException ex){if(c[3]==1)throw ex;}
   }
   System.out.println("OK APK URLs and download bounds");
 }
}
