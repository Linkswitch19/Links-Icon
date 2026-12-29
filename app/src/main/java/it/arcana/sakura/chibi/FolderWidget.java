package it.arcana.sakura.chibi;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.RemoteViews;
import java.io.*;
import java.util.*;
import org.json.*;

public class FolderWidget extends AppWidgetProvider {
  static final int[] slots={R.id.slot0,R.id.slot1,R.id.slot2,R.id.slot3};
  static SharedPreferences prefs(Context c){return c.getSharedPreferences("folders",0);}
  static String key(int id,int pos){return id+"_"+pos;}
  static PendingIntent editor(Context c,int id,int pos){
    Intent edit=new Intent(c,FolderEdit.class).putExtra("id",id).putExtra("pos",pos)
      .setAction("folder."+id+"."+pos);
    return PendingIntent.getActivity(c,0,edit,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  }
  static Map<String,JSONObject> catalog(Context c){
    Map<String,JSONObject> map=new HashMap<>();
    SharedPreferences p=c.getSharedPreferences("studio",0);
    try{
      String local=new String(Pack.bytes(c.getAssets().open("index.json"),2000000),"UTF-8");
      for(String src:new String[]{local,p.getString("catalog","[]"),p.getString("extra","[]")}){
        JSONArray rows=new JSONArray(src);
        for(int i=0;i<rows.length();i++){
          JSONObject row=rows.getJSONObject(i);
          JSONArray components=row.getJSONArray("components");
          for(int k=0;k<components.length();k++)map.put(components.getString(k),row);
        }
      }
    }catch(Exception ignored){}
    return map;
  }
  static Bitmap image(Context c,ActivityInfo info,JSONObject row){
    Bitmap b=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
    Canvas canvas=new Canvas(b);
    if(row!=null)try{
      String id=row.getString("id");
      String hash=c.getSharedPreferences("studio",0).getString("custom"+id,row.optString("sha"));
      File file=new File(c.getFilesDir(),hash+".png");
      int res=c.getResources().getIdentifier(id,"drawable",c.getPackageName());
      try(InputStream in=hash.matches("[a-f0-9]{64}")&&file.isFile()?new FileInputStream(file):c.getResources().openRawResource(res)){
        Bitmap source=BitmapFactory.decodeStream(in);
        float scale=144f/Math.max(source.getWidth(),source.getHeight());
        float w=source.getWidth()*scale/2,h=source.getHeight()*scale/2;
        canvas.drawBitmap(source,null,new RectF(72-w,72-h,72+w,72+h),new Paint(Paint.FILTER_BITMAP_FLAG));
        source.recycle();return b;
      }
    }catch(Exception ignored){}
    Drawable d=info.loadIcon(c.getPackageManager());d.setBounds(0,0,144,144);d.draw(canvas);return b;
  }
  static void draw(Context c,int id,Map<String,JSONObject> map){
    RemoteViews views=new RemoteViews(c.getPackageName(),R.layout.folder_grid);
    views.setOnClickPendingIntent(R.id.edit_folder,editor(c,id,-1));
    PackageManager pm=c.getPackageManager();
    for(int i=0;i<4;i++){
      int slot=slots[i];
      String component=prefs(c).getString(key(id,i),"");
      try{
        ComponentName name=ComponentName.unflattenFromString(component);
        if(name==null)throw new IllegalArgumentException();
        Intent launch=Intent.makeMainActivity(name);
        ActivityInfo info=pm.getActivityInfo(name,0);
        if(!info.exported||!info.enabled||!info.applicationInfo.enabled)throw new IllegalArgumentException();
        views.setImageViewBitmap(slot,image(c,info,map.get(component)));
        views.setContentDescription(slot,info.loadLabel(pm));
        views.setOnClickPendingIntent(slot,PendingIntent.getActivity(c,0,launch,PendingIntent.FLAG_IMMUTABLE));
      }catch(Exception e){
        views.setImageViewResource(slot,android.R.drawable.ic_input_add);
        views.setContentDescription(slot,"Aggiungi app");
        views.setOnClickPendingIntent(slot,editor(c,id,i));
      }
    }
    AppWidgetManager.getInstance(c).updateAppWidget(id,views);
  }
  public void onUpdate(Context c,AppWidgetManager mgr,int[] ids){
    if(ids.length==0)return;
    Map<String,JSONObject> map=catalog(c);
    for(int id:ids)draw(c,id,map);
  }
  static void refresh(Context c){
    AppWidgetManager m=AppWidgetManager.getInstance(c);
    new FolderWidget().onUpdate(c,m,m.getAppWidgetIds(new ComponentName(c,FolderWidget.class)));
  }
  public void onDeleted(Context c,int[] ids){
    SharedPreferences.Editor e=prefs(c).edit();
    for(int id:ids)for(int i=0;i<4;i++)e.remove(key(id,i));
    e.apply();
  }
}
