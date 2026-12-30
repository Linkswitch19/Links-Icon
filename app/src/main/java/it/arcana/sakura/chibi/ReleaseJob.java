package it.arcana.sakura.chibi;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.content.res.Configuration;
import android.os.*;
import java.util.*;
import org.json.*;

public final class ReleaseJob extends JobService {
  static final int ID=19201;
  static final String CHANNEL="links_releases";
  static String project(Context c){
    SharedPreferences p=c.getSharedPreferences("studio",0);
    String src=p.getBoolean("developer",false)?p.getString("repo",""):"";
    return src.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")&&!src.contains("..")
        ?src.substring(0,src.lastIndexOf('/')):"Linkswitch19/Links-Icon";
  }
  static final long DAY=86400000L;
  static synchronized boolean reserve(Context c,String repo){
    SharedPreferences p=c.getSharedPreferences("studio",0);
    String key="release_"+repo;
    long now=System.currentTimeMillis(),last=p.getLong(key,0);
    if(last>0&&now>=last&&now-last<DAY)return false;
    p.edit().putLong(key,now).apply();
    return true;
  }
  static void schedule(Context c){
    JobScheduler js=c.getSystemService(JobScheduler.class);
    JobInfo previous=js.getPendingJob(ID);
    if(previous==null||previous.getIntervalMillis()!=DAY){
      JobInfo job=new JobInfo.Builder(ID,new ComponentName(c,ReleaseJob.class))
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true)
        .setPeriodic(DAY).build();
      js.schedule(job);
    }
  }
  static void channel(Context c){
    c.getSystemService(NotificationManager.class).createNotificationChannel(
      new NotificationChannel(CHANNEL,c.getString(R.string.li_notices),NotificationManager.IMPORTANCE_DEFAULT));
  }
  static boolean enabled(Context c){
    NotificationManager nm=c.getSystemService(NotificationManager.class);
    NotificationChannel ch=nm.getNotificationChannel(CHANNEL);
    return nm.areNotificationsEnabled()&&(ch==null||ch.getImportance()!=NotificationManager.IMPORTANCE_NONE);
  }
  private volatile Thread running;
  public boolean onStartJob(JobParameters params){
    if(!enabled(this))return false;
    String repo=project(this);
    if(!reserve(this,repo))return false;
    Thread worker=new Thread(()->{
      Thread current=Thread.currentThread();
      String found=null;
      try{
        byte[] raw=Studio.fetch("https://api.github.com/repos/"+repo+"/releases?per_page=30",3000000);
        List<String> releases=Versions.list(new JSONArray(new String(raw,"UTF-8")));
        String installed=getPackageManager().getPackageInfo(getPackageName(),0).versionName;
        if(!releases.isEmpty()&&Versions.compare(releases.get(0),installed)>0)found=releases.get(0);
      }catch(Exception ignored){/* Skip offline and rate-limited checks. */}
      String v=found;
      new Handler(Looper.getMainLooper()).post(()->{
        if(current!=running)return;
        running=null;
        try{
          if(v!=null&&repo.equals(project(this))&&enabled(this))postRelease(repo,v);
        }catch(SecurityException ignored){}finally{jobFinished(params,false);}
      });
    });
    running=worker;worker.start();return true;
  }
  public boolean onStopJob(JobParameters params){
    Thread w=running;running=null;if(w!=null)w.interrupt();return false;
  }
  void postRelease(String repo,String v){
    SharedPreferences p=getSharedPreferences("releaseNotices",0);
    if(v.equals(p.getString(repo,"")))return;
    Configuration cfg=new Configuration(getResources().getConfiguration());
    String choice=getSharedPreferences("appearance",0).getString("language","auto");
    if(choice.equals("auto"))choice=cfg.getLocales().get(0).getLanguage().equals("it")?"it":"en";
    cfg.setLocale(Locale.forLanguageTag(choice));
    Context ui=createConfigurationContext(cfg);
    channel(ui);
    Intent i=new Intent(this,ReleaseTap.class).putExtra("release",v).putExtra("project",repo);
    PendingIntent tap=PendingIntent.getActivity(this,ID,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
    Notification n=new Notification.Builder(ui,CHANNEL)
      .setSmallIcon(android.R.drawable.stat_sys_download_done)
      .setContentTitle(ui.getString(R.string.li_release_available,v))
      .setContentText(ui.getString(R.string.li_tap_update))
      .setSubText(repo).setAutoCancel(true).setContentIntent(tap).build();
    getSystemService(NotificationManager.class).notify(ID,n);
    p.edit().putString(repo,v).apply();
  }
}
