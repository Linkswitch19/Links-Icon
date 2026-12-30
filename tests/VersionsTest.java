package it.arcana.sakura.chibi;
import org.json.*;
class VersionsTest{
 public static void main(String[] args)throws Exception{
  JSONArray arr=new JSONArray();
  for(String v:new String[]{"1.4","1.10","1.4.2","1.5","2.0","2.1"}){
   arr.put(new JSONObject().put("tag_name","v"+v).put("draft",v.equals("2.0")).put("prerelease",v.equals("2.1")).put("assets",new JSONArray().put(new JSONObject().put("name","Links-Icon-"+v+(v.equals("1.5")?".zip":".apk")))));
  }
  arr.put(new JSONObject().put("tag_name","icons-v1.0.0"));
  if(!Versions.list(arr).toString().equals("[1.10, 1.4.2, 1.4]")||Versions.compare("1.4","1.4.0")!=0)throw new AssertionError();
 }
}
