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

public class Studio extends Activity {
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
    super.onConfigurationChanged(c);adapt(c.screenWidthDp,c.screenHeightDp);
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
    work(()->{
      String repo=prefs.getString("repo","Linkswitch19/Links-Icon/main");
      if(!prefs.getBoolean("offlineOnly",false))download(repo);
      load();
      FolderWidget.refresh(this);
      build();
    },this::install);
    info.setText("Aggiornamento delle icone…");
  }
  void installed(){
    prefs.edit().putString("installedIndex",prefs.getString("builtIndex","")).apply();
    ApkCleanup.clean(this);
    syncPack(this);
    new AlertDialog.Builder(this).setTitle("Pack aggiornato")
      .setMessage("Se vedi ancora le vecchie icone, riseleziona Links Icon Pack e riapplica il tema in Theme Park.")
      .setPositiveButton("Apri Theme Park",(d,w)->{
        Intent launch=getPackageManager().getLaunchIntentForPackage("com.samsung.android.themedesigner");
        if(launch!=null)startActivity(launch);else message("Apri Good Lock → Theme Park → Icone.");
      }).setNegativeButton("Fine",(d,w)->finish()).show();
  }
  void checkInstall(long before,int retries){
    if(!foreground||isFinishing()||isDestroyed()||installing!=before)return;
    if(PackUpdate.completed(before,packTime(this))){
      installing=-1;installed();
    }else if(retries>0)info.postDelayed(()->checkInstall(before,retries-1),500);
    else{
      installing=-1;
      new AlertDialog.Builder(this).setTitle("Installazione non confermata")
        .setMessage("Il pacchetto è pronto. Puoi riaprire la conferma di Android senza rigenerarlo.")
        .setPositiveButton("Riprova",(d,w)->install()).setNegativeButton("Più tardi",null).show();
    }
  }
  int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
  Button button(LinearLayout parent,String name,Runnable action){
    Button b=new Button(this);b.setText(name);b.setAllCaps(false);
    boolean primary=name.startsWith("＋")||name.startsWith("Genera");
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
    FrameLayout frame=new FrameLayout(this);frame.setFitsSystemWindows(true);frame.setBackgroundColor(Ui.BG);
    body=new LinearLayout(this);body.setPadding(dp(12),dp(6),dp(12),dp(8));frame.addView(body);setContentView(frame);
    controls=new ScrollView(this);controls.setVerticalScrollBarEnabled(false);body.addView(controls);
    panel=new LinearLayout(this);panel.setOrientation(1);controls.addView(panel);
    LinearLayout head=line();head.setGravity(Gravity.CENTER_VERTICAL);
    TextView back=Ui.label(this,"‹",32,Ui.ROSE);back.setGravity(Gravity.CENTER);back.setContentDescription("Indietro");
    back.setOnClickListener(v->finish());head.addView(back,dp(42),dp(52));
    LinearLayout titles=new LinearLayout(this);titles.setOrientation(1);titles.addView(Ui.label(this,"Studio",23,Ui.TEXT));
    info=Ui.label(this,"",13,Ui.MUTED);titles.addView(info);head.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
    ImageView badge=new ImageView(this);badge.setImageResource(R.drawable.arcana);head.addView(badge,dp(52),dp(52));
    LinearLayout l=line();button(l,"＋ App",this::choose);button(l,"Dimensioni",this::size);button(l,"Catalogo",this::sync);
    if(prefs.getBoolean("developer",false)){dev=new Developer(this);LinearLayout actions=line();button(actions,"Crea icona",dev::prompt);button(actions,"Studio e GitHub",dev::menu);}
    content=new LinearLayout(this);content.setOrientation(1);body.addView(content);
    search=new EditText(this);Ui.search(search,"Cerca tra le icone");content.addView(search,-1,-2);
    list=new ListView(this);list.setDivider(new android.graphics.drawable.ColorDrawable(0));list.setDividerHeight(dp(6));
    list.setSelector(new android.graphics.drawable.ColorDrawable(0x20ffffff));list.setDrawSelectorOnTop(true);
    list.setPadding(0,dp(8),0,dp(8));list.setClipToPadding(false);content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
    TextView empty=Ui.label(this,"Nessuna icona trovata. Prova con ＋ App",15,Ui.MUTED);empty.setGravity(Gravity.CENTER);
    content.addView(empty,new LinearLayout.LayoutParams(-1,0,1));list.setEmptyView(empty);
    LinearLayout foot=new LinearLayout(this);content.addView(foot,-1,-2);
    button(foot,"Genera e installa il pack",()->work(this::build,this::install));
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
    if(b!=null)installing=b.getLong("installing",-1);
    if(getIntent().getBooleanExtra("refreshPack",false)){
      if(installing<0&&(b==null||b.getBoolean("rebuild",false)))updatePack();
      return;
    }
    String repo=prefs.getString("repo",null);if(repo!=null&&System.currentTimeMillis()-prefs.getLong("last",0)>86400000L)work(()->download(repo),()->{});
  }
  String local()throws Exception{return new String(Pack.bytes(getAssets().open("index.json"),2000000),"UTF-8");}
  Set<String> lunaLaunchers(){
    Set<String> result=new LinkedHashSet<>();
    PackageManager pm=getPackageManager();
    Intent intent=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    for(ResolveInfo app:pm.queryIntentActivities(intent,0)){
      String pkg=app.activityInfo.packageName;
      if(pkg.startsWith("org.chromium.webapk.")&&Luna.matches(pkg,String.valueOf(app.loadLabel(pm))))
        result.add(pkg+"/"+app.activityInfo.name);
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
    throw new IOException("PNG mancante per "+id+". Sincronizza il catalogo o importa di nuovo il PNG.");
  }
  void refresh(){
    keys.clear();int n=0;
    for(String id:rows.keySet()){
      if(enabled(id))n++;
      if(rows.get(id).optString("name").toLowerCase().contains(search.getText().toString().toLowerCase()))keys.add(id);
    }
    info.setText(n+" di "+rows.size()+" icone  ·  "+scale()+"%");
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
        String label=rows.get(id).optString("name");
        LinearLayout text=new LinearLayout(Studio.this);text.setOrientation(1);text.setPadding(dp(12),0,dp(4),0);
        text.addView(Ui.label(Studio.this,label,16,Ui.TEXT));
        boolean custom=prefs.contains("custom"+id);
        text.addView(Ui.label(Studio.this,custom?"Modifica locale":enabled(id)?"Nel pack":"Esclusa",12,custom?Ui.ROSE:Ui.MUTED));
        l.addView(text,new LinearLayout.LayoutParams(0,-2,1));
        CheckBox c=new CheckBox(Studio.this);c.setChecked(enabled(id));c.setEnabled(!busy);c.setFocusable(false);
        c.setContentDescription("Includi "+label);c.setMinWidth(dp(48));c.setMinHeight(dp(48));
        c.setOnClickListener(v->{if(!busy){int pos=list.getFirstVisiblePosition();prefs.edit().putBoolean("on"+id,c.isChecked()).apply();refresh();list.setSelection(pos);}});
        l.addView(c);return l;
      }
    });
  }
  void size(){
    new AlertDialog.Builder(this).setTitle("Dimensione nel riquadro").setItems(new String[]{"80%","90%","95%","100% · massimo"},(d,i)->{
      prefs.edit().putInt("scale",new int[]{80,90,95,100}[i]).apply();refresh();}).show();
  }
  void edit(String id){
    ImageView im=new ImageView(this);im.setAdjustViewBounds(true);im.setMaxHeight(dp(190));
    try(InputStream s=source(id)){im.setImageBitmap(BitmapFactory.decodeStream(s));}catch(Exception ignored){}
    new AlertDialog.Builder(this).setTitle(rows.get(id).optString("name")).setView(im)
      .setPositiveButton("Importa PNG",(d,w)->pick(rows.get(id)))
      .setNegativeButton("Chiudi",null).setNeutralButton(id.startsWith("user")?"Rimuovi":"Ripristina",(d,w)->{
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
    if(rows.containsKey(Luna.ID))
      for(String key:lunaLaunchers())mapped.putIfAbsent(key,Luna.ID);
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
    EditText query=new EditText(this);Ui.search(query,"Cerca nome o pacchetto");box.addView(query);
    Spinner scope=new Spinner(this);
    scope.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"App avviabili","Tutte le app visibili","App di sistema","Sistema senza avvio"}));
    box.addView(scope,-1,dp(48));
    CheckBox missing=new CheckBox(this);missing.setText("Solo senza corrispondenza");box.addView(missing);
    ListView results=new ListView(this);box.addView(results,-1,Math.min(dp(360),getResources().getDisplayMetrics().heightPixels/3));
    TextView empty=new TextView(this);empty.setText("Nessuna app trovata");box.addView(empty);results.setEmptyView(empty);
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
          positions.add(n);shown.add(labels.get(n)+(covered?"  ✓":"")+(hidden?"  ·  senza avvio":"")+"\n"+pkg);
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
    AlertDialog picker=new AlertDialog.Builder(this).setTitle("Aggiungi app").setView(box).setNegativeButton("Chiudi",null)
      .setNeutralButton("Copia elenco",null).show();
    picker.getButton(-3).setOnClickListener(v->{
      if(positions.isEmpty())return;
      new AlertDialog.Builder(this).setTitle("Copiare "+positions.size()+" voci?").setMessage("Gli appunti conterranno nomi e pacchetti dei risultati filtrati. Controlla l’elenco prima di condividerlo.")
        .setNegativeButton("Annulla",null).setPositiveButton("Copia",(d,w)->{
          StringBuilder out=new StringBuilder();
          for(int i:positions)out.append(labels.get(i)).append(" · ").append(packages.get(i)).append("\n");
          getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("App",out.toString()));
        }).show();
    });
    results.setOnItemClickListener((parent,view,pos,key)->{
      int i=positions.get(pos);String component=components.get(i);
      if(component.isEmpty()){
        new AlertDialog.Builder(this).setTitle(labels.get(i)).setMessage(packages.get(i)+"\n\nNessuna attività di avvio rilevata. Puoi copiare il nome per preparare il PNG. L’associazione automatica non è disponibile.")
          .setNegativeButton("Chiudi",null).setPositiveButton("Copia nome",(d,w)->getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("App",labels.get(i)+" · "+packages.get(i)))).show();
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
    if(!"image/png".equals(o.outMimeType)||o.outWidth<1||o.outHeight<1||o.outWidth>2048||o.outHeight>2048)throw new IOException("Serve un PNG fino a 2048 × 2048");
  }
  protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if((request==74||request==75)&&result==RESULT_OK&&data!=null){
      String spec=request==74?"{}":prefs.getString("kitSpec","");
      work(()->{try(java.util.zip.ZipOutputStream z=new java.util.zip.ZipOutputStream(getContentResolver().openOutputStream(data.getData()))){
        catalogSheet(z);
        references(new org.json.JSONObject(spec)).write(z,path->path.startsWith("refs/")?getAssets().open(path):
          getResources().openRawResource(getResources().getIdentifier(path,"drawable",getPackageName())));
      }},()->message("ZIP salvato. Estrai e apri 00_LEGGIMI.txt. Allega le immagini indicate e il logo dell’app."));return;
    }
    if(request==55&&getPackageManager().canRequestPackageInstalls()){install();return;}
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
    if(!tmp.renameTo(new File(getFilesDir(),h+".png")))throw new IOException("Salvataggio fallito");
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
    if(r<=l||bot<=t)throw new IOException("Immagine vuota: "+id);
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
    busy=true;list.setVisibility(View.INVISIBLE);info.setText("Preparazione in corso…");
    queue.execute(()->{
      String err=null;
      try{job.run();}catch(Exception|LinkageError e){err=e.toString();}
      String error=err;
      runOnUiThread(()->{
        if(isDestroyed()||isFinishing())return;
        busy=false;list.setVisibility(View.VISIBLE);
        try{load();refresh();if(error!=null&&getIntent().getBooleanExtra("refreshPack",false)){
          new AlertDialog.Builder(this).setTitle("Aggiornamento interrotto").setMessage(error+"\nIl pack installato è rimasto invariato.")
            .setPositiveButton("Riprova",(d,w)->updatePack()).setNegativeButton("Chiudi",null).show();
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
    int lunaIndex=selection.indexOf(Luna.ID);
    if(lunaIndex>=0)for(String key:lunaLaunchers())map.putIfAbsent(key,lunaIndex);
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
      Pack.make(getAssets().open("template.bin"),Pack.bytes(getAssets().open("table.bin"),1000000),tmp,signed,i->{
        if(i%5==0)runOnUiThread(()->info.setText("Icona "+(i+1)+" di "+selection.size()));
        return png(selection.get(i));
      },resourceNames,map,(PrivateKey)store.getKey(alias,null),(X509Certificate)store.getCertificate(alias));
      if(getPackageManager().getPackageArchiveInfo(signed.getAbsolutePath(),0)==null)throw new IOException("Pacchetto illeggibile");
      prefs.edit().remove("Links-Pack.apk").commit();
      if(!signed.renameTo(new File(getCacheDir(),"Links-Pack.apk")))throw new IOException("Errore di esportazione");
      prefs.edit().putString("builtIndex",hash(prefs.getString("catalog",local()).getBytes("UTF-8"))).apply();
    }finally{tmp.delete();signed.delete();}
  }
  void install(){
    if(!foreground){readyToInstall=true;return;}
    readyToInstall=false;
    if(!getPackageManager().canRequestPackageInstalls()){
      new AlertDialog.Builder(this).setTitle("Pacchetto pronto").setMessage("Consenti a Links Icon di installare il pacchetto creato sul telefono. Poi torna qui per confermare.")
        .setNegativeButton("Annulla",null).setPositiveButton("Impostazioni",(d,w)->startActivityForResult(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),55)).show();
      return;
    }
    installing=packTime(this);
    prefs.edit().putLong("Links-Pack.apk",installing).commit();
    try{
      startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse("content://"+getPackageName()+".export/Links-Pack.apk"),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }catch(ActivityNotFoundException|SecurityException ex){installing=-1;message("Android non ha aperto il programma di installazione.");return;}
    info.setText("Theme Park → Iconpack → Links Icon Pack");
  }
  static byte[] fetch(String url,int max)throws Exception{
    HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");c.setConnectTimeout(12000);c.setReadTimeout(20000);
    try{if(c.getResponseCode()!=200)throw new IOException("GitHub HTTP "+c.getResponseCode()+" · controlla repository e ramo");return Pack.bytes(c.getInputStream(),max);}finally{c.disconnect();}
  }
  void download(String repo)throws Exception{
    if(!repo.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")||repo.contains(".."))throw new IOException("Formato: autore/repository/ramo");
    String root="https://raw.githubusercontent.com/"+repo+"/app/src/main/";
    String json=new String(fetch(root+"assets/index.json",2000000),"UTF-8");
    JSONArray index=new JSONArray(json),base=new JSONArray(local());
    HashMap<String,String> built=new HashMap<>();
    for(int i=0;i<base.length();i++){JSONObject x=base.getJSONObject(i);built.put(x.getString("id"),x.getString("sha"));}
    if(index.length()<1||index.length()>512)throw new IOException("Catalogo non valido");
    HashSet<String> seen=new HashSet<>();long total=0;
    for(int i=0;i<index.length();i++){
      JSONObject o=index.getJSONObject(i);String id=o.getString("id"),sha=o.getString("sha");
      if(!id.matches("ic_[a-z0-9_]+")||!seen.add(id)||!sha.matches("[a-f0-9]{64}")||o.getString("name").isEmpty())throw new IOException("Indice non valido");
      JSONArray components=o.getJSONArray("components");
      for(int n=0;n<components.length();n++)if(!components.getString(n).matches("[A-Za-z0-9_.$-]+/[A-Za-z0-9_.$-]+"))throw new IOException("Componente non valido");
      if(sha.equals(built.get(id))||new File(getFilesDir(),sha+".png").exists())continue;
      byte[] b=fetch(root+"res/drawable-nodpi/"+id+".png",4000000);
      if((total+=b.length)>150000000||!hash(b).equals(sha))throw new IOException("Download non valido: "+id);
      valid(b);save(sha,b);
    }
    if(dev!=null&&!repo.equals(prefs.getString("repo","")))dev.forget();
    prefs.edit().putBoolean("offlineOnly",false).putString("catalog",json).putString("repo",repo).putLong("last",System.currentTimeMillis()).apply();
    FolderWidget.refresh(this);
  }
  void sync(){sync(()->message("Catalogo sincronizzato. Genera il pacchetto per applicarlo."));}
  void sync(Runnable done){
    EditText input=new EditText(this);input.setSingleLine();input.setText(prefs.getString("repo","Linkswitch19/Links-Icon/main"));
    new AlertDialog.Builder(this).setTitle("Catalogo GitHub").setMessage("Repository pubblico · autore/progetto/ramo. Dopo il primo collegamento controllo gli aggiornamenti all’apertura di questa sezione ogni 24 ore. I PNG personali restano sul telefono.")
      .setView(input).setPositiveButton("Sincronizza",(d,w)->{String repo=input.getText().toString().trim();work(()->download(repo),done);})
      .setNeutralButton("Solo offline",(d,w)->{if(dev!=null)dev.forget();prefs.edit().putBoolean("offlineOnly",true).remove("repo").remove("catalog").apply();recreate();}).setNegativeButton("Chiudi",null).show();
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
    try{if(!page.compress(Bitmap.CompressFormat.PNG,100,z))throw new IOException("Esportazione catalogo");}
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
