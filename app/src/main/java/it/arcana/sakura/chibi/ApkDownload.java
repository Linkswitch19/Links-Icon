package it.arcana.sakura.chibi;
import java.io.*;
import java.net.*;
final class ApkDownload {
  static boolean allowed(URL u){
    String h=u.getHost();
    return "https".equals(u.getProtocol()) && u.getUserInfo()==null && u.getPort()==-1 &&
      ("github.com".equals(h)||"release-assets.githubusercontent.com".equals(h)||"objects.githubusercontent.com".equals(h));
  }
  static void copy(InputStream in,OutputStream out,long size,long max)throws IOException{
    copy(in,out,size,max,n->{});
  }
  static void copy(InputStream in,OutputStream out,long size,long max,java.util.function.IntConsumer progress)throws IOException{
    int last=-1;
    if(size>max)throw new IOException("APK troppo grande");
    byte[] buf=new byte[65536];long total=0;int n;
    while((n=in.read(buf))!=-1){
      total+=n;if(total>max)throw new IOException("APK troppo grande");
      out.write(buf,0,n);
      if(size>0){
        int percent=(int)(100*total/size);
        if(percent!=last){last=percent;progress.accept(percent);}
      }
    }
    if(total==0||(size>=0&&total!=size))throw new IOException("Download incompleto");
  }
  static void get(String path,File file)throws IOException{
    get(path,file,n->{});
  }
  static void get(String path,File file,java.util.function.IntConsumer progress)throws IOException{
    URL u=new URL(path);
    for(int i=0;i<5&&allowed(u);i++){
      HttpURLConnection c=(HttpURLConnection)u.openConnection();
      try{
        c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(30000);
        c.setRequestProperty("Accept-Encoding","identity");
        int status=c.getResponseCode();
        if(status>=300&&status<400&&c.getHeaderField("Location")!=null){u=new URL(u,c.getHeaderField("Location"));continue;}
        if(status!=200)throw new IOException("GitHub HTTP "+status);
        try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(file)){
          copy(in,out,c.getContentLengthLong(),256L*1024*1024,progress);
        }
        return;
      }finally{c.disconnect();}
    }
    throw new IOException("Indirizzo di download non valido");
  }
}
