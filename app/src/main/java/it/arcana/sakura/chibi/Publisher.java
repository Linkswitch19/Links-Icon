package it.arcana.sakura.chibi;

import java.io.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

final class Publisher {
  interface Api { JSONObject call(String method,String path,JSONObject payload)throws Exception; }
  final Api api;
  final String branch;
  String head,tree;
  final Map<String,byte[]> files=new LinkedHashMap<>();
  Publisher(Api api,String branch){this.api=api;this.branch=branch;}
  JSONObject get(String path)throws Exception{return api.call("GET",path,null);}
  String read(String path)throws Exception{
    String data=get("/contents/"+path+"?ref="+head).getString("content");
    return new String(Base64.getMimeDecoder().decode(data),StandardCharsets.UTF_8);
  }
  void put(String path,String content){files.put(path,content.getBytes(StandardCharsets.UTF_8));}
  String current()throws Exception{return get("/git/ref/heads/"+branch).getJSONObject("object").getString("sha");}
  String prepare(JSONObject row,String id,byte[] png,String hash,int category)throws Exception{
    files.clear();
    if(!id.matches("ic_[a-z0-9_]{1,85}"))throw new IOException("Usa lettere minuscole, numeri e underscore.");
    head=current();
    tree=get("/git/commits/"+head).getJSONObject("tree").getString("sha");
    String root="app/src/main/";
    JSONArray index=new JSONArray(read(root+"assets/index.json"));
    JSONArray cats=new JSONArray(read("tools/catalog.json"));
    String map=read("tools/map.txt");
    String label=row.getString("name");
    boolean fresh=row.getString("id").startsWith("user");
    JSONObject match=null;
    for(int i=0;i<index.length();i++){
      JSONObject existing=index.getJSONObject(i);
      if(existing.getString("id").equals(id))match=existing;
      if(fresh){
        JSONArray a=existing.getJSONArray("components");
        for(int k=0;k<a.length();k++)if(a.getString(k).equals(row.getJSONArray("components").getString(0)))
          throw new IOException("App già nel catalogo. Sincronizza e modifica la voce esistente.");
      }
    }
    if(fresh){
      if(match!=null||index.length()>=512)throw new IOException("Nome già in uso o catalogo pieno.");
      String name=id.substring(3);
      String component=row.getJSONArray("components").getString(0);
      if(!component.matches("[A-Za-z0-9_.$-]+/[A-Za-z0-9_.$-]+"))throw new IOException("Componente non valido");
      cats.getJSONObject(category).getJSONArray("apps").put(new JSONArray().put(name).put(label));
      put("tools/catalog.json",cats.toString(2)+"\n");
      put("tools/map.txt",map.trim()+"\n"+name+" "+component+"\n");
      match=new JSONObject().put("id",id).put("name",label).put("components",row.getJSONArray("components"));
      index.put(match);
    }else{
      if(!id.equals(row.getString("id"))||match==null||!match.getString("sha").equals(row.optString("sha")))
        throw new IOException("La versione remota è diversa. Sincronizza prima di pubblicare.");
      if(hash.equals(match.getString("sha")))throw new IOException("Immagine già pubblicata.");
    }
    match.put("sha",hash);
    put(root+"assets/index.json",index.toString());
    files.put(root+"res/drawable-nodpi/"+id+".png",png);
    return index.toString();
  }
  String commit(String message)throws Exception{
    if(files.isEmpty()||!current().equals(head))throw new IOException("Il ramo è cambiato. Ripeti il confronto.");
    JSONArray entries=new JSONArray();
    for(Map.Entry<String,byte[]> f:files.entrySet()){
      JSONObject blob=api.call("POST","/git/blobs",new JSONObject().put("encoding","base64")
        .put("content",Base64.getEncoder().encodeToString(f.getValue())));
      entries.put(new JSONObject().put("path",f.getKey()).put("mode","100644").put("type","blob").put("sha",blob.getString("sha")));
    }
    String next=api.call("POST","/git/trees",new JSONObject().put("base_tree",tree).put("tree",entries)).getString("sha");
    String sha=api.call("POST","/git/commits",new JSONObject().put("message",message).put("tree",next)
      .put("parents",new JSONArray().put(head))).getString("sha");
    api.call("PATCH","/git/refs/heads/"+branch,new JSONObject().put("sha",sha).put("force",false));
    return sha;
  }
}
