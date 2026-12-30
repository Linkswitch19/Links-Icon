package it.arcana.sakura.chibi;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class Gallery extends LocalScreen {
  static final java.util.concurrent.atomic.AtomicBoolean fetching=new java.util.concurrent.atomic.AtomicBoolean();
  boolean readyApk,active;
  protected void onPause(){active=false;super.onPause();}
  Dialog downloadDialog;
  protected void onDestroy(){
    if(downloadDialog!=null)downloadDialog.dismiss();
    super.onDestroy();
  }
  void downloadApp(String project,String v){
    if(!fetching.compareAndSet(false,true))return;
    Dialog progress=new Dialog(this,R.style.LinksDialog);
    progress.requestWindowFeature(Window.FEATURE_NO_TITLE);
    progress.setCancelable(false);
    ScrollView scroll=new ScrollView(this);
    LinearLayout box=new LinearLayout(this);
    box.setOrientation(1);box.setGravity(Gravity.CENTER);
    box.setPadding(dp(24),dp(26),dp(24),dp(26));
    ImageView hero=new ImageView(this);hero.setImageResource(R.drawable.arcana);
    box.addView(hero,dp(100),dp(100));
    TextView title=Ui.label(this,"Links Icon · "+v,22,Ui.TEXT);
    title.setPadding(0,dp(10),0,dp(18));box.addView(title);
    ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
    bar.setIndeterminate(true);
    box.addView(bar,-1,dp(14));
    String message=getString(R.string.li_downloading_links_icon_0)+v;
    TextView detail=Ui.label(this,message+"…",14,Ui.ROSE);
    detail.setGravity(Gravity.CENTER);detail.setPadding(0,dp(10),0,0);
    box.addView(detail);
    scroll.addView(box);progress.setContentView(scroll);progress.show();
    progress.getWindow().setLayout(dp(Math.min(390,getResources().getConfiguration().screenWidthDp-32)),-2);
    downloadDialog=progress;
    new Thread(()->{
      File tmp=new File(getCacheDir(),"Links-App.part.apk");
      String error=null;
      try{
        ApkDownload.get("https://github.com/"+project+"/releases/download/v"+v+"/Links-Icon-"+v+".apk",tmp,n->runOnUiThread(()->{
          bar.setIndeterminate(false);bar.setProgress(n);detail.setText(message+" · "+n+"%");
        }));
        runOnUiThread(()->detail.setText(R.string.li_verify_signature));
        android.content.pm.PackageManager pm=getPackageManager();
        android.content.pm.PackageInfo apk=pm.getPackageArchiveInfo(tmp.getPath(),android.content.pm.PackageManager.GET_SIGNATURES);
        android.content.pm.PackageInfo self=pm.getPackageInfo(getPackageName(),android.content.pm.PackageManager.GET_SIGNATURES);
        if(apk==null||!getPackageName().equals(apk.packageName)||!v.equals(apk.versionName)
           ||apk.signatures==null||apk.signatures.length==0||!Arrays.equals(apk.signatures,self.signatures))
          throw new IOException(getString(R.string.li_invalid_apk_identity_version_or_sign_1));
        getSharedPreferences("studio",0).edit().remove("Links-App.apk").commit();
        if(!tmp.renameTo(new File(getCacheDir(),"Links-App.apk")))throw new IOException(getString(R.string.li_could_not_save_2));
        getSharedPreferences("studio",0).edit().putString("downloadVersion",v).commit();
      }catch(Exception e){error=e instanceof IOException?e.getMessage():getString(R.string.li_apk_verification_failed_3);if(error==null)error=getString(R.string.li_download_failed_4);}
      finally{tmp.delete();fetching.set(false);}
      String failure=error;
      runOnUiThread(()->{
        if(isDestroyed()||isFinishing())return;
        progress.dismiss();downloadDialog=null;
        if(failure!=null){Toast.makeText(this,localized(failure),Toast.LENGTH_LONG).show();return;}
        readyApk=true;if(active)installApp();
      });
    }).start();
  }
  void installApp(){
    readyApk=false;
    try{
      if(!getPackageManager().canRequestPackageInstalls()){
        startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+getPackageName())),81);return;
      }
      long now=Studio.updated(this,getPackageName());
      SharedPreferences prefs=getSharedPreferences("studio",0);
      if(!prefs.edit().putString("pendingVersion",prefs.getString("downloadVersion",null))
          .putLong("pendingAll",now).putLong("Links-App.apk",now).commit())throw new IllegalStateException();
      startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(android.net.Uri.parse("content://"+getPackageName()+".export/Links-App.apk"),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }catch(RuntimeException e){getSharedPreferences("studio",0).edit().remove("pendingAll").remove("pendingVersion").apply();Toast.makeText(this,getString(R.string.li_installation_unavailable_5),Toast.LENGTH_LONG).show();}
  }
  void notices(boolean manual){
    SharedPreferences p=getSharedPreferences("releaseNotices",0);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED
        &&(!p.getBoolean("asked",false)||(manual&&shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS)))){
      p.edit().putBoolean("asked",true).apply();
      requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},701);
    }else if(manual){
      boolean appOn=getSystemService(NotificationManager.class).areNotificationsEnabled();
      Intent i=new Intent(appOn?android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS:android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
      i.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,getPackageName());
      if(appOn)i.putExtra(android.provider.Settings.EXTRA_CHANNEL_ID,ReleaseJob.CHANNEL);
      startActivity(i);
    }
  }
  void chooseLanguage(){
    String[] codes={"auto","it","en"};
    String current=getSharedPreferences("appearance",0).getString("language","auto");
    new AlertDialog.Builder(this).setTitle(getString(R.string.li_language_260))
      .setSingleChoiceItems(new String[]{getString(R.string.li_system_default_261),"Italiano","English"},Arrays.asList(codes).indexOf(current),(d,n)->{
        d.dismiss();
        if(!codes[n].equals(current)){
          getSharedPreferences("appearance",0).edit().putString("language",codes[n]).apply();
          recreate();
        }
      }).setNegativeButton(getString(R.string.li_cancel_16),null).show();
  }
  void history(){
    SharedPreferences p=getSharedPreferences("studio",0);
    String repo=p.getBoolean("developer",false)?p.getString("repo",null):null;
    String project=repo==null?"Linkswitch19/Links-Icon":repo.substring(0,repo.lastIndexOf('/'));
    String web="https://github.com/"+project+"/releases";
    Toast.makeText(this,getString(R.string.li_loading_versions_6),Toast.LENGTH_SHORT).show();
    new Thread(()->{
      java.net.HttpURLConnection c=null;
      try{
        c=(java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/"+project+"/releases?per_page=100").openConnection();
        c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setRequestProperty("User-Agent","Links-Icon");
        List<String> versions=Versions.list(new org.json.JSONArray(new String(Pack.bytes(c.getInputStream(),5000000),"UTF-8")));
        if(versions.isEmpty())throw new IOException();
        String[] labels=new String[versions.size()];
        for(int i=0;i<labels.length;i++){
          String v=versions.get(i);int order=Versions.compare(v,version());
          labels[i]="v"+v+(order==0?getString(R.string.li_installed_7):order>0?getString(R.string.li_update_8):getString(R.string.li_previous_9));
        }
        runOnUiThread(()->{
          if(isFinishing()||isDestroyed())return;
          new AlertDialog.Builder(this).setTitle(getString(R.string.li_apk_versions_10)+version()+getString(R.string.li_installed_11)).setItems(labels,(d,i)->{
            String v=versions.get(i);
            new AlertDialog.Builder(this).setTitle("Links Icon "+v).setMessage(project+(Versions.compare(v,version())<0?getString(R.string.li_nandroid_usually_blocks_downgrades_u_12):getString(R.string.li_nconfirm_installation_after_the_down_13)))
              .setPositiveButton(getString(R.string.li_download_apk_14),(x,y)->downloadApp(project,v))
              .setNeutralButton(getString(R.string.li_release_notes_15),(x,y)->openRelease(web+"/tag/v"+v)).setNegativeButton(getString(R.string.li_cancel_16),null).show();
          }).setNeutralButton(getString(R.string.li_all_releases_17),(d,w)->openRelease(web)).setNegativeButton(getString(R.string.li_close_18),null).show();
        });
      }catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setMessage(getString(R.string.li_list_unavailable_open_github_release_19)).setPositiveButton(getString(R.string.li_open_20),(d,w)->openRelease(web)).setNegativeButton(getString(R.string.li_cancel_16),null).show();});}
      finally{if(c!=null)c.disconnect();}
    }).start();
  }
  void openRelease(String url){startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}
  String version(){
    try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
    catch(Exception e){return "1.23";}
  }
  void checkIcons(boolean manual,boolean releaseFailed){
    android.content.SharedPreferences pref=getSharedPreferences("studio",0);
    if(pref.getBoolean("offlineOnly",false)){
      if(manual)runOnUiThread(()->Toast.makeText(this,releaseFailed?getString(R.string.li_apk_check_failed_offline_icons_21):getString(R.string.li_app_up_to_date_offline_icons_22),Toast.LENGTH_LONG).show());
      return;
    }
    try{
      String repo=pref.getString("repo","Linkswitch19/Links-Icon/main");
      byte[] remote=Studio.fetch("https://raw.githubusercontent.com/"+repo+"/app/src/main/assets/index.json",2000000);
      String current=Studio.packTime(this)>0?pref.getString("installedIndex",""):Studio.hash(Pack.bytes(getAssets().open("index.json"),2000000));
      boolean changed=!Studio.hash(remote).equals(current);
      runOnUiThread(()->{
        if(isFinishing()||isDestroyed()||attempted&&!manual||!hasWindowFocus()&&!manual)return;
        if(changed){
          if(manual)updatePack();
          else new AlertDialog.Builder(this).setTitle(getString(R.string.li_icon_update_23)).setMessage(getString(R.string.li_sync_the_catalog_and_prepare_the_pac_24))
            .setPositiveButton(getString(R.string.li_update_25),(d,w)->updatePack()).setNegativeButton(getString(R.string.li_later_26),null).show();
        }else if(manual && !releaseFailed && creditsStatus!=null){
          creditsStatus.setText("✓ "+getString(R.string.li_app_and_icons_up_to_date_28));
          creditsStatus.setTextColor(0xff99e4bc);
        }else if(manual)Toast.makeText(this,releaseFailed?getString(R.string.li_icons_up_to_date_apk_check_failed_27):getString(R.string.li_app_and_icons_up_to_date_28),Toast.LENGTH_LONG).show();
      });
    }catch(Exception e){if(manual)runOnUiThread(()->Toast.makeText(this,releaseFailed?getString(R.string.li_could_not_check_the_app_or_icons_29):getString(R.string.li_app_up_to_date_catalog_unavailable_30),Toast.LENGTH_LONG).show());}
  }
  void updates(boolean manual){
    if(manual && creditsStatus!=null){
      creditsStatus.setTextColor(Ui.MUTED);
      creditsStatus.setText(getString(R.string.li_app_and_icons_52)+version());
    }
    if(manual)Toast.makeText(this,getString(R.string.li_checking_for_updates_266),Toast.LENGTH_SHORT).show();
    android.content.SharedPreferences prefs=getSharedPreferences("studio",0);
    String repo=prefs.getString("repo",null);
    if(!prefs.getBoolean("developer",false))repo=null;
    if(repo==null)repo="Linkswitch19/Links-Icon/main";
    final String project=repo.substring(0,repo.lastIndexOf('/'));
    String last="release_"+project;
    if(!manual&&!ReleaseJob.reserve(this,project))return;
    new Thread(()->{
      java.net.HttpURLConnection c=null;
      try{
        c=(java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/"+project+"/releases/latest").openConnection();
        c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setRequestProperty("User-Agent","Links-Icon");
        if(c.getResponseCode()!=200)throw new IOException();
        org.json.JSONObject obj=new org.json.JSONObject(new String(Pack.bytes(c.getInputStream(),1000000),"UTF-8"));
        String tag=obj.getString("tag_name");
        if(!tag.matches("v[0-9]+[.][0-9]+([.][0-9]+)?"))throw new IOException();
        org.json.JSONArray assets=obj.getJSONArray("assets");boolean apk=false;
        for(int i=0;i<assets.length();i++)if(assets.getJSONObject(i).getString("name").equals("Links-Icon-"+tag.substring(1)+".apk"))apk=true;
        if(!apk)throw new IOException();
        String[] now=(version()+".0").split("[.]"),next=(tag.substring(1)+".0").split("[.]");
        int cmp=0;
        for(int i=0;i<3&&cmp==0;i++)cmp=Integer.compare(Integer.parseInt(next[i]),Integer.parseInt(now[i]));
        boolean newer=cmp>0;
        prefs.edit().putLong(last,System.currentTimeMillis()).apply();
        if(!newer){checkIcons(manual,false);return;}
        runOnUiThread(()->{
          if(isFinishing()||isDestroyed())return;
          if(newer)new AlertDialog.Builder(this).setTitle(getString(R.string.li_links_icon_available_31)+tag).setMessage(getString(R.string.li_from_32)+project+getString(R.string.li_ntap_open_after_installation_links_i_33))
            .setPositiveButton(getString(R.string.li_download_apk_14),(d,w)->downloadApp(project,tag.substring(1))).setNegativeButton(getString(R.string.li_later_26),null).show();
          else if(manual)Toast.makeText(this,getString(R.string.li_app_up_to_date_34),Toast.LENGTH_SHORT).show();
        });
      }catch(Exception e){checkIcons(manual,true);}
      finally{if(c!=null)c.disconnect();}
    }).start();
  }
  int pink=Ui.ROSE, white=Ui.TEXT, bg=Ui.BG, card=Ui.CARD;
  TextView studioShortcut;
  int cat = 0, pending;
  String[] labels;
  void initLabels(){labels=new String[]{
    getString(R.string.li_all_35),
    getString(R.string.li_system_36),
    getString(R.string.li_google_ai_37),
    "Social",
    getString(R.string.li_media_games_38),
    getString(R.string.li_services_39),
    "Good Lock",
    getString(R.string.li_samsung_extras_40),
    getString(R.string.li_together_41)
  };}
  ArrayList<Integer> items = new ArrayList<>();
  TextView[] chips = new TextView[9];
  TextView count;
  EditText query;
  GridView grid;
  LruCache<Integer, Bitmap> cache = new LruCache<>(100);

  int dp(int x) {
    return Math.round(getResources().getDisplayMetrics().density * x);
  }

  GradientDrawable box(int c) {
    GradientDrawable b = new GradientDrawable();
    b.setColor(c);
    b.setCornerRadius(dp(18));
    return b;
  }

  TextView text(String s, int size, int c) {
    TextView v = new TextView(this);
    v.setText(s);
    v.setTextColor(c);
    v.setTextSize(size);
    v.setGravity(Gravity.CENTER);
    return v;
  }

  void filter() {
    String q = query.getText().toString().trim().toLowerCase(Locale.ROOT);
    items.clear();
    for (int i = 0; i < Data.names.length; i++)
      if ((cat == 0
              || Data.cats[i] == cat
              || (cat == 8
                  && Arrays.asList(
                          R.drawable.ic_amazon_shopping,
                          R.drawable.ic_archivio,
                          R.drawable.ic_bixby,
                          R.drawable.ic_discord,
                          R.drawable.ic_firefox,
                          R.drawable.ic_github,
                          R.drawable.ic_nice_catch,
                          R.drawable.ic_revanced_manager,
                          R.drawable.ic_smartthings,
                          R.drawable.ic_samsung_members,
                          R.drawable.ic_reddit)
                      .contains(Data.ids[i])))
          && (Data.names[i].toLowerCase(Locale.ROOT).contains(q)||localized(Data.names[i]).toLowerCase(Locale.ROOT).contains(q))) items.add(i);
    for (int j = 0; j < 9; j++) {
      chips[j].setBackground(Ui.tap(this,j == cat ? pink : card,22));
      chips[j].setSelected(j==cat);
      chips[j].setTextColor(j == cat ? bg : white);
    }
    count.setText(
        items.size() == 0 ? getString(R.string.li_no_results_42) : items.size()==Data.names.length?items.size()+getString(R.string.li_icons_43):items.size()+getString(R.string.li_of_44)+Data.names.length+getString(R.string.li_icons_43));
    adapter.notifyDataSetChanged();
    grid.setSelection(0);
  }

  BaseAdapter adapter =
      new BaseAdapter() {
        public int getCount() {
          return items.size();
        }

        public Integer getItem(int i) {
          return items.get(i);
        }

        public long getItemId(int i) {
          return items.get(i);
        }

        public View getView(int i, View old, ViewGroup parent) {
          LinearLayout tile = (LinearLayout) old;
          if (tile == null) {
            tile = new LinearLayout(Gallery.this);
            tile.setOrientation(1);
            tile.setGravity(17);
            tile.setBackground(Ui.surface(Gallery.this,card,22));tile.setPadding(dp(6),dp(10),dp(6),dp(3));
            tile.addView(new ImageView(Gallery.this), -1, dp(94));
            TextView t = text("", 12, white);
            t.setTypeface(Typeface.create("sans-serif-medium",0));t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            tile.addView(t, -1, dp(40));
          }
          int k = items.get(i);
          Bitmap b = cache.get(k);
          if (b == null) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inSampleSize = 2;
            b = BitmapFactory.decodeResource(getResources(), Data.ids[k], o);
            cache.put(k, b);
          }
          ((ImageView) tile.getChildAt(0)).setImageBitmap(b);
          ((TextView) tile.getChildAt(1)).setText(localized(Data.names[k]));
          return tile;
        }
      };

  public void onCreate(Bundle state) {
    super.onCreate(state);initLabels();
    ReleaseJob.channel(this);
    ReleaseJob.schedule(this);
    if(this instanceof ReleaseTap){
      attempted=true;
      String v=getIntent().getStringExtra("release");
      String project=ReleaseJob.project(this);
      if(state==null&&project.equals(getIntent().getStringExtra("project"))&&v!=null&&Versions.compare(v,version())>0)
        downloadApp(project,v);
      else if(state==null)updates(true);
    }else if(state==null&&!ApkCleanup.pending(this))updates(false);
    if (state != null) {
      pending = state.getInt("pending");
      cat = state.getInt("cat");
    }
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(1);
    root.setBackgroundColor(bg);
    root.setPadding(dp(12), dp(8), dp(12), 0);
    FrameLayout frame = new FrameLayout(this);
    frame.setBackgroundColor(bg);
    frame.setFitsSystemWindows(true);
    frame.addView(root);
    setContentView(frame);
    LinearLayout bar = new LinearLayout(this);
    bar.setGravity(16);
    ImageView logo = new ImageView(this);
    logo.setImageResource(R.drawable.arcana);
    bar.addView(logo, dp(56), dp(56));
    TextView title = text("Links Icon", 23, white);
    title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
    LinearLayout heading = new LinearLayout(this);
    heading.setOrientation(LinearLayout.VERTICAL);
    heading.setPadding(dp(12),0,0,0);title.setGravity(Gravity.START);heading.addView(title,-1,-2);

    bar.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
    count = text("", 13, Ui.MUTED);count.setGravity(Gravity.START);
    LinearLayout actions = new LinearLayout(this);
    actions.setOrientation(LinearLayout.HORIZONTAL);
    studioShortcut=text("Studio",14,pink);studioShortcut.setBackground(Ui.tap(this,card,17));
    studioShortcut.setOnClickListener(v->startActivity(new Intent(this,Studio.class)));
    LinearLayout.LayoutParams st=new LinearLayout.LayoutParams(dp(66),dp(48));st.setMarginEnd(dp(6));actions.addView(studioShortcut,st);
    TextView credits = text(getString(R.string.li_credits_45), 14, pink);
    credits.setBackground(Ui.tap(this,card,17));
    credits.setOnClickListener(v -> showCredits());
    actions.addView(credits, dp(64), dp(48));
    bar.addView(actions);

    heading.addView(count, -1, -2);
    root.addView(bar);
    LinearLayout shortcuts=new LinearLayout(this);
    for(int i=0;i<2;i++){
      TextView action=text(i==0?getString(R.string.li_open_theme_park_46):getString(R.string.li_updates_47),15,i==0?bg:pink);
      action.setTypeface(Typeface.create("sans-serif-medium",0));action.setBackground(Ui.tap(this,i==0?pink:card,17));
      if(i==0)action.setOnClickListener(v->{
        Intent launch=getPackageManager().getLaunchIntentForPackage("com.samsung.android.themedesigner");
        if(launch!=null)startActivity(launch);
        else new AlertDialog.Builder(this).setTitle(getString(R.string.li_how_to_apply_icons_48))
          .setMessage(getString(R.string.li_open_good_lock_theme_park_icons_crea_49)+(Studio.syncPack(this)?"Links Icon Pack":"Links Icon")+getString(R.string.li_save_and_apply_50))
          .setPositiveButton("OK",null).show();
      });
      else action.setOnClickListener(v->{
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(18),dp(8),dp(18),dp(6));
        AlertDialog menu=new AlertDialog.Builder(this).setTitle(getString(R.string.li_updates_47)).setView(l).setNegativeButton(getString(R.string.li_close_18),null).create();
        Ui.menuItem(l,R.drawable.ic_links_icon,getString(R.string.li_update_all_51),getString(R.string.li_app_and_icons_52)+version(),()->{menu.dismiss();updates(true);});
        if(Studio.packTime(this)>0)Ui.menuItem(l,R.drawable.ic_links_icon,getString(R.string.li_update_icon_pack_53),getString(R.string.li_sync_and_prepare_icons_for_theme_par_54),()->{menu.dismiss();updatePack();});
        Ui.menuItem(l,R.drawable.ic_archivio,getString(R.string.li_choose_apk_version_55),getString(R.string.li_browse_available_releases_56),()->{menu.dismiss();history();});
        Ui.menuItem(l,R.drawable.ic_links_icon,getString(R.string.li_notices),getString(ReleaseJob.enabled(this)?R.string.li_notices_on:R.string.li_notices_off),()->{menu.dismiss();notices(true);});
        menu.show();
      });
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(49),1);
      lp.setMargins(dp(2),dp(12),dp(2),dp(10));shortcuts.addView(action,lp);
    }
    root.addView(shortcuts);
    query = new EditText(this);
    Ui.search(query,getString(R.string.li_search_apps_57));
    query.setHintTextColor(0xffcbafc3);
    query.setTextColor(white);
    query.setSingleLine();

    query.setPadding(dp(16), 0, dp(12), 0);
    query.setId(123);
    root.addView(query, -1, dp(48));
    HorizontalScrollView scroll = new HorizontalScrollView(this);
    LinearLayout row = new LinearLayout(this);
    scroll.addView(row);
    scroll.setHorizontalScrollBarEnabled(false);
    for (int j = 0; j < 9; j++) {
      final int k = j;
      TextView v = chips[j] = text(labels[j], 14, white);
      v.setPadding(dp(15), 0, dp(15), 0);
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(40));
      lp.setMargins(0, dp(10), dp(6), dp(10));
      row.addView(v, j == 8 ? 1 : -1, lp);
      v.setOnClickListener(
          x -> {
            cat = k;
            filter();
          });
    }
    root.addView(scroll, -1, dp(60));
    grid = new GridView(this);
    grid.setNumColumns(GridView.AUTO_FIT);
    grid.setColumnWidth(dp(99));
    grid.setVerticalScrollBarEnabled(false);grid.setPadding(0,0,0,dp(14));grid.setClipToPadding(false);
    grid.setHorizontalSpacing(dp(7));
    grid.setVerticalSpacing(dp(8));
    grid.setAdapter(adapter);
    grid.setOnItemClickListener((p, v, i, id) -> show(items.get(i)));
    root.addView(grid, -1, 0);
    grid.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
    query.addTextChangedListener(
        new TextWatcher() {
          public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

          public void onTextChanged(CharSequence s, int a, int b, int c) {}

          public void afterTextChanged(Editable s) {
            filter();
          }
        });
    filter();
  }

  private TextView creditsStatus;

  private void showCredits() {
    Dialog dialog=new Dialog(this,R.style.LinksDialog);
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout body=new LinearLayout(this);
    body.setOrientation(1);
    body.setPadding(dp(16),dp(8),dp(16),dp(16));
    LinearLayout bar=new LinearLayout(this);
    bar.setGravity(Gravity.CENTER_VERTICAL);
    bar.addView(Ui.label(this,getString(R.string.li_credits_45),18,Ui.TEXT),new LinearLayout.LayoutParams(0,-2,1));
    TextView close=Ui.label(this,"×",26,Ui.ROSE);
    close.setGravity(Gravity.CENTER);
    close.setBackground(Ui.tap(this,0x10ffffff,24));
    close.setContentDescription(getString(R.string.li_close_18));
    close.setOnClickListener(v->dialog.dismiss());
    bar.addView(close,dp(48),dp(48));
    body.addView(bar,-1,-2);
    ScrollView scroll=new ScrollView(this);
    LinearLayout panel=new LinearLayout(this);
    panel.setOrientation(1);
    panel.setGravity(Gravity.CENTER_HORIZONTAL);
    scroll.addView(panel);
    body.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
    ImageView emblem=new ImageView(this);
    emblem.setImageResource(R.drawable.arcana);
    panel.addView(emblem,dp(84),dp(84));
    TextView name=Ui.label(this,"Links Icon",23,Ui.TEXT);
    name.setTypeface(Typeface.DEFAULT_BOLD);
    panel.addView(name);
    TextView version=Ui.label(this,getString(R.string.li_version_58)+version(),15,Ui.ROSE);
    version.setGravity(Gravity.CENTER);
    version.setMinHeight(dp(48));
    int[] taps={0};
    version.setOnClickListener(v->{if(!getSharedPreferences("studio",0).getBoolean("developer",false)&&++taps[0]==7){getSharedPreferences("studio",0).edit().putBoolean("developer",true).apply();Toast.makeText(this,getString(R.string.li_developer_mode_enabled_60),Toast.LENGTH_SHORT).show();recreate();}});
    panel.addView(version,-1,-2);
    String lang=getSharedPreferences("appearance",0).getString("language","auto");
    Ui.menuItem(panel,R.drawable.ic_impostazioni,getString(R.string.li_language_260),
        "it".equals(lang)?"Italiano":"en".equals(lang)?"English":getString(R.string.li_system_default_261),this::chooseLanguage);
    creditsStatus=Ui.menuItem(panel,R.drawable.ic_links_icon,getString(R.string.li_update_all_51),
        getString(R.string.li_app_and_icons_52)+version(),()->updates(true));
    String profile="https://github.com/Linkswitch19";
    Ui.menuItem(panel,R.drawable.ic_github,"Linkswitch19 · 2026",getString(R.string.li_open_github_profile_61),()->{
      try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(profile)));}
      catch(ActivityNotFoundException e){new AlertDialog.Builder(this).setMessage(profile).setPositiveButton(android.R.string.ok,null).show();}
    });
    if(getSharedPreferences("studio",0).getBoolean("developer",false)){
      Ui.menuItem(panel,R.drawable.ic_galleria,getString(R.string.li_developer_studio_59),"",()->{
        dialog.dismiss();startActivity(new Intent(this,Studio.class));
      });
    }
    dialog.setOnDismissListener(d->creditsStatus=null);
    dialog.setContentView(body);
    dialog.show();
    int width=getResources().getConfiguration().screenWidthDp;
    dialog.getWindow().setLayout(dp(Math.min(412,width-32)),-2);
  }

  void check(final int k) {
    String term =
        Data.names[k].equals("Amazon Luna")
            ? "luna"
            : Data.names[k].equals("Samsung Shop")
                ? "shop"
                : Data.names[k].equals("Smart Switch")
                    ? "smart switch"
                    : Data.names[k].equals("NotebookLM") ? "notebook" : "meet";
    android.content.pm.PackageManager pm = getPackageManager();
    ArrayList<String> names = new ArrayList<>();
    ArrayList<ComponentName> comps = new ArrayList<>();
    for (android.content.pm.ResolveInfo a :
        pm.queryIntentActivities(
            new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
      String label = a.loadLabel(pm).toString();
      if (label.toLowerCase(Locale.ROOT).contains(term)) {
        ComponentName cn = new ComponentName(a.activityInfo.packageName, a.activityInfo.name);
        names.add(label + "\n" + cn.flattenToString());
        comps.add(cn);
      }
    }
    AlertDialog.Builder ui =
        new AlertDialog.Builder(this).setTitle(getString(R.string.li_check_app_63)).setNegativeButton(getString(R.string.li_close_18), null);
    if (names.isEmpty())
      ui.setMessage(
          getString(R.string.li_no_matching_app_found_web_shortcuts__64)
              + getString(R.string.li_browser_65));
    else
      ui.setItems(
          names.toArray(new String[0]),
          (dialog, i) -> {
            ComponentName cn = comps.get(i);
            android.content.pm.ShortcutManager sm =
                getSystemService(android.content.pm.ShortcutManager.class);
            if (sm == null || !sm.isRequestPinShortcutSupported()) {
              Toast.makeText(this, getString(R.string.li_shortcuts_unavailable_66), 1).show();
              return;
            }
            new AlertDialog.Builder(this)
                .setTitle(getString(R.string.li_add_to_home_screen_67))
                .setMessage(
                    names.get(i)
                        + "\n\n"
                        + getString(R.string.li_create_a_shortcut_with_the_chibi_ico_68)
                        + getString(R.string.li_unchanged_69))
                .setNegativeButton(getString(R.string.li_cancel_16), null)
                .setPositiveButton(
                    getString(R.string.li_add_70),
                    (dd, ww) -> {
                      try {
                        sm.requestPinShortcut(
                            new android.content.pm.ShortcutInfo.Builder(this, "arcana_" + k)
                                .setShortLabel(localized(Data.names[k]))
                                .setIcon(
                                    android.graphics.drawable.Icon.createWithResource(
                                        this, Data.ids[k]))
                                .setIntent(Intent.makeMainActivity(cn))
                                .build(),
                            null);
                      } catch (RuntimeException e) {
                        Toast.makeText(this, getString(R.string.li_could_not_create_shortcut_71), 1).show();
                      }
                    })
                .show();
          });
    ui.show();
  }

  void show(int k) {
    ImageView img = new ImageView(this);
    img.setImageResource(Data.ids[k]);
    img.setAdjustViewBounds(true);
    img.setMaxHeight(Math.min(dp(370), getResources().getDisplayMetrics().heightPixels / 2));
    img.setBackgroundColor(bg);
    img.setOnClickListener(
        v -> {
          v.setSelected(!v.isSelected());
          v.setBackgroundColor(v.isSelected() ? white : bg);
        });
    AlertDialog.Builder preview =
        new AlertDialog.Builder(this)
            .setTitle(localized(Data.names[k]))
            .setMessage(getString(R.string.li_512_512_tap_to_change_background_72))
            .setView(img)
            .setNegativeButton(getString(R.string.li_close_18), null)
            .setPositiveButton(
                getString(R.string.li_save_png_73),
                (d, w) -> {
                  pending = k;
                  startActivityForResult(
                      new Intent(Intent.ACTION_CREATE_DOCUMENT)
                          .addCategory(Intent.CATEGORY_OPENABLE)
                          .setType("image/png")
                          .putExtra(Intent.EXTRA_TITLE, Data.names[k] + ".png"),
                      7);
                });
    if (Arrays.asList("Amazon Luna", "Samsung Shop", "Smart Switch", "Meet", "NotebookLM")
        .contains(Data.names[k])) preview.setNeutralButton(getString(R.string.li_check_app_63), (d, w) -> check(k));
    preview.show();
  }

  protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putInt("pending", pending);
    b.putInt("cat", cat);
  }

  protected void onActivityResult(int r, int c, Intent d) {
    super.onActivityResult(r, c, d);
    if(r==81){readyApk=getPackageManager().canRequestPackageInstalls();if(!readyApk)new File(getCacheDir(),"Links-App.apk").delete();return;}
    if (r != 7 || c != RESULT_OK || d == null) return;
    try (InputStream in = getResources().openRawResource(Data.ids[pending]);
        OutputStream out = getContentResolver().openOutputStream(d.getData())) {
      byte[] b = new byte[16384];
      int n;
      while ((n = in.read(b)) > 0) out.write(b, 0, n);
    } catch (Exception e) {
      Toast.makeText(this, getString(R.string.li_save_failed_74), 1).show();
      return;
    }
    Toast.makeText(this, getString(R.string.li_png_saved_75), 0).show();
  }
  void shortcut(int width){
    boolean enabled=getSharedPreferences("studio",0).getBoolean("developer",false);
    studioShortcut.setVisibility(enabled&&width>=355?View.VISIBLE:View.GONE);
  }
  public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);shortcut(c.screenWidthDp);}
  boolean getPackageInfoUpdated(){
    try{android.content.pm.PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);
      long previous=getSharedPreferences("studio",0).getLong("pendingAll",0);return previous>0&&p.lastUpdateTime>previous;}
    catch(Exception e){return false;}
  }
  boolean attempted;
  void updatePack(){
    getSharedPreferences("studio",0).edit().remove("pendingAll").remove("pendingVersion").apply();
    attempted=true;
    startActivity(new Intent(this,PackProgress.class));
  }
  protected void onResume(){
    super.onResume();active=true;
    ApkCleanup.clean(this);
    if(readyApk){installApp();return;}
    if(this instanceof ReleaseTap)return;
    boolean resumeUpdate=ApkCleanup.pending(this);
    if(resumeUpdate)getSystemService(NotificationManager.class).cancel(ApkCleanup.FINISH);
    if(!resumeUpdate&&Build.VERSION.SDK_INT>=33&&!getSharedPreferences("releaseNotices",0).getBoolean("asked",false)&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){notices(false);return;}
    boolean custom=Studio.syncPack(this);
    shortcut(getResources().getConfiguration().screenWidthDp);
    if(!attempted&&custom&&PackUpdate.needed(Studio.updated(this,getPackageName()),Studio.packTime(this)))updatePack();
    else if(resumeUpdate){getSharedPreferences("studio",0).edit().remove("pendingAll").remove("pendingVersion").apply();new Thread(()->checkIcons(true,false)).start();}
  }
}
