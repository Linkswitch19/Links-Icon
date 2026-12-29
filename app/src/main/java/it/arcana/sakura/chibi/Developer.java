package it.arcana.sakura.chibi;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.io.*;
import java.util.*;
import java.net.*;
import org.json.*;

final class Developer {
  final Studio a;
  String token="",target="";
  void pickVersion(){
    String[] latest={""};
    a.work(()->{
      String tag=request(target,token,"GET","/releases/latest",null).getString("tag_name");
      if(!tag.startsWith("v"))throw new IOException("Release APK non trovata");
      latest[0]=tag.substring(1);Versions.parse(latest[0]);
    },()->{
      int[] n=Versions.parse(latest[0]);
      LinearLayout l=form();
      note(l,target+"\nUltima release · "+latest[0]);
      String[] choices={n[0]+"."+n[1]+"."+(n[2]+1),n[0]+"."+(n[1]+1),(n[0]+1)+".0"};
      Spinner pick=select(l,"Tipo di versione","Patch · "+choices[0],"Minor · "+choices[1],"Major · "+choices[2],"Personalizzata");
      EditText custom=field(l,"Versione personalizzata, es. 2.1.3");
      custom.setVisibility(View.GONE);
      pick.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
        public void onItemSelected(AdapterView<?> p,View v,int i,long id){custom.setVisibility(i==3?View.VISIBLE:View.GONE);}
        public void onNothingSelected(AdapterView<?> p){}
      });
      sheet("Versione da pubblicare",l).setPositiveButton("Continua",(d,w)->{
        int i=pick.getSelectedItemPosition();
        String version=i==3?custom.getText().toString().trim():choices[i];
        try{if(Versions.compare(version,latest[0])<=0)throw new IllegalArgumentException();}
        catch(IllegalArgumentException e){a.message("Scegli X.Y o X.Y.Z superiore a "+latest[0]+" (Y fino a 99, Z fino a 999).");return;}
        dialog("Pubblica Links Icon "+version+"?").setMessage(target+"\nVerrà compilato il codice già presente su main, anche senza altre modifiche.")
          .setPositiveButton("Pubblica",(x,y)->a.work(()->request(target,token,"POST","/actions/workflows/app.yml/dispatches",
            new JSONObject().put("ref","main").put("inputs",new JSONObject().put("version",version))),
            ()->dialog("Richiesta inviata").setMessage("Verifica la compilazione di "+version+" su GitHub.").setPositiveButton("Apri Actions",(v,which)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/"+target.substring(0,target.lastIndexOf('/'))+"/actions")))).show())).show();
      }).show();
    });
  }
  void release(){
    if(!ready()){connect(this::release);return;}
    if(!target.endsWith("/main")){a.message("Per pubblicare seleziona il ramo main.");return;}
    dialog("Pubblica release").setItems(new String[]{"Catalogo · ZIP","App · APK firmato"},(d,i)->{
      if(i==1){pickVersion();return;}
      String workflow=i==0?"catalog.yml":"app.yml";
      String repo=target.substring(0,target.lastIndexOf('/'));
      dialog("Avvia GitHub Actions?").setMessage(target+"\n"+workflow+"\n\n"+(i==0?"Il catalogo sarà pubblicato solo se è cambiato.":"Pubblica una nuova versione se ci sono modifiche. Servono i due Secrets di firma.")+" Il token richiede Actions in lettura e scrittura.")
      .setPositiveButton("Avvia",(x,y)->a.work(()->request(target,token,"POST","/actions/workflows/"+workflow+"/dispatches",new JSONObject().put("ref","main")),
        ()->dialog("Richiesta inviata").setMessage("Segui il risultato su GitHub.").setPositiveButton("Apri Actions",(v,which)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/"+repo+"/actions")))).show())).show();
    }).show();
  }
  final TokenStore vault;
  Developer(Studio a){
    this.a=a;vault=new TokenStore(a.prefs);
    target=a.prefs.getString("repo","");
    try{token=vault.read(target);}catch(Exception e){a.message("Impossibile leggere il token salvato. Ricollega GitHub.");}
  }
  void forget(){token="";target="";vault.clear();}
  boolean ready(){return !token.isEmpty()&&target.equals(a.prefs.getString("repo",""));}
  AlertDialog.Builder dialog(String title){return new AlertDialog.Builder(a).setTitle(title).setNegativeButton("Chiudi",null);}
  void menu(){
    LinearLayout l=form();
    AlertDialog menu=sheet("Studio e GitHub",l).create();
    note(l,"Le tue icone");
    Ui.menuItem(l,R.drawable.ic_galleria,"Aggiungi app","Cerca un’app e importa il PNG",()->{menu.dismiss();a.choose();});
    Ui.menuItem(l,R.drawable.ic_gemini,"Crea icona","Genera il prompt e scegli gli abiti",()->{menu.dismiss();prompt();});
    Ui.menuItem(l,R.drawable.ic_archivio,"Esporta reference","Catalogo, esempi e abiti in ZIP",()->{
      menu.dismiss();a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE,"Links-Icon-Reference.zip"),74);
    });
    note(l,"GitHub");
    Ui.menuItem(l,R.drawable.ic_github,ready()?"Sostituisci token":"Collega account",a.prefs.getString("repo","Scegli un repository"),()->{menu.dismiss();connect();});
    int pending=0;for(String id:a.rows.keySet())if(a.prefs.contains("custom"+id))pending++;
    Ui.menuItem(l,R.drawable.ic_messaggi,"Pubblica modifiche",pending==0?"Nessuna modifica locale":pending+" da pubblicare",()->{menu.dismiss();publish();});
    Ui.menuItem(l,R.drawable.ic_impostazioni,"Catalogo","Sincronizza o cambia repository",()->{menu.dismiss();a.sync();});
    Ui.menuItem(l,R.drawable.ic_links_icon,"Pubblica release","Genera APK o catalogo ZIP",()->{menu.dismiss();release();});
    Ui.menuItem(l,R.drawable.ic_github,"Crea un fork","Apri GitHub nel browser",()->{menu.dismiss();a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Linkswitch19/Links-Icon/fork")));});
    note(l,"Privacy e accesso");
    if(ready()||a.prefs.contains("githubSecret"))Ui.menuItem(l,0,"Rimuovi token dal telefono","",()->{menu.dismiss();remove(false);});
    Ui.menuItem(l,0,"Disattiva Studio","Rimuove anche il token locale",()->{menu.dismiss();remove(true);});
    menu.show();
  }
  void remove(boolean disable){
    dialog(disable?"Disattivare Studio?":"Rimuovere il token?").setMessage("Per pubblicare dovrai ricollegare GitHub. Le icone restano sul telefono.")
      .setPositiveButton(disable?"Disattiva":"Rimuovi",(d,w)->{forget();if(disable){a.prefs.edit().remove("developer").apply();a.finish();}else menu();}).show();
  }
  LinearLayout form(){
    LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(a.dp(22),a.dp(8),a.dp(22),a.dp(10));return l;
  }
  AlertDialog.Builder sheet(String title,LinearLayout l){
    ScrollView scroll=new ScrollView(a);scroll.addView(l);return dialog(title).setView(scroll);
  }
  void note(LinearLayout l,String text){
    TextView t=new TextView(a);t.setText(text);t.setTextSize(15);t.setTextColor(Ui.ROSE);t.setPadding(0,a.dp(16),0,a.dp(4));l.addView(t);
  }
  EditText field(LinearLayout l,String hint){
    EditText e=new EditText(a);e.setHint(hint);e.setSingleLine();l.addView(e,-1,-2);return e;
  }
  Spinner select(LinearLayout l,String label,String... entries){
    note(l,label);Spinner s=new Spinner(a,Spinner.MODE_DROPDOWN);s.setBackground(Ui.tap(a,0xff392d48,15));s.setPopupBackgroundDrawable(Ui.surface(a,Ui.CARD,16));s.setPadding(a.dp(8),0,a.dp(8),0);s.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,entries));l.addView(s,-1,a.dp(50));return s;
  }
  void connect(){connect(()->a.message("GitHub collegato."));}
  void connect(Runnable done){
    LinearLayout l=form();
    String repo=a.prefs.getString("repo",null);
    if(repo==null){a.sync(()->connect(done));return;}
    note(l,"Destinazione\n"+repo+"\n\nPer cambiare fork usa Catalogo. Crea un token fine-grained limitato a questo repository con Contents in lettura e scrittura.");
    EditText secret=field(l,"Token GitHub");
    secret.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
    secret.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    secret.setSaveEnabled(false);
    CheckBox remember=new CheckBox(a);remember.setText("Ricorda su questo dispositivo");remember.setChecked(true);l.addView(remember);
    note(l,"Il salvataggio usa la cifratura di Android Keystore. Se scade o viene revocato, ricollega GitHub. Non inviarlo in chat.");
    AlertDialog dlg=sheet("Collega GitHub",l).setNeutralButton("Crea token",(d,w)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/settings/personal-access-tokens/new"))))
      .setPositiveButton("Verifica",(d,w)->{
        String value=secret.getText().toString().trim();secret.setText("");
        if(!value.matches("github_pat_[A-Za-z0-9_]+")){a.message("Usa un token fine-grained di GitHub.");return;}
        boolean persist=remember.isChecked();
        a.work(()->{
          JSONObject meta=request(repo,value,"GET","",null);
          if(!meta.getJSONObject("permissions").optBoolean("push"))throw new IOException("Account senza accesso in scrittura.");
          request(repo,value,"GET","/git/ref/heads/"+repo.split("/")[2],null);
          if(persist)vault.save(repo,value);else vault.clear();
        },()->{target=repo;token=value;done.run();});
      }).create();
    dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dlg.show();
    dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/settings/personal-access-tokens/new"))));
  }
  JSONObject request(String repo,String key,String method,String path,JSONObject payload)throws Exception{
    if(!repo.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")||repo.contains(".."))throw new IOException("Repository non valido");
    HttpURLConnection c=(HttpURLConnection)new URL("https://api.github.com/repos/"+repo.substring(0,repo.lastIndexOf('/'))+path).openConnection();
    try{
      c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setConnectTimeout(15000);c.setReadTimeout(35000);
      c.setRequestMethod(method);c.setRequestProperty("Authorization","Bearer "+key);c.setRequestProperty("User-Agent","Links-Icon/1.7");
      if(payload!=null){
        byte[] bytes=payload.toString().getBytes("UTF-8");
        c.setRequestProperty("Content-Type","application/json");c.setDoOutput(true);c.setFixedLengthStreamingMode(bytes.length);
        try(OutputStream stream=c.getOutputStream()){stream.write(bytes);}
      }
      int code=c.getResponseCode();
      if(code==401)throw new IOException("Token rifiutato o scaduto. In Studio e GitHub scegli Sostituisci token o Collega account.");
      if(code==204)return new JSONObject();
      if(code<200||code>=300)throw new IOException("GitHub "+code+" · "+(code==409||code==422?"Controlla ramo, protezioni e modifiche recenti.":"Verifica repository, workflow e permessi Contents o Actions."));
      return new JSONObject(new String(Pack.bytes(c.getInputStream(),3500000),"UTF-8"));
    }finally{c.disconnect();}
  }
  void publish(){

    ArrayList<String> ids=new ArrayList<>(),labels=new ArrayList<>();
    for(String id:a.rows.keySet())if(a.prefs.contains("custom"+id)){
      ids.add(id);labels.add((id.startsWith("user")?"Nuova · ":"Modifica · ")+a.rows.get(id).optString("name"));
    }
    if(ids.isEmpty()){a.message("Usa ＋ App oppure tocca una riga e importa un PNG. Poi torna qui.");return;}
    dialog("Scegli una modifica").setItems(labels.toArray(new String[0]),(d,i)->review(ids.get(i))).show();
  }
  void review(String id){
    JSONObject row=a.rows.get(id);String label=row.optString("name");boolean fresh=id.startsWith("user");
    LinearLayout l=form();
    ImageView im=new ImageView(a);
    try(InputStream s=a.source(id)){im.setImageBitmap(android.graphics.BitmapFactory.decodeStream(s));}catch(Exception e){a.message(e.toString());return;}
    l.addView(im,-1,a.dp(145));
    note(l,label+" · salvata sul telefono\n"+row.optJSONArray("components").optString(0));
    if(!ready()){
      sheet("Vuoi pubblicare l’icona?",l).setNegativeButton("Solo sul telefono",null)
        .setPositiveButton("Collega GitHub",(d,w)->connect(()->review(id))).show();return;
    }
    note(l,"Destinazione · "+target+"\nUn commit pubblico con PNG e indice"+(fresh?", catalogo e componente di avvio":"")+".");
    EditText filename=field(l,"ic_nome_app");
    filename.setText(fresh?"ic_"+label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_"):id);
    filename.setEnabled(fresh);
    Spinner cat=fresh?select(l,"Categoria","Sistema","Google e IA","Social","Media e giochi","Servizi","Good Lock","Extra Samsung"):null;
    if(fresh)cat.setSelection(4);
    sheet("Pubblicare l’icona?",l).setNegativeButton("Solo sul telefono",null).setPositiveButton("Pubblica su GitHub",(d,w)->{
      if(!ready()){connect(()->review(id));return;}
      String name=filename.getText().toString().trim();int category=fresh?cat.getSelectedItemPosition():0;
      Publisher pub=new Publisher((method,path,data)->request(target,token,method,path,data),target.split("/")[2]);
      String[] result=new String[2];
      a.work(()->{
        byte[] png=a.png(id,100);String hash=a.hash(png);a.save(hash,png);
        result[0]=pub.prepare(row,name,png,hash,category);
        String title=(fresh?"Aggiungi ":"Aggiorna ")+label;
        result[1]=pub.commit(title);
        JSONArray extra=new JSONArray(a.prefs.getString("extra","[]"));
        for(int i=extra.length()-1;i>=0;i--)if(extra.getJSONObject(i).getString("id").equals(id))extra.remove(i);
        a.prefs.edit().putString("catalog",result[0]).putString("extra",extra.toString()).remove("custom"+id)
          .putBoolean("on"+name,a.enabled(id)).putLong("last",System.currentTimeMillis()).apply();
          },()->a.message("Pubblicato · "+result[1].substring(0,7)+"\nGenera il pack per aggiornare Theme Park."));
    }).show();
  }
  void prompt(){
    LinearLayout l=form();
    EditText app=field(l,"Nome e funzione dell’app");
    Spinner cast=select(l,"Protagoniste","Rin","Saber","Sakura","Rin e Saber","Saber e Sakura","Rin e Sakura","Rin, Saber e Sakura");
    Spinner rin=select(l,"Rin","Cappotto cremisi e uniforme","Dolcevita rosso con croce bianca");
    Spinner saber=select(l,"Saber","Armatura blu e argento","Camicia bianca e gonna blu");
    Spinner sakura=select(l,"Sakura","Uniforme scolastica","Cardigan rosa");
    Spinner face=select(l,"Espressione","Coerente con la posa","Felice","Sorpresa","Determinata","Occhiolino");
    cast.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
      public void onNothingSelected(AdapterView<?> v){}
      public void onItemSelected(AdapterView<?> v,View child,int index,long id){
        String group=cast.getSelectedItem().toString();
        for(Spinner sp:new Spinner[]{rin,saber,sakura}){
          int visible=group.contains(sp==rin?"Rin":sp==saber?"Saber":"Sakura")?View.VISIBLE:View.GONE;
          sp.setVisibility(visible);l.getChildAt(l.indexOfChild(sp)-1).setVisibility(visible);
        }
      }
    });
    EditText pose=field(l,"Posa o idea facoltativa");
    AlertDialog formDialog=sheet("Prompt multiagente",l).setPositiveButton("Genera",null).show();
    formDialog.getButton(-1).setOnClickListener(v->{
      try{
        String title=app.getText().toString().trim();if(title.isEmpty()){a.message("Inserisci il nome dell’app.");return;}
        String group=cast.getSelectedItem().toString(),idea=pose.getText().toString();
        for(String name:new String[]{"Rin","Saber","Sakura"})
          if(!group.contains(name)&&java.util.regex.Pattern.compile("(?iu)\\b"+name+"\\b").matcher(idea).find()){
            a.message("La posa cita "+name+". Aggiungila alle protagoniste oppure cambia la posa.");return;
          }
        JSONObject spec=new JSONObject().put("title",title).put("cast",group).put("rin",rin.getSelectedItemPosition())
          .put("saber",saber.getSelectedItemPosition()).put("sakura",sakura.getSelectedItemPosition()).put("face",face.getSelectedItem()).put("pose",idea);
        String text=a.references(spec).text;
        formDialog.dismiss();
        dialog("Prompt e immagini").setMessage(text).setNeutralButton("Esporta ZIP",(x,y)->{
          a.prefs.edit().putString("kitSpec",spec.toString()).apply();
          a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE,"Links-Icon-Kit.zip"),75);
        }).setPositiveButton("Copia",(x,y)->{
          a.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Links Icon",text));
          a.message("Prompt copiato. Allega le immagini indicate e il logo.");
        }).show();
      }catch(Exception e){a.message(e.toString());}
    });
  }
}
