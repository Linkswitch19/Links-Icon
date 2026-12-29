package it.arcana.sakura.chibi;
import java.util.*;
import org.json.*;
final class Versions {
  static int[] parse(String v){
    if(!v.matches("[1-9][0-9]{0,4}[.](0|[1-9][0-9]?)([.](0|[1-9][0-9]{0,2}))?"))throw new IllegalArgumentException();
    String[] s=(v+".0").split("[.]");
    int[] n={Integer.parseInt(s[0]),Integer.parseInt(s[1]),Integer.parseInt(s[2])};
    if(n[0]*100000L+n[1]*1000+n[2]-90000>=2100000000L)throw new IllegalArgumentException();
    return n;
  }
  static int compare(String a,String b){
    int[] x=parse(a),y=parse(b);
    for(int i=0;i<3;i++)if(x[i]!=y[i])return Integer.compare(x[i],y[i]);
    return 0;
  }
  static List<String> list(JSONArray releases)throws Exception{
    List<String> out=new ArrayList<>();
    for(int i=0;i<releases.length();i++){
      JSONObject r=releases.getJSONObject(i);
      String t=r.optString("tag_name");
      if(!t.startsWith("v")||r.optBoolean("draft")||r.optBoolean("prerelease"))continue;
      String v=t.substring(1);
      try{parse(v);}catch(IllegalArgumentException ex){continue;}
      JSONArray assets=r.getJSONArray("assets");
      for(int k=0;k<assets.length();k++)if(("Links-Icon-"+v+".apk").equals(assets.getJSONObject(k).optString("name"))){out.add(v);break;}
    }
    out.sort((a,b)->compare(b,a));return out;
  }
}
