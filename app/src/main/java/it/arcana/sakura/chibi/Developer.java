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
      if(!tag.startsWith("v"))throw new IOException(a.getString(R.string.li_apk_release_not_found_149));
      latest[0]=tag.substring(1);Versions.parse(latest[0]);
    },()->{
      int[] n=Versions.parse(latest[0]);
      LinearLayout l=form();
      note(l,target+a.getString(R.string.li_nlatest_release_150)+latest[0]);
      String[] choices={n[0]+"."+n[1]+"."+(n[2]+1),n[0]+"."+(n[1]+1),(n[0]+1)+".0"};
      Spinner pick=select(l,a.getString(R.string.li_version_type_151),"Patch · "+choices[0],"Minor · "+choices[1],"Major · "+choices[2],a.getString(R.string.li_custom_152));
      EditText custom=field(l,a.getString(R.string.li_custom_version_e_g_2_1_3_153));
      custom.setVisibility(View.GONE);
      pick.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
        public void onItemSelected(AdapterView<?> p,View v,int i,long id){custom.setVisibility(i==3?View.VISIBLE:View.GONE);}
        public void onNothingSelected(AdapterView<?> p){}
      });
      sheet(a.getString(R.string.li_version_to_publish_154),l).setPositiveButton(a.getString(R.string.li_continue_155),(d,w)->{
        int i=pick.getSelectedItemPosition();
        String version=i==3?custom.getText().toString().trim():choices[i];
        try{if(Versions.compare(version,latest[0])<=0)throw new IllegalArgumentException();}
        catch(IllegalArgumentException e){a.message(a.getString(R.string.li_choose_x_y_or_x_y_z_higher_than_156)+latest[0]+a.getString(R.string.li_y_up_to_99_z_up_to_999_157));return;}
        dialog(a.getString(R.string.li_publish_links_icon_158)+version+"?").setMessage(target+a.getString(R.string.li_nthis_will_build_the_code_on_main_ev_159))
          .setPositiveButton(a.getString(R.string.li_publish_160),(x,y)->a.work(()->request(target,token,"POST","/actions/workflows/app.yml/dispatches",
            new JSONObject().put("ref","main").put("inputs",new JSONObject().put("version",version))),
            ()->dialog(a.getString(R.string.li_request_sent_161)).setMessage(a.getString(R.string.li_check_the_build_for_162)+version+a.getString(R.string.li_on_github_163)).setPositiveButton(a.getString(R.string.li_open_actions_164),(v,which)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/"+target.substring(0,target.lastIndexOf('/'))+"/actions")))).show())).show();
      }).show();
    });
  }
  void release(){
    if(!ready()){connect(this::release);return;}
    if(!target.endsWith("/main")){a.message(a.getString(R.string.li_select_the_main_branch_to_publish_165));return;}
    dialog(a.getString(R.string.li_publish_release_166)).setItems(new String[]{a.getString(R.string.li_catalog_zip_167),a.getString(R.string.li_app_signed_apk_168)},(d,i)->{
      if(i==1){pickVersion();return;}
      String workflow=i==0?"catalog.yml":"app.yml";
      String repo=target.substring(0,target.lastIndexOf('/'));
      dialog(a.getString(R.string.li_start_github_actions_169)).setMessage(target+"\n"+workflow+"\n\n"+(i==0?a.getString(R.string.li_the_catalog_will_only_be_published_i_170):a.getString(R.string.li_publish_a_new_version_if_there_are_c_171))+a.getString(R.string.li_the_token_needs_read_and_write_acces_172))
      .setPositiveButton(a.getString(R.string.li_start_173),(x,y)->a.work(()->request(target,token,"POST","/actions/workflows/"+workflow+"/dispatches",new JSONObject().put("ref","main")),
        ()->dialog(a.getString(R.string.li_request_sent_161)).setMessage(a.getString(R.string.li_follow_the_run_on_github_174)).setPositiveButton(a.getString(R.string.li_open_actions_164),(v,which)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/"+repo+"/actions")))).show())).show();
    }).show();
  }
  final TokenStore vault;
  Developer(Studio a){
    this.a=a;vault=new TokenStore(a.prefs);
    target=a.prefs.getString("repo","");
    try{token=vault.read(target);}catch(Exception e){a.message(a.getString(R.string.li_could_not_read_the_saved_token_recon_175));}
  }
  void forget(){token="";target="";vault.clear();}
  boolean ready(){return !token.isEmpty()&&target.equals(a.prefs.getString("repo",""));}
  AlertDialog.Builder dialog(String title){return new AlertDialog.Builder(a).setTitle(title).setNegativeButton(a.getString(R.string.li_close_18),null);}
  void menu(){
    LinearLayout l=form();
    AlertDialog menu=sheet(a.getString(R.string.li_studio_github_89),l).create();
    note(l,a.getString(R.string.li_your_icons_176));
    Ui.menuItem(l,R.drawable.ic_galleria,a.getString(R.string.li_add_app_113),a.getString(R.string.li_find_an_app_and_import_a_png_177),()->{menu.dismiss();a.choose();});
    Ui.menuItem(l,R.drawable.ic_gemini,a.getString(R.string.li_create_icon_88),a.getString(R.string.li_generate_a_prompt_and_choose_outfits_178),()->{menu.dismiss();prompt();});
    Ui.menuItem(l,R.drawable.ic_archivio,a.getString(R.string.li_export_references_179),a.getString(R.string.li_catalog_examples_and_outfits_in_a_zi_180),()->{
      menu.dismiss();a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE,"Links-Icon-Reference.zip"),74);
    });
    note(l,"GitHub");
    Ui.menuItem(l,R.drawable.ic_github,ready()?a.getString(R.string.li_replace_token_181):a.getString(R.string.li_connect_account_182),a.prefs.getString("repo",a.getString(R.string.li_choose_a_repository_183)),()->{menu.dismiss();connect();});
    int pending=0;for(String id:a.rows.keySet())if(a.prefs.contains("custom"+id))pending++;
    Ui.menuItem(l,R.drawable.ic_messaggi,a.getString(R.string.li_publish_changes_184),pending==0?a.getString(R.string.li_no_local_changes_185):pending+a.getString(R.string.li_to_publish_186),()->{menu.dismiss();publish();});
    Ui.menuItem(l,R.drawable.ic_impostazioni,a.getString(R.string.li_catalog_87),a.getString(R.string.li_sync_or_switch_repository_187),()->{menu.dismiss();a.sync();});
    Ui.menuItem(l,R.drawable.ic_links_icon,a.getString(R.string.li_publish_release_166),a.getString(R.string.li_build_apk_or_catalog_zip_188),()->{menu.dismiss();release();});
    Ui.menuItem(l,R.drawable.ic_github,a.getString(R.string.li_create_a_fork_189),a.getString(R.string.li_open_github_in_browser_190),()->{menu.dismiss();a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Linkswitch19/Links-Icon/fork")));});
    note(l,a.getString(R.string.li_privacy_and_access_191));
    if(ready()||a.prefs.contains("githubSecret"))Ui.menuItem(l,0,a.getString(R.string.li_remove_token_from_phone_192),"",()->{menu.dismiss();remove(false);});
    Ui.menuItem(l,0,a.getString(R.string.li_disable_studio_193),a.getString(R.string.li_also_removes_your_local_token_194),()->{menu.dismiss();remove(true);});
    menu.show();
  }
  void remove(boolean disable){
    dialog(disable?a.getString(R.string.li_disable_studio_195):a.getString(R.string.li_remove_token_196)).setMessage(a.getString(R.string.li_reconnect_github_to_publish_again_yo_197))
      .setPositiveButton(disable?a.getString(R.string.li_disable_198):a.getString(R.string.li_remove_103),(d,w)->{forget();if(disable){a.prefs.edit().remove("developer").apply();a.finish();}else menu();}).show();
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
  void connect(){connect(()->a.message(a.getString(R.string.li_github_connected_199)));}
  void connect(Runnable done){
    LinearLayout l=form();
    String repo=a.prefs.getString("repo",null);
    if(repo==null){a.sync(()->connect(done));return;}
    note(l,a.getString(R.string.li_destination_n_200)+repo+a.getString(R.string.li_n_nuse_catalog_to_change_forks_creat_201));
    EditText secret=field(l,a.getString(R.string.li_github_token_202));
    secret.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
    secret.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    secret.setSaveEnabled(false);
    CheckBox remember=new CheckBox(a);remember.setText(a.getString(R.string.li_remember_on_this_device_203));remember.setChecked(true);l.addView(remember);
    note(l,a.getString(R.string.li_saved_with_android_keystore_encrypti_204));
    AlertDialog dlg=sheet(a.getString(R.string.li_connect_github_205),l).setNeutralButton(a.getString(R.string.li_create_token_206),(d,w)->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/settings/personal-access-tokens/new"))))
      .setPositiveButton(a.getString(R.string.li_verify_207),(d,w)->{
        String value=secret.getText().toString().trim();secret.setText("");
        if(!value.matches("github_pat_[A-Za-z0-9_]+")){a.message(a.getString(R.string.li_use_a_fine_grained_github_token_208));return;}
        boolean persist=remember.isChecked();
        a.work(()->{
          JSONObject meta=request(repo,value,"GET","",null);
          if(!meta.getJSONObject("permissions").optBoolean("push"))throw new IOException(a.getString(R.string.li_account_lacks_write_access_209));
          request(repo,value,"GET","/git/ref/heads/"+repo.split("/")[2],null);
          if(persist)vault.save(repo,value);else vault.clear();
        },()->{target=repo;token=value;done.run();});
      }).create();
    dlg.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dlg.show();
    dlg.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/settings/personal-access-tokens/new"))));
  }
  JSONObject request(String repo,String key,String method,String path,JSONObject payload)throws Exception{
    if(!repo.matches("[A-Za-z0-9_-]+/[A-Za-z0-9_.-]+/[A-Za-z0-9_-]+")||repo.contains(".."))throw new IOException(a.getString(R.string.li_invalid_repository_210));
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
      if(code==401)throw new IOException(a.getString(R.string.li_token_rejected_or_expired_choose_rep_211));
      if(code==204)return new JSONObject();
      if(code<200||code>=300)throw new IOException("GitHub "+code+" · "+(code==409||code==422?a.getString(R.string.li_check_the_branch_protections_and_rec_212):a.getString(R.string.li_check_the_repository_workflow_and_co_213)));
      return new JSONObject(new String(Pack.bytes(c.getInputStream(),3500000),"UTF-8"));
    }finally{c.disconnect();}
  }
  void publish(){

    ArrayList<String> ids=new ArrayList<>(),labels=new ArrayList<>();
    for(String id:a.rows.keySet())if(a.prefs.contains("custom"+id)){
      ids.add(id);labels.add((id.startsWith("user")?a.getString(R.string.li_new_214):a.getString(R.string.li_edit_215))+a.rows.get(id).optString("name"));
    }
    if(ids.isEmpty()){a.message(a.getString(R.string.li_use_app_or_tap_an_entry_and_import_a_216));return;}
    dialog(a.getString(R.string.li_choose_a_change_217)).setItems(labels.toArray(new String[0]),(d,i)->review(ids.get(i))).show();
  }
  void review(String id){
    JSONObject row=a.rows.get(id);String label=row.optString("name");boolean fresh=id.startsWith("user");
    LinearLayout l=form();
    ImageView im=new ImageView(a);
    try(InputStream s=a.source(id)){im.setImageBitmap(android.graphics.BitmapFactory.decodeStream(s));}catch(Exception e){a.message(e.toString());return;}
    l.addView(im,-1,a.dp(145));
    note(l,label+a.getString(R.string.li_saved_on_this_phone_n_218)+row.optJSONArray("components").optString(0));
    if(!ready()){
      sheet(a.getString(R.string.li_publish_this_icon_219),l).setNegativeButton(a.getString(R.string.li_keep_on_phone_220),null)
        .setPositiveButton(a.getString(R.string.li_connect_github_205),(d,w)->connect(()->review(id))).show();return;
    }
    note(l,a.getString(R.string.li_destination_221)+target+a.getString(R.string.li_none_public_commit_with_png_and_inde_222)+(fresh?a.getString(R.string.li_catalog_and_launcher_component_223):"")+".");
    EditText filename=field(l,"ic_nome_app");
    filename.setText(fresh?"ic_"+label.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","_"):id);
    filename.setEnabled(fresh);
    Spinner cat=fresh?select(l,a.getString(R.string.li_category_224),a.getString(R.string.li_system_36),a.getString(R.string.li_google_ai_37),"Social",a.getString(R.string.li_media_games_38),a.getString(R.string.li_services_39),"Good Lock",a.getString(R.string.li_samsung_extras_40)):null;
    if(fresh)cat.setSelection(4);
    sheet(a.getString(R.string.li_publish_icon_225),l).setNegativeButton(a.getString(R.string.li_keep_on_phone_220),null).setPositiveButton(a.getString(R.string.li_publish_on_github_226),(d,w)->{
      if(!ready()){connect(()->review(id));return;}
      String name=filename.getText().toString().trim();int category=fresh?cat.getSelectedItemPosition():0;
      Publisher pub=new Publisher((method,path,data)->request(target,token,method,path,data),target.split("/")[2]);
      String[] result=new String[2];
      a.work(()->{
        byte[] png=a.png(id,100);String hash=a.hash(png);a.save(hash,png);
        result[0]=pub.prepare(row,name,png,hash,category);
        String title=(fresh?a.getString(R.string.li_add_227):a.getString(R.string.li_update_228))+label;
        result[1]=pub.commit(title);
        JSONArray extra=new JSONArray(a.prefs.getString("extra","[]"));
        for(int i=extra.length()-1;i>=0;i--)if(extra.getJSONObject(i).getString("id").equals(id))extra.remove(i);
        a.prefs.edit().putString("catalog",result[0]).putString("extra",extra.toString()).remove("custom"+id)
          .putBoolean("on"+name,a.enabled(id)).putLong("last",System.currentTimeMillis()).apply();
          },()->a.message(a.getString(R.string.li_published_229)+result[1].substring(0,7)+a.getString(R.string.li_nbuild_the_pack_to_update_theme_park_230)));
    }).show();
  }
  void prompt(){
    LinearLayout l=form();
    EditText app=field(l,a.getString(R.string.li_app_name_and_purpose_231));
    Spinner cast=select(l,a.getString(R.string.li_characters_232),"Rin","Saber","Sakura",a.getString(R.string.li_rin_and_saber_233),a.getString(R.string.li_saber_and_sakura_234),a.getString(R.string.li_rin_and_sakura_235),a.getString(R.string.li_rin_saber_and_sakura_236));
    Spinner rin=select(l,"Rin",a.getString(R.string.li_crimson_coat_and_uniform_237),a.getString(R.string.li_red_turtleneck_with_white_cross_238));
    Spinner saber=select(l,"Saber",a.getString(R.string.li_blue_and_silver_armor_239),a.getString(R.string.li_white_shirt_and_blue_skirt_240));
    Spinner sakura=select(l,"Sakura",a.getString(R.string.li_school_uniform_241),a.getString(R.string.li_pink_cardigan_242));
    Spinner face=select(l,a.getString(R.string.li_expression_243),a.getString(R.string.li_match_the_pose_244),a.getString(R.string.li_happy_245),a.getString(R.string.li_surprised_246),a.getString(R.string.li_determined_247),a.getString(R.string.li_wink_248));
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
    EditText pose=field(l,a.getString(R.string.li_optional_pose_or_idea_249));
    AlertDialog formDialog=sheet(a.getString(R.string.li_multi_agent_prompt_250),l).setPositiveButton(a.getString(R.string.li_build_84),null).show();
    formDialog.getButton(-1).setOnClickListener(v->{
      try{
        String title=app.getText().toString().trim();if(title.isEmpty()){a.message(a.getString(R.string.li_enter_the_app_name_251));return;}
        String group=cast.getSelectedItem().toString(),idea=pose.getText().toString();
        for(String name:new String[]{"Rin","Saber","Sakura"})
          if(!group.contains(name)&&java.util.regex.Pattern.compile("(?iu)\\b"+name+"\\b").matcher(idea).find()){
            a.message(a.getString(R.string.li_the_pose_mentions_252)+name+a.getString(R.string.li_add_her_to_the_characters_or_change__253));return;
          }
        JSONObject spec=new JSONObject().put("title",title).put("cast",group).put("rin",rin.getSelectedItemPosition())
          .put("saber",saber.getSelectedItemPosition()).put("sakura",sakura.getSelectedItemPosition()).put("face",face.getSelectedItem()).put("pose",idea);
        String text=a.references(spec).text;
        formDialog.dismiss();
        dialog(a.getString(R.string.li_prompt_and_images_254)).setMessage(text).setNeutralButton(a.getString(R.string.li_export_zip_255),(x,y)->{
          a.prefs.edit().putString("kitSpec",spec.toString()).apply();
          a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip").putExtra(Intent.EXTRA_TITLE,"Links-Icon-Kit.zip"),75);
        }).setPositiveButton(a.getString(R.string.li_copy_118),(x,y)->{
          a.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Links Icon",text));
          a.message(a.getString(R.string.li_prompt_copied_attach_the_listed_imag_256));
        }).show();
      }catch(Exception e){a.message(e.toString());}
    });
  }
}
