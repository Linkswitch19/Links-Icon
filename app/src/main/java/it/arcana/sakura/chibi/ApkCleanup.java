package it.arcana.sakura.chibi;
import android.content.*;
import android.app.*;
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
  static final int FINISH=ReleaseJob.ID+1;
  static boolean pending(Context c){
    SharedPreferences p=c.getSharedPreferences("studio",0);
    if(!PackUpdate.completed(p.getLong("pendingAll",-1),Studio.updated(c,c.getPackageName())))return false;
    String target=p.getString("pendingVersion",null);
    try{return target==null||target.equals(c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName);}
    catch(android.content.pm.PackageManager.NameNotFoundException e){return false;}
  }
  static void notifyFinish(Context c){
    if(!pending(c)||!ReleaseJob.enabled(c))return;
    android.content.res.Configuration cfg=new android.content.res.Configuration(c.getResources().getConfiguration());
    String lang=c.getSharedPreferences("appearance",0).getString("language","auto");
    if("auto".equals(lang))lang="it".equals(cfg.getLocales().get(0).getLanguage())?"it":"en";
    cfg.setLocale(java.util.Locale.forLanguageTag(lang));
    Context ui=c.createConfigurationContext(cfg);
    ReleaseJob.channel(ui);
    Intent open=new Intent(c,Gallery.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
    PendingIntent tap=PendingIntent.getActivity(c,FINISH,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Notification n=new Notification.Builder(ui,ReleaseJob.CHANNEL)
      .setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle("Links Icon")
      .setContentText(ui.getString(R.string.li_finish_update)).setContentIntent(tap).setAutoCancel(true).build();
    try{c.getSystemService(NotificationManager.class).notify(FINISH,n);}
    catch(SecurityException ignored){ /* Manual launch resumes the same operation. */ }
  }
  public void onReceive(Context c,Intent i){
    if(Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())){clean(c);c.getSystemService(android.app.NotificationManager.class).cancel(ReleaseJob.ID);ReleaseJob.schedule(c);notifyFinish(c);}
  }
}
