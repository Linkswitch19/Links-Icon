package it.arcana.sakura.chibi;
import android.content.*;
import android.net.Uri;
import android.database.*;
import android.os.ParcelFileDescriptor;
import java.io.*;
public class Share extends ContentProvider {
  public boolean onCreate(){return true;}
  public String getType(Uri u){return "application/vnd.android.package-archive";}
  File file(Uri u){
    String path=u.getPath();
    if(!"/Links-Pack.apk".equals(path)&&!"/Links-App.apk".equals(path))return null;
    return new File(getContext().getCacheDir(),path.substring(1));
  }
  public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
    if(!"r".equals(mode)||file(u)==null)throw new FileNotFoundException();
    return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);
  }
  public Cursor query(Uri u,String[] p,String s,String[] args,String order){
    if(file(u)==null)return null;
    MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
    c.addRow(new Object[]{file(u).getName(),file(u).length()});return c;
  }
  public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
  public int delete(Uri u,String s,String[] a){return 0;}
  public Uri insert(Uri u,ContentValues v){return null;}
}
