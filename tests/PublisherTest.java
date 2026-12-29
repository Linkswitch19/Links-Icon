package it.arcana.sakura.chibi;
import java.util.*;
import java.nio.file.*;
import org.json.*;
class PublisherTest{
 static String head="abc";
 static int writes=0;
 public static void main(String[] args)throws Exception{
  Publisher p=new Publisher((method,path,data)->{
   if(path.startsWith("/contents/"))return new JSONObject().put("content",Base64.getEncoder().encodeToString(Files.readAllBytes(Path.of(path.substring(10,path.indexOf('?'))))));
   if(path.startsWith("/git/ref/"))return new JSONObject().put("object",new JSONObject().put("sha",head));
   if(path.startsWith("/git/commits/"))return new JSONObject().put("tree",new JSONObject().put("sha","def"));
   if(method.equals("PATCH")){if(data.getBoolean("force"))throw new AssertionError();writes++;}
   return new JSONObject().put("sha","new");
  },"main");
  JSONObject row=new JSONObject().put("id","user1").put("name","Test").put("components",new JSONArray().put("test.app/test.app.Main"));
  if(new JSONArray(p.prepare(row,"ic_test",new byte[1],"sha",2)).length()!=new JSONArray(Files.readString(Path.of("app/src/main/assets/index.json"))).length()+1||p.files.size()!=4)throw new AssertionError();
  head="other";
  try{p.commit("test");throw new AssertionError();}catch(java.io.IOException expected){}
  if(writes!=0)throw new AssertionError();
  head="abc";p.commit("test");
  JSONObject base=new JSONArray(Files.readString(Path.of("app/src/main/assets/index.json"))).getJSONObject(0);
  p.prepare(base,base.getString("id"),new byte[1],"sha",1);
  if(p.files.size()!=2)throw new AssertionError();
  p.commit("replace");
  if(writes!=2)throw new AssertionError();
  System.out.println("OK publish, replace, conflict");
 }
}
