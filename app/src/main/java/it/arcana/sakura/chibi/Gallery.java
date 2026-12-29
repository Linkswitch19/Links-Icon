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

public class Gallery extends Activity {
  static final java.util.concurrent.atomic.AtomicBoolean fetching=new java.util.concurrent.atomic.AtomicBoolean();
  boolean readyApk,active;
  protected void onPause(){active=false;super.onPause();}
  void downloadApp(String project,String v){
    if(!fetching.compareAndSet(false,true))return;
    ProgressDialog progress=new ProgressDialog(this);
    progress.setMessage("Download di Links Icon "+v+"…");progress.setCancelable(false);progress.show();
    new Thread(()->{
      File tmp=new File(getCacheDir(),"Links-App.part.apk");
      String error=null;
      try{
        ApkDownload.get("https://github.com/"+project+"/releases/download/v"+v+"/Links-Icon-"+v+".apk",tmp);
        android.content.pm.PackageManager pm=getPackageManager();
        android.content.pm.PackageInfo apk=pm.getPackageArchiveInfo(tmp.getPath(),android.content.pm.PackageManager.GET_SIGNATURES);
        android.content.pm.PackageInfo self=pm.getPackageInfo(getPackageName(),android.content.pm.PackageManager.GET_SIGNATURES);
        if(apk==null||!getPackageName().equals(apk.packageName)||!v.equals(apk.versionName)
           ||apk.signatures==null||apk.signatures.length==0||!Arrays.equals(apk.signatures,self.signatures))
          throw new IOException("Identità, versione o firma APK non valida");
        getSharedPreferences("studio",0).edit().remove("Links-App.apk").commit();
        if(!tmp.renameTo(new File(getCacheDir(),"Links-App.apk")))throw new IOException("Salvataggio fallito");
      }catch(Exception e){error=e instanceof IOException?e.getMessage():"Verifica APK fallita";if(error==null)error="Download fallito";}
      finally{tmp.delete();fetching.set(false);}
      String failure=error;
      runOnUiThread(()->{
        if(isDestroyed()||isFinishing())return;
        progress.dismiss();
        if(failure!=null){Toast.makeText(this,failure,Toast.LENGTH_LONG).show();return;}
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
      getSharedPreferences("studio",0).edit().putLong("pendingAll",now).putLong("Links-App.apk",now).commit();
      startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(android.net.Uri.parse("content://"+getPackageName()+".export/Links-App.apk"),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }catch(RuntimeException e){Toast.makeText(this,"Installazione non disponibile",Toast.LENGTH_LONG).show();}
  }
  void history(){
    SharedPreferences p=getSharedPreferences("studio",0);
    String repo=p.getBoolean("developer",false)?p.getString("repo",null):null;
    String project=repo==null?"Linkswitch19/Links-Icon":repo.substring(0,repo.lastIndexOf('/'));
    String web="https://github.com/"+project+"/releases";
    Toast.makeText(this,"Caricamento versioni…",Toast.LENGTH_SHORT).show();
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
          labels[i]="v"+v+(order==0?"  ·  installata":order>0?"  ·  aggiornamento":"  ·  precedente");
        }
        runOnUiThread(()->{
          if(isFinishing()||isDestroyed())return;
          new AlertDialog.Builder(this).setTitle("Versioni APK · "+version()+" installata").setItems(labels,(d,i)->{
            String v=versions.get(i);
            new AlertDialog.Builder(this).setTitle("Links Icon "+v).setMessage(project+(Versions.compare(v,version())<0?"\nAndroid normalmente blocca il ritorno a versioni precedenti. Disinstallare l’app cancella i dati locali e la chiave del pack personalizzato.":"\nConferma l’installazione dopo il download."))
              .setPositiveButton("Scarica APK",(x,y)->downloadApp(project,v))
              .setNeutralButton("Note",(x,y)->openRelease(web+"/tag/v"+v)).setNegativeButton("Annulla",null).show();
          }).setNeutralButton("Archivio completo",(d,w)->openRelease(web)).setNegativeButton("Chiudi",null).show();
        });
      }catch(Exception e){runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setMessage("Elenco non disponibile. Aprire le release su GitHub?").setPositiveButton("Apri",(d,w)->openRelease(web)).setNegativeButton("Annulla",null).show();});}
      finally{if(c!=null)c.disconnect();}
    }).start();
  }
  void openRelease(String url){startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)));}
  String version(){
    try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
    catch(Exception e){return "1.15";}
  }
  void checkIcons(boolean manual,boolean releaseFailed){
    android.content.SharedPreferences pref=getSharedPreferences("studio",0);
    if(pref.getBoolean("offlineOnly",false)){
      if(manual)runOnUiThread(()->Toast.makeText(this,releaseFailed?"Verifica APK fallita · icone offline":"App aggiornata · icone offline",Toast.LENGTH_LONG).show());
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
          else new AlertDialog.Builder(this).setTitle("Aggiornamento icone").setMessage("Sincronizzare il catalogo e preparare il pack per Theme Park?")
            .setPositiveButton("Aggiorna",(d,w)->updatePack()).setNegativeButton("Più tardi",null).show();
        }else if(manual)Toast.makeText(this,releaseFailed?"Icone aggiornate · verifica APK fallita":"App e icone aggiornate",Toast.LENGTH_LONG).show();
      });
    }catch(Exception e){if(manual)runOnUiThread(()->Toast.makeText(this,releaseFailed?"Impossibile verificare app e icone":"App aggiornata · catalogo non raggiungibile",Toast.LENGTH_LONG).show());}
  }
  void updates(boolean manual){
    android.content.SharedPreferences prefs=getSharedPreferences("studio",0);
    String repo=prefs.getString("repo",null);
    if(!prefs.getBoolean("developer",false))repo=null;
    if(repo==null)repo="Linkswitch19/Links-Icon/main";
    final String project=repo.substring(0,repo.lastIndexOf('/'));
    String last="release_"+project;
    if(!manual&&System.currentTimeMillis()-prefs.getLong(last,0)<86400000L)return;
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
          if(newer)new AlertDialog.Builder(this).setTitle("Disponibile Links Icon "+tag).setMessage("Da "+project+"\nDopo l’installazione premi Apri. Links Icon prepara automaticamente il pack personalizzato, se presente.")
            .setPositiveButton("Scarica APK",(d,w)->downloadApp(project,tag.substring(1))).setNegativeButton("Più tardi",null).show();
          else if(manual)Toast.makeText(this,"App aggiornata",Toast.LENGTH_SHORT).show();
        });
      }catch(Exception e){checkIcons(manual,true);}
      finally{if(c!=null)c.disconnect();}
    }).start();
  }
  int pink=Ui.ROSE, white=Ui.TEXT, bg=Ui.BG, card=Ui.CARD;
  TextView studioShortcut;
  int cat = 0, pending;
  String[] labels = {
    "Tutte",
    "Sistema",
    "Google e IA",
    "Social",
    "Media e giochi",
    "Servizi",
    "Good Lock",
    "Extra Samsung",
    "Insieme"
  };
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
          && Data.names[i].toLowerCase(Locale.ROOT).contains(q)) items.add(i);
    for (int j = 0; j < 9; j++) {
      chips[j].setBackground(Ui.tap(this,j == cat ? pink : card,22));
      chips[j].setSelected(j==cat);
      chips[j].setTextColor(j == cat ? bg : white);
    }
    count.setText(
        items.size() == 0 ? "Nessun risultato" : items.size()==Data.names.length?items.size()+" icone":items.size()+" di "+Data.names.length+" icone");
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
          ((TextView) tile.getChildAt(1)).setText(Data.names[k]);
          return tile;
        }
      };

  public void onCreate(Bundle state) {
    super.onCreate(state);
    if(state==null)updates(false);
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
    TextView credits = text("Crediti", 14, pink);
    credits.setBackground(Ui.tap(this,card,17));
    credits.setOnClickListener(v -> showCredits());
    actions.addView(credits, dp(64), dp(48));
    bar.addView(actions);

    heading.addView(count, -1, -2);
    root.addView(bar);
    LinearLayout shortcuts=new LinearLayout(this);
    for(int i=0;i<2;i++){
      TextView action=text(i==0?"Apri Theme Park":"Aggiornamenti",15,i==0?bg:pink);
      action.setTypeface(Typeface.create("sans-serif-medium",0));action.setBackground(Ui.tap(this,i==0?pink:card,17));
      if(i==0)action.setOnClickListener(v->{
        Intent launch=getPackageManager().getLaunchIntentForPackage("com.samsung.android.themedesigner");
        if(launch!=null)startActivity(launch);
        else new AlertDialog.Builder(this).setTitle("Come applicare le icone")
          .setMessage("Apri Good Lock → Theme Park → Icone. Crea o modifica un tema, scegli Iconpack → "+(Studio.syncPack(this)?"Links Icon Pack":"Links Icon")+", salva e applica.")
          .setPositiveButton("OK",null).show();
      });
      else action.setOnClickListener(v->{
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(18),dp(8),dp(18),dp(6));
        AlertDialog menu=new AlertDialog.Builder(this).setTitle("Aggiornamenti").setView(l).setNegativeButton("Chiudi",null).create();
        Ui.menuItem(l,R.drawable.ic_links_icon,"Aggiorna tutto","App e icone · "+version(),()->{menu.dismiss();updates(true);});
        if(Studio.packTime(this)>0)Ui.menuItem(l,R.drawable.ic_links_icon,"Aggiorna il pack","Sincronizza e prepara le icone per Theme Park",()->{menu.dismiss();updatePack();});
        Ui.menuItem(l,R.drawable.ic_archivio,"Scegli versione APK","Sfoglia le release disponibili",()->{menu.dismiss();history();});
        menu.show();
      });
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(49),1);
      lp.setMargins(dp(2),dp(12),dp(2),dp(10));shortcuts.addView(action,lp);
    }
    root.addView(shortcuts);
    query = new EditText(this);
    Ui.search(query,"Cerca un’app");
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

  private void showCredits() {
    final String profile = "https://github.com/Linkswitch19";
    LinearLayout panel = new LinearLayout(this);
    panel.setOrientation(LinearLayout.VERTICAL);
    panel.setGravity(Gravity.CENTER);
    panel.setBackgroundColor(Color.TRANSPARENT);
    panel.setPadding(dp(16), dp(18), dp(16), dp(18));
    ImageView emblem = new ImageView(this);
    emblem.setImageResource(R.drawable.arcana);
    panel.addView(emblem, dp(100), dp(100));
    TextView name = text("Links Icon", 24, white);
    name.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
    panel.addView(name);
    TextView version=text("Versione "+version(),16,pink);
    if(getSharedPreferences("studio",0).getBoolean("developer",false)){
      Button studio=new Button(this);studio.setText("Studio sviluppatore");
      studio.setOnClickListener(v->startActivity(new Intent(this,Studio.class)));panel.addView(studio,-1,dp(50));
    }
    int[] taps={0};
    version.setOnClickListener(v->{if(getSharedPreferences("studio",0).getBoolean("developer",false)||++taps[0]==7){taps[0]=0;getSharedPreferences("studio",0).edit().putBoolean("developer",true).apply();Toast.makeText(this,"Modalità sviluppatore attiva",Toast.LENGTH_SHORT).show();startActivity(new Intent(this,Studio.class));}});
    panel.addView(version,-1,dp(48));
    Button check=new Button(this);check.setText("Aggiorna tutto");check.setOnClickListener(v->updates(true));panel.addView(check,-1,dp(50));
    panel.addView(text("Linkswitch19 · 2026", 18, pink), -1, dp(42));
    TextView link = text(profile, 14, white);
    link.setTextIsSelectable(true);
    panel.addView(link);
    Button github = new Button(this);
    github.setText("Apri profilo GitHub");
    github.setAllCaps(false);
    github.setTextColor(bg);
    github.setBackground(box(pink));
    github.setOnClickListener(v -> {
      try {
        startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(profile)));
      } catch (ActivityNotFoundException e) {
        Toast.makeText(this, "Nessun browser disponibile. Puoi copiare il link.", Toast.LENGTH_LONG).show();
      }
    });
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
    lp.topMargin = dp(18);
    panel.addView(github, lp);
    ScrollView scroll = new ScrollView(this);
    scroll.addView(panel);
    new AlertDialog.Builder(this).setTitle("Crediti").setView(scroll)
        .setNegativeButton("Chiudi", null).show();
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
        new AlertDialog.Builder(this).setTitle("Verifica app").setNegativeButton("Chiudi", null);
    if (names.isEmpty())
      ui.setMessage(
          "Nessuna app corrispondente visibile. Se è un collegamento web, può dipendere dal"
              + " browser.");
    else
      ui.setItems(
          names.toArray(new String[0]),
          (dialog, i) -> {
            ComponentName cn = comps.get(i);
            android.content.pm.ShortcutManager sm =
                getSystemService(android.content.pm.ShortcutManager.class);
            if (sm == null || !sm.isRequestPinShortcutSupported()) {
              Toast.makeText(this, "Collegamenti non supportati", 1).show();
              return;
            }
            new AlertDialog.Builder(this)
                .setTitle("Aggiungi alla Home?")
                .setMessage(
                    names.get(i)
                        + "\n\n"
                        + "Crea un collegamento con l’icona chibi. Il menu delle app resta"
                        + " invariato.")
                .setNegativeButton("Annulla", null)
                .setPositiveButton(
                    "Aggiungi",
                    (dd, ww) -> {
                      try {
                        sm.requestPinShortcut(
                            new android.content.pm.ShortcutInfo.Builder(this, "arcana_" + k)
                                .setShortLabel(Data.names[k])
                                .setIcon(
                                    android.graphics.drawable.Icon.createWithResource(
                                        this, Data.ids[k]))
                                .setIntent(Intent.makeMainActivity(cn))
                                .build(),
                            null);
                      } catch (RuntimeException e) {
                        Toast.makeText(this, "Impossibile creare il collegamento", 1).show();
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
            .setTitle(Data.names[k])
            .setMessage("512 × 512   ·   Tocca per cambiare sfondo")
            .setView(img)
            .setNegativeButton("Chiudi", null)
            .setPositiveButton(
                "Salva PNG",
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
        .contains(Data.names[k])) preview.setNeutralButton("Verifica app", (d, w) -> check(k));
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
      Toast.makeText(this, "Salvataggio non riuscito", 1).show();
      return;
    }
    Toast.makeText(this, "PNG salvato", 0).show();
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
    getSharedPreferences("studio",0).edit().remove("pendingAll").apply();
    attempted=true;
    startActivity(new Intent(this,Studio.class).putExtra("refreshPack",true));
  }
  protected void onResume(){
    super.onResume();active=true;
    ApkCleanup.clean(this);
    if(readyApk){installApp();return;}
    boolean custom=Studio.syncPack(this);
    shortcut(getResources().getConfiguration().screenWidthDp);
    if(!attempted&&custom&&PackUpdate.needed(Studio.updated(this,getPackageName()),Studio.packTime(this)))updatePack();
    else if(!custom&&getPackageInfoUpdated()){getSharedPreferences("studio",0).edit().remove("pendingAll").apply();new Thread(()->checkIcons(true,false)).start();}
  }
}
