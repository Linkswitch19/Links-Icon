package it.arcana.sakura.chibi;
import android.content.*;
import java.io.File;
public class ApkCleanup extends BroadcastReceiver {
  static void clean(Context c){
    SharedPreferences p=c.getSharedPreferences("studio",0);
    remove(c,p,"Links-App.apk",Studio.updated(c,c.getPackageName()));
    remove(c,p,"Links-Pack.apk",Studio.packTime(c));
  }
  static void remove(Context c,SharedPreferences p,String name,long now){
    long before=p.getLong(name,-1);
    if(!PackUpdate.completed(before,now))return;
    File f=new File(c.getCacheDir(),name);
    if(!f.exists()||f.delete())p.edit().remove(name).apply();
  }
  public void onReceive(Context c,Intent i){
    if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())){clean(c);c.getSystemService(android.app.NotificationManager.class).cancel(ReleaseJob.ID);ReleaseJob.schedule(c);}
  }
}
