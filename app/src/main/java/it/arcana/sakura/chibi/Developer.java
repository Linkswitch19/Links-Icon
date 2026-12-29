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
    if(token.isEmpty()||!target.equals(a.prefs.getString("repo",""))){connect();return;}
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
  Developer(Studio a){this.a=a;}
  AlertDialog.Builder dialog(String title){return new AlertDialog.Builder(a).setTitle(title).setNegativeButton("Chiudi",null);}
  void menu(){
    String[] options={"Account e repository","Pubblica una modifica","Genera prompt multiagente","Esporta archivio completo · stile e abiti","Crea un fork su GitHub","Disconnetti token","Disattiva modalità sviluppatore","Pubblica release"};
    dialog("Studio sviluppatore").setItems(options,(d,i)->{
      switch(i){
      case 0:connect();break;
      case 1:publish();break;
      case 2:prompt();break;
      case 3:a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE,"Links-Icon-Reference.zip"),74);break;
      case 4:a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Linkswitch19/Links-Icon/fork")));break;
      case 5:token="";target="";a.message("Token rimosso dalla sessione.");break;
      case 7:release();break;
      default:token="";a.prefs.edit().remove("developer").apply();a.recreate();
      }
    }).show();
  }
  LinearLayout form(){
    LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(a.dp(22),a.dp(8),a.dp(22),a.dp(10));return l;
  }
  AlertDialog.Builder sheet(String title,LinearLayout l){
    ScrollView scroll=new ScrollView(a);scroll.addView(l);return dialog(title).setView(scroll);
  }
  void note(LinearLayout l,String text){
    TextView t=new TextView(a);t.setText(text);t.setTextSize(15);t.setTextColor(0xffffc1d9);t.setPadding(0,a.dp(10),0,a.dp(4));l.addView(t);
  }
  EditText field(LinearLayout l,String hint){
    EditText e=new EditText(a);e.setHint(hint);e.setSingleLine();l.addView(e,-1,-2);return e;
  }
  Spinner select(LinearLayout l,String label,String... entries){
    note(l,label);Spinner s=new Spinner(a);s.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,entries));l.addView(s,-1,a.dp(50));return s;
  }
  void connect(){
    LinearLayout l=form();
    String repo=a.prefs.getString("repo",null);
    if(repo==null){a.message("Prima sincronizza il tuo repository pubblico con il pulsante GitHub.");return;}
    note(l,"Destinazione\n"+repo+"\n\nPer cambiare fork usa GitHub nella gestione icone. Crea un token fine-grained limitato a questo repository con Contents in lettura e scrittura.");
    EditText secret=field(l,"Token GitHub");
    secret.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
    secret.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    secret.setSaveEnabled(false);
    note(l,"Il token resta in memoria finché questa schermata di gestione rimane aperta. Non inserirlo in chat.");
    AlertDialog dlg=sheet("Collega GitHub",l).setNeutralButton("Crea token",(d,w)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/settings/personal-access-tokens/new"))))
      .setPositiveButton("Verifica",(d,w)->{
        String value=secret.getText().toString().trim();secret.setText("");
        if(!value.matches("github_pat_[A-Za-z0-9_]+")){a.message("Usa un token fine-grained di GitHub.");return;}
        token="";target="";
        a.work(()->{
          JSONObject meta=request(repo,value,"GET","",null);
          if(!meta.getJSONObject("permissions").optBoolean("push"))throw new IOException("Account senza accesso in scrittura.");
          request(repo,value,"GET","/git/ref/heads/"+repo.split("/")[2],null);
        },()->{target=repo;token=value;a.message("Repository verificato. Apri Studio sviluppatore → Pubblica una modifica.");});
      }).create();
    dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dlg.show();
  }
  JSONObject request(String repo,String key,String method,String path,JSONObject payload)throws Exception{
    if(!repo.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")||repo.contains(".."))throw new IOException("Repository non valido");
    HttpURLConnection c=(HttpURLConnection)new URL("https://api.github.com/repos/"+repo.substring(0,repo.lastIndexOf('/'))+path).openConnection();
    try{
      c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setConnectTimeout(15000);c.setReadTimeout(35000);
      c.setRequestMethod(method);c.setRequestProperty("Authorization","Bearer "+key);c.setRequestProperty("User-Agent","Links-Icon/1.2");
      if(payload!=null){
        byte[] bytes=payload.toString().getBytes("UTF-8");
        c.setRequestProperty("Content-Type","application/json");c.setDoOutput(true);c.setFixedLengthStreamingMode(bytes.length);
        try(OutputStream stream=c.getOutputStream()){stream.write(bytes);}
      }
      int code=c.getResponseCode();
      if(code==204)return new JSONObject();
      if(code<200||code>=300)throw new IOException("GitHub "+code+" · "+(code==409||code==422?"Controlla ramo, protezioni e modifiche recenti.":"Verifica repository, workflow e permessi Contents o Actions."));
      return new JSONObject(new String(Pack.bytes(c.getInputStream(),3500000),"UTF-8"));
    }finally{c.disconnect();}
  }
  void publish(){
    if(token.isEmpty()||!target.equals(a.prefs.getString("repo",""))){connect();return;}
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
    note(l,target+"\n"+label+"\n"+row.optJSONArray("components").optString(0));
    EditText filename=field(l,"ic_nome_app");
    filename.setText(fresh?"ic_"+label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_"):id);
    filename.setEnabled(fresh);
    Spinner cat=fresh?select(l,"Categoria","Sistema","Google e IA","Social","Media e giochi","Servizi","Good Lock","Extra Samsung"):null;
    sheet("Controlla icona",l).setPositiveButton("Confronta",(d,w)->{
      String name=filename.getText().toString().trim();int category=fresh?cat.getSelectedItemPosition():0;
      Publisher pub=new Publisher((method,path,data)->request(target,token,method,path,data),target.split("/")[2]);
      String[] result=new String[2];
      a.work(()->{
        byte[] png=a.png(id,100);String hash=a.hash(png);a.save(hash,png);
        result[0]=pub.prepare(row,name,png,hash,category);
      },()->{
        String title=(fresh?"Aggiungi ":"Aggiorna ")+label;
        dialog("Pubblicare su GitHub?").setMessage(target+"\n\n"+title+" · 512 × 512\n"+name+".png\n"+pub.files.size()+" file in un commit. Il PNG sarà pubblico. Le dimensioni personali restano locali.")
          .setPositiveButton("Pubblica",(x,y)->a.work(()->{
            result[1]=pub.commit(title);
            JSONArray extra=new JSONArray(a.prefs.getString("extra","[]"));
            for(int i=extra.length()-1;i>=0;i--)if(extra.getJSONObject(i).getString("id").equals(id))extra.remove(i);
            a.prefs.edit().putString("catalog",result[0]).putString("extra",extra.toString()).remove("custom"+id)
              .putBoolean("on"+name,a.enabled(id)).putLong("last",System.currentTimeMillis()).apply();
          },()->a.message("Pubblicato · "+result[1].substring(0,7)+"\nGenera il pack per aggiornare Theme Park."))).show();
      });
    }).show();
  }
  void prompt(){
    LinearLayout l=form();
    EditText app=field(l,"Nome e funzione dell’app");
    Spinner cast=select(l,"Protagoniste","Rin","Saber","Sakura","Rin e Saber","Saber e Sakura","Rin e Sakura","Rin, Saber e Sakura");
    Spinner rin=select(l,"Rin · se presente","Cappotto cremisi e uniforme","Dolcevita rosso con croce bianca");
    Spinner saber=select(l,"Saber · se presente","Armatura blu e argento","Camicia bianca e gonna blu");
    Spinner sakura=select(l,"Sakura · se presente","Uniforme scolastica","Cardigan rosa");
    Spinner face=select(l,"Espressione","Coerente con la posa","Felice","Sorpresa","Determinata","Occhiolino");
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
