package it.arcana.sakura.chibi;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.net.Uri;
import android.os.Bundle;
import android.security.keystore.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.io.*;
import java.net.*;
import org.json.*;

public class Studio extends LocalScreen {
  SharedPreferences prefs;
  LinkedHashMap<String,JSONObject> rows=new LinkedHashMap<>();
  ArrayList<String> keys=new ArrayList<>();
  LinearLayout panel,body,content;
  ScrollView controls;
  void adapt(int width,int height){
    boolean split=width>=660||(width>=540&&height<430);
    body.setOrientation(split?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
    controls.setLayoutParams(split?new LinearLayout.LayoutParams(dp(width>=720?284:240),-1):new LinearLayout.LayoutParams(-1,height<440?dp(108):-2));
    content.setLayoutParams(split?new LinearLayout.LayoutParams(0,-1,1):new LinearLayout.LayoutParams(-1,0,1));
    content.setPadding(split?dp(12):0,dp(6),0,0);
    panel.setBackground(split?Ui.surface(this,0xff211a2c,22):null);
    panel.setPadding(split?dp(10):0,dp(4),split?dp(10):0,dp(6));
    for(int i=1;i<panel.getChildCount();i++){
      LinearLayout row=(LinearLayout)panel.getChildAt(i);
      row.setOrientation(split?1:0);
      for(int k=0;k<row.getChildCount();k++){
        LinearLayout.LayoutParams lp=split?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(2),dp(3),dp(2),dp(3));row.getChildAt(k).setLayoutParams(lp);
      }
    }
  }
  public void onConfigurationChanged(android.content.res.Configuration c){
    super.onConfigurationChanged(c);if(body!=null)adapt(c.screenWidthDp,c.screenHeightDp);
  }
  TextView info;
  ListView list;
  EditText search;
  String pending;
  Developer dev;
  boolean busy,foreground,readyToInstall;
  long installing=-1;
  static long updated(Context c,String pkg){
    try{return c.getPackageManager().getPackageInfo(pkg,0).lastUpdateTime;}
    catch(PackageManager.NameNotFoundException e){return 0;}
  }
  static long packTime(Context c){return updated(c,"it.linkswitch19.linksicon.pack");}
  void updatePack(){
    PackProgress screen=(PackProgress)this;
    boolean sync=!screen.manual()&&!prefs.getBoolean("offlineOnly",false);
    work(()->{
      String repo=prefs.getString("repo","Linkswitch19/Links-Icon/main");
      if(sync)download(repo);
      load();
      FolderWidget.refresh(this);
      info.post(()->info.setText(getString(R.string.li_building_icon_pack_264)));
      build();
    },()->{screen.ready();install();});
    info.setText(sync?R.string.li_syncing_catalog_265:R.string.li_preparing_124);
  }
  void installed(){
    prefs.edit().putString("installedIndex",prefs.getString("builtIndex","")).apply();
    ApkCleanup.clean(this);
    syncPack(this);
    new AlertDialog.Builder(this).setTitle(getString(R.string.li_pack_updated_77))
      .setMessage(getString(R.string.li_if_the_old_icons_still_appear_select_78))
      .setPositiveButton(getString(R.string.li_open_theme_park_46),(d,w)->{
        Intent launch=getPackageManager().getLaunchIntentForPackage("com.samsung.android.themedesigner");
        if(launch!=null){startActivity(launch);finish();}else message(getString(R.string.li_open_good_lock_theme_park_icons_79));
      }).setNegativeButton(getString(R.string.li_done_80),(d,w)->finish()).setOnCancelListener(d->finish()).show();
  }
  void checkInstall(long before,int retries){
    if(!foreground||isFinishing()||isDestroyed()||installing!=before)return;
    if(PackUpdate.completed(before,packTime(this))){
      installing=-1;installed();
    }else if(retries>0)info.postDelayed(()->checkInstall(before,retries-1),500);
    else{
      installing=-1;
      new AlertDialog.Builder(this).setTitle(getString(R.string.li_installation_not_confirmed_81))
        .setMessage(getString(R.string.li_your_pack_is_ready_you_can_reopen_th_82))
        .setPositiveButton(getString(R.string.li_try_again_83),(d,w)->install()).setNegativeButton(getString(R.string.li_later_26),(d,w)->{if(list==null)finish();}).setOnCancelListener(d->{if(list==null)finish();}).show();
    }
  }
  int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
  Button button(LinearLayout parent,String name,Runnable action){
    Button b=new Button(this);b.setText(name);b.setAllCaps(false);
    boolean primary=name.startsWith("＋")||name.startsWith(getString(R.string.li_build_84));
    b.setBackground(Ui.tap(this,primary?Ui.ROSE:0xff392d48,16));b.setTextColor(primary?Ui.INK:Ui.TEXT);
    b.setMinWidth(0);b.setMinHeight(dp(48));b.setTextSize(14);b.setPadding(dp(4),dp(7),dp(4),dp(7));
    b.setOnClickListener(v->{if(!busy)action.run();});
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(4),dp(2),dp(4));parent.addView(b,lp);return b;
  }
  LinearLayout line(){LinearLayout l=new LinearLayout(this);panel.addView(l,-1,-2);return l;}
  void message(String msg){new AlertDialog.Builder(this).setTitle("Links Icon").setMessage(msg).setPositiveButton("OK",null).show();}
  public void onCreate(Bundle b){
    super.onCreate(b);
    prefs=getSharedPreferences("studio",0);pending=prefs.getString("pending",null);
    if(b!=null)installing=b.getLong("installing",-1);
    if(this instanceof PackProgress){
      ((PackProgress)this).showProgress();
      if(installing<0)updatePack();
      return;
    }
    FrameLayout frame=new FrameLayout(this);frame.setFitsSystemWindows(true);frame.setBackgroundColor(Ui.BG);
    body=new LinearLayout(this);body.setPadding(dp(12),dp(6),dp(12),dp(8));frame.addView(body);setContentView(frame);
    controls=new ScrollView(this);controls.setVerticalScrollBarEnabled(false);body.addView(controls);
    panel=new LinearLayout(this);panel.setOrientation(1);controls.addView(panel);
    LinearLayout head=line();head.setGravity(Gravity.CENTER_VERTICAL);
    TextView back=Ui.label(this,"‹",32,Ui.ROSE);back.setGravity(Gravity.CENTER);back.setContentDescription(getString(R.string.li_back_85));
    back.setOnClickListener(v->finish());head.addView(back,dp(42),dp(52));
    LinearLayout titles=new LinearLayout(this);titles.setOrientation(1);titles.addView(Ui.label(this,"Studio",23,Ui.TEXT));
    info=Ui.label(this,"",13,Ui.MUTED);titles.addView(info);head.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
    ImageView badge=new ImageView(this);badge.setImageResource(R.drawable.arcana);head.addView(badge,dp(52),dp(52));
    LinearLayout l=line();button(l,"＋ App",this::choose);button(l,getString(R.string.li_size_86),this::size);button(l,getString(R.string.li_catalog_87),this::sync);
    if(prefs.getBoolean("developer",false)){dev=new Developer(this);LinearLayout actions=line();button(actions,getString(R.string.li_create_icon_88),dev::prompt);button(actions,getString(R.string.li_studio_github_89),dev::menu);}
    content=new LinearLayout(this);content.setOrientation(1);body.addView(content);
    search=new EditText(this);Ui.search(search,getString(R.string.li_search_icons_90));content.addView(search,-1,-2);
    list=new ListView(this);list.setDivider(new android.graphics.drawable.ColorDrawable(0));list.setDividerHeight(dp(6));
    list.setSelector(new android.graphics.drawable.ColorDrawable(0x20ffffff));list.setDrawSelectorOnTop(true);
    list.setPadding(0,dp(8),0,dp(8));list.setClipToPadding(false);content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
    TextView empty=Ui.label(this,getString(R.string.li_no_icons_found_try_app_91),15,Ui.MUTED);empty.setGravity(Gravity.CENTER);
    content.addView(empty,new LinearLayout.LayoutParams(-1,0,1));list.setEmptyView(empty);
    LinearLayout foot=new LinearLayout(this);content.addView(foot,-1,-2);
    button(foot,getString(R.string.li_build_and_install_pack_92),()->startActivity(new Intent(this,PackProgress.class).putExtra("localBuild",true)));
    android.content.res.Configuration cfg=getResources().getConfiguration();adapt(cfg.screenWidthDp,cfg.screenHeightDp);
    body.addOnLayoutChangeListener((v,x,y,r,bottom,ox,oy,oright,obottom)->{
      if(r-x!=oright-ox||bottom-y!=obottom-oy){
        float density=getResources().getDisplayMetrics().density;
        int w=Math.round((r-x)/density),h=Math.round((bottom-y)/density);
        if(w>0&&h>0)v.post(()->adapt(w,h));
      }
    });
    list.setOnItemClickListener((p,v,i,id)->{if(!busy)edit(keys.get(i));});
    search.addTextChangedListener(new android.text.TextWatcher(){
      public void beforeTextChanged(CharSequence s,int a,int b,int c){}
      public void onTextChanged(CharSequence s,int a,int b,int c){}
      public void afterTextChanged(android.text.Editable e){if(!busy)refresh();}
    });
    try{load();refresh();}catch(Exception e){message(e.toString());}
    String repo=prefs.getString("repo",null);if(repo!=null&&System.currentTimeMillis()-prefs.getLong("last",0)>86400000L)work(()->download(repo),()->{});
  }
  String local()throws Exception{return new String(Pack.bytes(getAssets().open("index.json"),2000000),"UTF-8");}
  Map<String,String> detectedLaunchers(){
    Map<String,String> result=new LinkedHashMap<>();
    PackageManager pm=getPackageManager();
    Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    for(ResolveInfo app:pm.queryIntentActivities(intent,0)){
      String pkg=app.activityInfo.packageName;
      String icon=null;
      if("com.microsoft.teams".equals(pkg))icon="ic_teams";
      else if("tv.twitch.android.app".equals(pkg))icon="ic_twitch";
      else if(pkg.startsWith("org.chromium.webapk.")&&Luna.matches(pkg,String.valueOf(app.loadLabel(pm))))icon=Luna.ID;
      if(icon!=null)result.put(pkg+"/"+app.activityInfo.name,icon);
    }
    return result;
  }
  void load()throws Exception{
    rows.clear();
    for(String json:new String[]{prefs.getString("catalog",local()),prefs.getString("extra","[]")}){
      JSONArray arr=new JSONArray(json);
      for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);rows.put(o.getString("id"),o);}
    }
    if(!rows.containsKey("ic_links_icon")||!rows.containsKey("ic_cartella")){
      JSONArray bundled=new JSONArray(local());
      for(int i=0;i<bundled.length();i++){
        JSONObject item=bundled.getJSONObject(i);
        String id=item.getString("id");
        if(id.equals("ic_links_icon")||id.equals("ic_cartella"))rows.putIfAbsent(id,item);
      }
    }
  }
  boolean enabled(String id){return prefs.getBoolean("on"+id,true);}
  int scale(){return prefs.getInt("scale",100);}
  InputStream source(String id)throws Exception{
    String hash=prefs.getString("custom"+id,rows.get(id).optString("sha"));
    File f=new File(getFilesDir(),hash+".png");
    if(f.exists())return new FileInputStream(f);
    for(int res:Data.ids)if(id.equals(getResources().getResourceEntryName(res)))return getResources().openRawResource(res);
    throw new IOException(getString(R.string.li_missing_png_for_93)+id+getString(R.string.li_sync_the_catalog_or_import_the_png_a_94));
  }
  void refresh(){
    keys.clear();int n=0;
    for(String id:rows.keySet()){
      if(enabled(id))n++;
      if((rows.get(id).optString("name")+" "+localized(rows.get(id).optString("name"))).toLowerCase().contains(search.getText().toString().toLowerCase()))keys.add(id);
    }
    info.setText(n+getString(R.string.li_of_44)+rows.size()+getString(R.string.li_icons_95)+scale()+"%");
    list.setAdapter(new BaseAdapter(){
      public int getCount(){return keys.size();}
      public Object getItem(int i){return keys.get(i);}
      public long getItemId(int i){return i;}
      public View getView(int i,View old,ViewGroup p){
        String id=keys.get(i);
        LinearLayout l=new LinearLayout(Studio.this);l.setGravity(Gravity.CENTER_VERTICAL);l.setBackground(Ui.surface(Studio.this,Ui.CARD,19));l.setPadding(dp(10),dp(5),dp(6),dp(5));
        ImageView im=new ImageView(Studio.this);im.setPadding(4,4,4,4);
        try(InputStream s=source(id)){BitmapFactory.Options opt=new BitmapFactory.Options();opt.inSampleSize=4;im.setImageBitmap(BitmapFactory.decodeStream(s,null,opt));}catch(Exception ignored){}
        l.addView(im,dp(56),dp(56));
        String label=localized(rows.get(id).optString("name"));
        LinearLayout text=new LinearLayout(Studio.this);text.setOrientation(1);text.setPadding(dp(12),0,dp(4),0);
        text.addView(Ui.label(Studio.this,label,16,Ui.TEXT));
        boolean custom=prefs.contains("custom"+id);
        text.addView(Ui.label(Studio.this,custom?getString(R.string.li_local_change_96):enabled(id)?getString(R.string.li_included_97):getString(R.string.li_excluded_98),12,custom?Ui.ROSE:Ui.MUTED));
        l.addView(text,new LinearLayout.LayoutParams(0,-2,1));
        CheckBox c=new CheckBox(Studio.this);c.setChecked(enabled(id));c.setEnabled(!busy);c.setFocusable(false);
        c.setContentDescription(getString(R.string.li_include_99)+label);c.setMinWidth(dp(48));c.setMinHeight(dp(48));
        c.setOnClickListener(v->{if(!busy){int pos=list.getFirstVisiblePosition();prefs.edit().putBoolean("on"+id,c.isChecked()).apply();refresh();list.setSelection(pos);}});
        l.addView(c);return l;
      }
    });
  }
  void size(){
    new AlertDialog.Builder(this).setTitle(getString(R.string.li_icon_size_100)).setItems(new String[]{"80%","90%","95%",getString(R.string.li_100_maximum_101)},(d,i)->{
      prefs.edit().putInt("scale",new int[]{80,90,95,100}[i]).apply();refresh();}).show();
  }
  void edit(String id){
    ImageView im=new ImageView(this);im.setAdjustViewBounds(true);im.setMaxHeight(dp(190));
    try(InputStream s=source(id)){im.setImageBitmap(BitmapFactory.decodeStream(s));}catch(Exception ignored){}
    new AlertDialog.Builder(this).setTitle(localized(rows.get(id).optString("name"))).setView(im)
      .setPositiveButton(getString(R.string.li_import_png_102),(d,w)->pick(rows.get(id)))
      .setNegativeButton(getString(R.string.li_close_18),null).setNeutralButton(id.startsWith("user")?getString(R.string.li_remove_103):getString(R.string.li_reset_104),(d,w)->{
        try{
          SharedPreferences.Editor ed=prefs.edit().remove("custom"+id).remove("on"+id);
          if(id.startsWith("user")){rows.remove(id);ed.putString("extra",extra());}
          ed.apply();refresh();FolderWidget.refresh(this);
        }catch(Exception e){message(e.toString());}
      }).show();
  }
  String extra(){JSONArray a=new JSONArray();for(String k:rows.keySet())if(k.startsWith("user"))a.put(rows.get(k));return a.toString();}
  void choose(){
    PackageManager pm=getPackageManager();
    List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
    Collections.sort(apps,new ResolveInfo.DisplayNameComparator(pm));
    ArrayList<String> labels=new ArrayList<>(),shown=new ArrayList<>(),packages=new ArrayList<>(),components=new ArrayList<>();
    Set<String> launched=new HashSet<>(),system=new HashSet<>(),known=new HashSet<>();
    Map<String,String> mapped=new HashMap<>();
    for(JSONObject row:rows.values()){
      JSONArray a=row.optJSONArray("components");if(a==null)continue;
      for(int k=0;k<a.length();k++){
        String key=a.optString(k);mapped.put(key,row.optString("id"));known.add(key.split("/",2)[0]);
      }
    }
    for(Map.Entry<String,String> entry:detectedLaunchers().entrySet())
      if(rows.containsKey(entry.getValue()))mapped.putIfAbsent(entry.getKey(),entry.getValue());
    for(ResolveInfo app:apps){
      String name=app.activityInfo.packageName;
      labels.add(app.loadLabel(pm).toString());packages.add(name);launched.add(name);
      components.add(name+"/"+app.activityInfo.name);
    }
    for(ApplicationInfo app:pm.getInstalledApplications(0)){
      String name=app.packageName;
      if((app.flags&(ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP))!=0)system.add(name);
      if(launched.contains(name))continue;
      labels.add(app.loadLabel(pm).toString());packages.add(name);components.add("");
    }
    ArrayList<Integer> positions=new ArrayList<>();
    LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(16),0,dp(16),0);
    EditText query=new EditText(this);Ui.search(query,getString(R.string.li_search_by_app_or_package_name_105));box.addView(query);
    Spinner scope=new Spinner(this);
    scope.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{getString(R.string.li_launchable_apps_106),getString(R.string.li_all_visible_apps_107),getString(R.string.li_system_apps_108),getString(R.string.li_system_apps_without_launcher_109)}));
    box.addView(scope,-1,dp(48));
    CheckBox missing=new CheckBox(this);missing.setText(getString(R.string.li_unmatched_only_110));box.addView(missing);
    ListView results=new ListView(this);box.addView(results,-1,Math.min(dp(360),getResources().getDisplayMetrics().heightPixels/3));
    TextView empty=new TextView(this);empty.setText(getString(R.string.li_no_apps_found_111));box.addView(empty);results.setEmptyView(empty);
    ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,shown);
    results.setAdapter(adapter);
    Runnable filter=()->{
      positions.clear();shown.clear();
      String term=query.getText().toString().trim().toLowerCase(Locale.ROOT);
      int mode=scope.getSelectedItemPosition();
      for(int n=0;n<labels.size();n++){
        String pkg=packages.get(n),component=components.get(n);
        boolean hidden=component.isEmpty(),covered=hidden?known.contains(pkg):mapped.containsKey(component);
        if((mode==0&&hidden)||(mode>=2&&!system.contains(pkg))||(mode==3&&!hidden)||(missing.isChecked()&&covered))continue;
        if((labels.get(n)+" "+pkg).toLowerCase(Locale.ROOT).contains(term)){
          positions.add(n);shown.add(labels.get(n)+(covered?"  ✓":"")+(hidden?getString(R.string.li_no_launcher_112):"")+"\n"+pkg);
        }
      }
      adapter.notifyDataSetChanged();results.setSelection(0);
    };
    scope.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
      public void onNothingSelected(AdapterView<?> v){}
      public void onItemSelected(AdapterView<?> v,View row,int position,long key){filter.run();}
    });
    missing.setOnCheckedChangeListener((v,checked)->filter.run());
    query.addTextChangedListener(new android.text.TextWatcher(){
      public void beforeTextChanged(CharSequence t,int a,int b,int c){}
      public void onTextChanged(CharSequence t,int a,int b,int c){}
      public void afterTextChanged(android.text.Editable t){filter.run();}
    });
    filter.run();
    AlertDialog picker=new AlertDialog.Builder(this).setTitle(getString(R.string.li_add_app_113)).setView(box).setNegativeButton(getString(R.string.li_close_18),null)
      .setNeutralButton(getString(R.string.li_copy_list_114),null).show();
    picker.getButton(-3).setOnClickListener(v->{
      if(positions.isEmpty())return;
      new AlertDialog.Builder(this).setTitle(getString(R.string.li_copy_115)+positions.size()+getString(R.string.li_entries_116)).setMessage(getString(R.string.li_the_clipboard_will_contain_the_names_117))
        .setNegativeButton(getString(R.string.li_cancel_16),null).setPositiveButton(getString(R.string.li_copy_118),(d,w)->{
          StringBuilder out=new StringBuilder();
          for(int i:positions)out.append(labels.get(i)).append(" · ").append(packages.get(i)).append("\n");
          getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("App",out.toString()));
        }).show();
    });
    results.setOnItemClickListener((parent,view,pos,key)->{
      int i=positions.get(pos);String component=components.get(i);
      if(component.isEmpty()){
        new AlertDialog.Builder(this).setTitle(labels.get(i)).setMessage(packages.get(i)+getString(R.string.li_n_nno_launcher_activity_found_copy_t_119))
          .setNegativeButton(getString(R.string.li_close_18),null).setPositiveButton(getString(R.string.li_copy_name_120),(d,w)->getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("App",labels.get(i)+" · "+packages.get(i)))).show();
        return;
      }
      picker.dismiss();
      try{
        if(mapped.containsKey(component)){edit(mapped.get(component));return;}
        pick(new JSONObject().put("id","user"+UUID.randomUUID()).put("name",labels.get(i)).put("components",new JSONArray().put(component)));
      }catch(Exception e){message(e.toString());}
    });
  }
  void pick(JSONObject obj){
    pending=obj.toString();prefs.edit().putString("pending",pending).apply();
    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/png").addCategory(Intent.CATEGORY_OPENABLE),42);
  }
  void valid(byte[] b)throws Exception{
    BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(b,0,b.length,o);
    if(!"image/png".equals(o.outMimeType)||o.outWidth<1||o.outHeight<1||o.outWidth>2048||o.outHeight>2048)throw new IOException(getString(R.string.li_choose_a_png_up_to_2048_2048_121));
  }
  protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if((request==74||request==75)&&result==RESULT_OK&&data!=null){
      String spec=request==74?"{}":prefs.getString("kitSpec","");
      work(()->{try(java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(getContentResolver().openOutputStream(data.getData()))){
        catalogSheet(z);
        references(new org.json.JSONObject(spec)).write(z,path->path.startsWith("refs/")?getAssets().open(path):
          getResources().openRawResource(getResources().getIdentifier(path,"drawable",getPackageName())));
      }},()->message(getString(R.string.li_zip_saved_extract_it_and_open_00_leg_122)));return;
    }
    if(request==55){if(getPackageManager().canRequestPackageInstalls())install();else if(list==null)finish();return;}
    if(request!=42||result!=RESULT_OK||data==null)return;
    try{
      byte[] b=Pack.bytes(getContentResolver().openInputStream(data.getData()),10000000);valid(b);
      JSONObject obj=new JSONObject(pending);String id=obj.getString("id"),h=hash(b);
      save(h,b);rows.put(id,obj);prefs.edit().putString("custom"+id,h).putString("extra",extra()).putBoolean("on"+id,true).apply();
      search.setText(obj.getString("name"));refresh();
      FolderWidget.refresh(this);
      if(dev!=null)dev.review(id);
    }catch(Exception e){message(e.toString());}
  }
  static String hash(byte[] b)throws Exception{
    StringBuilder s=new StringBuilder();for(byte v:MessageDigest.getInstance("SHA-256").digest(b))s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();
  }
  void save(String h,byte[] b)throws Exception{
    File tmp=File.createTempFile("png",".tmp",getFilesDir());
    try(FileOutputStream s=new FileOutputStream(tmp)){s.write(b);}
    if(!tmp.renameTo(new File(getFilesDir(),h+".png")))throw new IOException(getString(R.string.li_could_not_save_2));
  }
  byte[] png(String id)throws Exception{return png(id,scale());}
  byte[] png(String id,int percent)throws Exception{
    byte[] b=Pack.bytes(source(id),10000000);valid(b);
    Bitmap src=BitmapFactory.decodeByteArray(b,0,b.length);
    if(src==null)throw new IOException(id);
    int w=src.getWidth(),h=src.getHeight(),l=w,t=h,r=0,bot=0;
    int[] line=new int[w];
    for(int y=0;y<h;y++){
      src.getPixels(line,0,w,0,y,w,1);
      for(int x=0;x<w;x++)if((line[x]>>>24)>4){
        l=Math.min(x,l);r=Math.max(r,x+1);t=Math.min(t,y);bot=Math.max(bot,y+1);
      }
    }
    if(r<=l||bot<=t)throw new IOException(getString(R.string.li_empty_image_123)+id);
    if("ic_cartella".equals(id)&&!prefs.contains("custom"+id)){l=0;t=0;r=w;bot=h;percent=100;}
    float k=5.1f*percent/Math.max(r-l,bot-t);
    float dx=(r-l)*k/2,dy=(bot-t)*k/2;
    Bitmap target=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);
    new Canvas(target).drawBitmap(src,new Rect(l,t,r,bot),new RectF(256-dx,256-dy,256+dx,256+dy),new Paint(Paint.FILTER_BITMAP_FLAG));
    ByteArrayOutputStream o=new ByteArrayOutputStream();target.compress(Bitmap.CompressFormat.PNG,100,o);
    src.recycle();target.recycle();return o.toByteArray();
  }
  interface Job{void run()throws Exception;}
  static final java.util.concurrent.ExecutorService queue=java.util.concurrent.Executors.newSingleThreadExecutor();
  void work(Job job,Runnable done){
    busy=true;if(list!=null)list.setVisibility(View.INVISIBLE);info.setText(getString(R.string.li_preparing_124));
    queue.execute(()->{
      String err=null;
      try{job.run();}catch(Exception|LinkageError e){err=e.toString();}
      String error=err;
      runOnUiThread(()->{
        if(isDestroyed()||isFinishing())return;
        busy=false;if(list!=null)list.setVisibility(View.VISIBLE);
        try{if(list!=null){load();refresh();}if(error!=null&&this instanceof PackProgress){
          new AlertDialog.Builder(this).setTitle(getString(R.string.li_update_interrupted_125)).setMessage(error+getString(R.string.li_nyour_installed_pack_has_not_changed_126))
            .setPositiveButton(getString(R.string.li_try_again_83),(d,w)->updatePack()).setNegativeButton(getString(R.string.li_close_18),(d,w)->finish()).setOnCancelListener(d->finish()).show();
        }else if(error!=null)message(error);else done.run();}catch(Exception e){message(e.toString());}
      });
    });
  }
  void build()throws Exception{
    ArrayList<String> selection=new ArrayList<>();Map<String,Integer> map=new LinkedHashMap<>();
    for(String id:rows.keySet())if(enabled(id)){
      JSONArray a=rows.get(id).getJSONArray("components");
      for(int i=0;i<a.length();i++)map.put(a.getString(i),selection.size());
      selection.add(id);
    }
    for(Map.Entry<String,String> entry:detectedLaunchers().entrySet()){
      int pos=selection.indexOf(entry.getValue());
      if(pos>=0)map.putIfAbsent(entry.getKey(),pos);
    }
    ArrayList<String> resourceNames=new ArrayList<>();
    for(String id:selection){
      String label=java.text.Normalizer.normalize(rows.get(id).optString("name"),java.text.Normalizer.Form.NFD).toLowerCase(Locale.ROOT).replaceAll("\\p{M}","").replaceAll("[^a-z0-9]+","_");
      String name=id.startsWith("user")?"ic_"+label.substring(0,Math.min(56,label.length()))+"_"+id.substring(4,12):id;
      resourceNames.add(name);
    }
    String alias="links-pack";
    KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
    if(!store.containsAlias(alias)){
      KeyPairGenerator gen=KeyPairGenerator.getInstance("RSA","AndroidKeyStore");
      gen.initialize(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY)
        .setKeySize(2048).setDigests(KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA512)
        .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1,KeyProperties.SIGNATURE_PADDING_RSA_PSS).build());
      gen.generateKeyPair();
    }
    File tmp=new File(getCacheDir(),"unsigned.apk"),signed=new File(getCacheDir(),"signed.tmp");
    try{
      int[] completed={0};
      long[] lastPreview={0};
      Pack.make(getAssets().open("template.bin"),Pack.bytes(getAssets().open("table.bin"),1000000),tmp,signed,i->{
        String id=selection.get(i);
        byte[] image=png(id);
        int done=++completed[0];
        long now=android.os.SystemClock.elapsedRealtime();
        if(done==1||done==selection.size()||now-lastPreview[0]>=220){
          lastPreview[0]=now;
          ((PackProgress)this).preview(image,done,selection.size(),localized(rows.get(id).optString("name")));
        }
        return image;
      },resourceNames,map,(PrivateKey)store.getKey(alias,null),(X509Certificate)store.getCertificate(alias));
      if(getPackageManager().getPackageArchiveInfo(signed.getAbsolutePath(),0)==null)throw new IOException(getString(R.string.li_unreadable_package_128));
      prefs.edit().remove("Links-Pack.apk").commit();
      if(!signed.renameTo(new File(getCacheDir(),"Links-Pack.apk")))throw new IOException(getString(R.string.li_export_failed_129));
      prefs.edit().putString("builtIndex",hash(prefs.getString("catalog",local()).getBytes("UTF-8"))).apply();
    }finally{tmp.delete();signed.delete();}
  }
  void install(){
    if(!foreground){readyToInstall=true;return;}
    readyToInstall=false;
    if(!getPackageManager().canRequestPackageInstalls()){
      new AlertDialog.Builder(this).setTitle(getString(R.string.li_pack_ready_130)).setMessage(getString(R.string.li_allow_links_icon_to_install_the_pack_131))
        .setOnCancelListener(d->{if(list==null)finish();}).setNegativeButton(getString(R.string.li_cancel_16),(d,w)->{if(list==null)finish();}).setPositiveButton(getString(R.string.li_settings_132),(d,w)->startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),55)).show();
      return;
    }
    installing=packTime(this);
    prefs.edit().putLong("Links-Pack.apk",installing).commit();
    try{
      startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse("content://"+getPackageName()+".export/Links-Pack.apk"),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }catch(ActivityNotFoundException|SecurityException ex){installing=-1;message(getString(R.string.li_android_could_not_open_the_installer_133));return;}
    info.setText(getString(R.string.li_waiting_for_android_confirmation_263));
  }
  static byte[] fetch(String url,int max)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");c.setConnectTimeout(12000);c.setReadTimeout(20000);
    try{if(c.getResponseCode()!=200)throw new IOException("GitHub HTTP "+c.getResponseCode()+" · controlla repository e ramo");return Pack.bytes(c.getInputStream(),max);}finally{c.disconnect();}
  }
  void download(String repo)throws Exception{
    if(!repo.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")||repo.contains(".."))throw new IOException(getString(R.string.li_use_owner_repository_branch_135));
    String root="https://raw.githubusercontent.com/"+repo+"/app/src/main/";
    String json=new String(fetch(root+"assets/index.json",2000000),"UTF-8");
    JSONArray index=new JSONArray(json),base=new JSONArray(local());
    HashMap<String,String> built=new HashMap<>();
    for(int i=0;i<base.length();i++){JSONObject x=base.getJSONObject(i);built.put(x.getString("id"),x.getString("sha"));}
    if(index.length()<1||index.length()>512)throw new IOException(getString(R.string.li_invalid_catalog_136));
    HashSet<String> seen=new HashSet<>();long total=0;
    for(int i=0;i<index.length();i++){
      JSONObject o=index.getJSONObject(i);String id=o.getString("id"),sha=o.getString("sha");
      if(!id.matches("ic_[a-z0-9_]+")||!seen.add(id)||!sha.matches("[a-f0-9]{64}")||o.getString("name").isEmpty())throw new IOException(getString(R.string.li_invalid_index_137));
      JSONArray components=o.getJSONArray("components");
      for(int n=0;n<components.length();n++)if(!components.getString(n).matches("[A-Za-z0-9_.$-]+/[A-Za-z0-9_.$-]+"))throw new IOException(getString(R.string.li_invalid_component_138));
      if(sha.equals(built.get(id))||new File(getFilesDir(),sha+".png").exists())continue;
      byte[] b=fetch(root+"res/drawable-nodpi/"+id+".png",4000000);
      if((total+=b.length)>150000000||!hash(b).equals(sha))throw new IOException(getString(R.string.li_invalid_download_139)+id);
      valid(b);save(sha,b);
    }
    if(dev!=null&&!repo.equals(prefs.getString("repo","")))dev.forget();
    prefs.edit().putBoolean("offlineOnly",false).putString("catalog",json).putString("repo",repo).putLong("last",System.currentTimeMillis()).apply();
    FolderWidget.refresh(this);
  }
  void sync(){sync(()->message(getString(R.string.li_catalog_synced_build_the_pack_to_app_140)));}
  void sync(Runnable done){
    EditText input=new EditText(this);input.setSingleLine();input.setText(prefs.getString("repo","Linkswitch19/Links-Icon/main"));
    new AlertDialog.Builder(this).setTitle(getString(R.string.li_github_catalog_141)).setMessage(getString(R.string.li_public_repository_owner_project_bran_142))
      .setView(input).setPositiveButton(getString(R.string.li_sync_143),(d,w)->{String repo=input.getText().toString().trim();work(()->download(repo),done);})
      .setNeutralButton(getString(R.string.li_offline_only_144),(d,w)->{if(dev!=null)dev.forget();prefs.edit().putBoolean("offlineOnly",true).remove("repo").remove("catalog").apply();recreate();}).setNegativeButton(getString(R.string.li_close_18),null).show();
  }

  ReferenceKit references(org.json.JSONObject o)throws Exception{
    return new ReferenceKit(new String(Pack.bytes(getAssets().open("prompt.txt"),50000),"UTF-8"),o.optString("title"),o.optString("cast"),
      o.optInt("rin"),o.optInt("saber"),o.optInt("sakura"),o.optString("face"),o.optString("pose"));
  }
  void catalogSheet(java.util.zip.ZipOutputStream z)throws Exception{
    int n=rows.size(),cols=Math.max(1,(int)Math.ceil(Math.sqrt(n))),cell=Math.min(240,3072/cols);
    Bitmap page=Bitmap.createBitmap(cols*cell,Math.max(1,(n+cols-1)/cols)*cell,Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(page);c.drawColor(0xff261e30);
    Paint brush=new Paint(Paint.FILTER_BITMAP_FLAG);
    int i=0;
    for(String id:rows.keySet()){
      try(InputStream in=source(id)){
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=2;
        Bitmap b=BitmapFactory.decodeStream(in,null,opts);
        if(b==null)throw new IOException(id);
        float f=cell*.91f/Math.max(b.getWidth(),b.getHeight());
        float x=(i%cols+.5f)*cell,y=(i/cols+.5f)*cell,w=b.getWidth()*f/2,h=b.getHeight()*f/2;
        c.drawBitmap(b,null,new RectF(x-w,y-h,x+w,y+h),brush);b.recycle();i++;
      }
    }
    z.putNextEntry(new java.util.zip.ZipEntry("00_Catalogo.png"));
    try{if(!page.compress(Bitmap.CompressFormat.PNG,100,z))throw new IOException(getString(R.string.li_catalog_export_145));}
    finally{page.recycle();z.closeEntry();}
  }
  protected void onSaveInstanceState(Bundle b){
    b.putLong("installing",installing);b.putBoolean("rebuild",busy||readyToInstall);
    super.onSaveInstanceState(b);
  }
  protected void onPause(){foreground=false;super.onPause();}
  protected void onResume(){
    super.onResume();foreground=true;syncPack(this);
    if(readyToInstall)install();
    else if(installing>=0)checkInstall(installing,6);
  }
  static boolean syncPack(Activity a){
    PackageManager pm=a.getPackageManager();
    boolean custom;
    try{custom=pm.getApplicationInfo("it.linkswitch19.linksicon.pack",0).enabled;}
    catch(PackageManager.NameNotFoundException e){custom=false;}
    ComponentName component=new ComponentName(a,"it.arcana.sakura.chibi.BuiltinPack");
    int state=custom?PackageManager.COMPONENT_ENABLED_STATE_DISABLED:PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
    if(pm.getComponentEnabledSetting(component)!=state)pm.setComponentEnabledSetting(component,state,PackageManager.DONT_KILL_APP);
    return custom;
  }
}
