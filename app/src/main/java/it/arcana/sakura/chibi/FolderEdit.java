package it.arcana.sakura.chibi;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.Bundle;
import android.widget.*;
import java.util.*;
public class FolderEdit extends LocalScreen {
  int id;
  public void onCreate(Bundle b){
    super.onCreate(b);
    id=getIntent().getIntExtra("id",-1);
    int pos=getIntent().getIntExtra("pos",-1);
    if(id<0||pos>3){finish();return;}
    if(pos>=0){pick(pos);return;}
    String[] choices=new String[4];
    for(int i=0;i<4;i++){
      String title;
      try{
        ComponentName name=ComponentName.unflattenFromString(FolderWidget.prefs(this).getString(FolderWidget.key(id,i),""));
        title=getPackageManager().getActivityInfo(name,0).loadLabel(getPackageManager()).toString();
      }catch(Exception ignored){title=getString(R.string.li_add_app_113);}
      choices[i]=(i+1)+"   "+title;
    }
    new AlertDialog.Builder(this).setTitle(getString(R.string.li_edit_folder_146)).setItems(choices,(d,i)->pick(i))
      .setOnCancelListener(d->finish()).show();
  }
  void set(int i,String component){
    FolderWidget.prefs(this).edit().putString(FolderWidget.key(id,i),component).apply();
    FolderWidget.draw(this,id,FolderWidget.catalog(this));finish();
  }
  void pick(int pos){
    PackageManager pm=getPackageManager();
    List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
    Collections.sort(apps,new ResolveInfo.DisplayNameComparator(pm));
    ArrayList<String> labels=new ArrayList<>(),matches=new ArrayList<>();
    ArrayList<Integer> indices=new ArrayList<>();
    for(ResolveInfo app:apps)labels.add(app.loadLabel(pm)+"\n"+app.activityInfo.packageName);
    LinearLayout l=new LinearLayout(this);l.setOrientation(1);
    EditText q=new EditText(this);Ui.search(q,getString(R.string.li_search_by_app_or_package_name_105));l.addView(q);
    ListView list=new ListView(this);l.addView(list,-1,getResources().getDisplayMetrics().heightPixels/2);
    ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,matches);list.setAdapter(adapter);
    q.addTextChangedListener(new android.text.TextWatcher(){
      public void beforeTextChanged(CharSequence t,int a,int b,int c){}
      public void onTextChanged(CharSequence t,int a,int b,int c){}
      public void afterTextChanged(android.text.Editable t){
        String term=t.toString().trim().toLowerCase(Locale.ROOT);
        matches.clear();indices.clear();
        for(int i=0;i<labels.size();i++)if(labels.get(i).toLowerCase(Locale.ROOT).contains(term)){
          indices.add(i);matches.add(labels.get(i));
        }
        adapter.notifyDataSetChanged();list.setSelection(0);
      }
    });
    q.setText("");
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle(getString(R.string.li_slot_147)+(pos+1)).setView(l)
      .setNeutralButton(getString(R.string.li_clear_148),(d,w)->set(pos,null)).setNegativeButton(getString(R.string.li_cancel_16),(d,w)->finish())
      .setOnCancelListener(d->finish()).show();
    list.setOnItemClickListener((v,row,n,key)->{
      ActivityInfo app=apps.get(indices.get(n)).activityInfo;
      dialog.dismiss();set(pos,app.packageName+"/"+app.name);
    });
  }
}
