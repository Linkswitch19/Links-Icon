package it.arcana.sakura.chibi;
import android.content.*;
import android.net.Uri;
import android.database.*;
import android.os.ParcelFileDescriptor;
import java.io.*;
public class Share extends ContentProvider {
  public boolean onCreate(){return true;}
  public String getType(Uri u){return "application/vnd.android.package-archive";}
  File file(){return new File(getContext().getCacheDir(),"Links-Pack.apk");}
  public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
    if(!"r".equals(mode)||!"/Links-Pack.apk".equals(u.getPath()))throw new FileNotFoundException();
    return ParcelFileDescriptor.open(file(),ParcelFileDescriptor.MODE_READ_ONLY);
  }
  public Cursor query(Uri u,String[] p,String s,String[] args,String order){
    MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
    c.addRow(new Object[]{file().getName(),file().length()});return c;
  }
  public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
  public int delete(Uri u,String s,String[] a){return 0;}
  public Uri insert(Uri u,ContentValues v){return null;}
}
