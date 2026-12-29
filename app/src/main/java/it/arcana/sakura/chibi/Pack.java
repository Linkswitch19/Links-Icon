package it.arcana.sakura.chibi;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import java.security.cert.X509Certificate;
import com.android.apksig.ApkSigner;

final class Pack {
  // Preserve resource indexes while replacing the two UTF-8 string pools
  // (file paths and entry names) in our fixed aapt2 template.
  static Buffer pool(java.nio.ByteBuffer b,int start,Map<String,String> names)throws IOException{
    int n=b.getInt(start+8),data=start+b.getInt(start+20);
    if(b.getInt(start+16)!=256||b.getInt(start+12)!=0)throw new IOException("Formato modello inatteso");
    Buffer body=new Buffer(),strings=new Buffer(),out=new Buffer();
    body.ints(n,0,256,28+4*n,0);
    for(int i=0;i<n;i++){
      int at=data+b.getInt(start+28+i*4);
      String old=new String(b.array(),at+2,b.get(at+1)&255,"UTF-8");
      byte[] raw=names.getOrDefault(old,old).getBytes("UTF-8");
      if(raw.length>=128)throw new IOException("Nome icona troppo lungo");
      body.ints(strings.size());strings.write(raw.length);strings.write(raw.length);
      strings.write(raw);strings.write(0);
    }
    while(strings.size()%4!=0)strings.write(0);
    body.append(strings);out.chunk(1,28,body);return out;
  }
  static String path(String id){return "res/drawable-nodpi-v4/"+id+".png";}
  static byte[] rename(byte[] table,List<String> ids)throws IOException{
    Map<String,String> names=new HashMap<>();
    Set<String> seen=new HashSet<>();
    for(int i=0;i<ids.size();i++){
      String id=ids.get(i);
      if(!id.matches("ic_[a-z0-9_]{1,85}")||!seen.add(id))throw new IOException("Nome icona non valido: "+id);
      names.put("p"+i,id);names.put(path("p"+i),path(id));
    }
    java.nio.ByteBuffer b=java.nio.ByteBuffer.wrap(table).order(java.nio.ByteOrder.LITTLE_ENDIAN);
    int pkg=12+b.getInt(16),keys=pkg+b.getInt(pkg+276),tail=keys+b.getInt(keys+4);
    Buffer result=new Buffer();
    result.write(table,0,12);result.append(pool(b,12,names));
    int pos=result.size();result.write(table,pkg,keys-pkg);result.append(pool(b,keys,names));
    result.write(table,tail,table.length-tail);
    byte[] bytes=result.toByteArray();
    java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).putInt(4,bytes.length).putInt(pos+4,bytes.length-pos);
    return bytes;
  }
  interface Source { byte[] read(int id) throws Exception; }
  static byte[] bytes(InputStream in,int max)throws IOException{
    try(InputStream s=in){
      ByteArrayOutputStream b=new ByteArrayOutputStream();
      byte[] t=new byte[32768]; int n;
      while((n=s.read(t))!=-1){
        if(b.size()+n>max)throw new IOException("File troppo grande");
        b.write(t,0,n);
      }
      return b.toByteArray();
    }
  }
  // Android binary XML. All tags and attributes here use unqualified string values.
  static class Buffer extends ByteArrayOutputStream{
    void half(int n){write(n);write(n>>>8);}
    void ints(int... a){for(int n:a){half(n);half(n>>>16);}}
    void append(Buffer b){write(b.buf,0,b.count);}
    void chunk(int type,int header,Buffer b){half(type);half(header);ints(b.size()+8);append(b);}
  }
  static byte[] xml(Map<String,Integer> map,List<String> idsList,boolean binary)throws Exception{
    StringBuilder s=new StringBuilder("<resources>\n");
    Buffer events=new Buffer(),strings=new Buffer(),offset=new Buffer();
    Map<String,Integer> ids=new LinkedHashMap<>();
    ArrayList<String[]> nodes=new ArrayList<>();
    nodes.add(new String[]{"resources"});
    if(map==null)for(int i=0;i<idsList.size();i++)nodes.add(new String[]{"item","drawable",idsList.get(i)});
    else for(Map.Entry<String,Integer> e:map.entrySet()){
      if(!e.getKey().matches("[A-Za-z0-9_.$-]+/[A-Za-z0-9_.$-]+"))throw new IOException("Componente non valido: "+e.getKey());
      nodes.add(new String[]{"item","component","ComponentInfo{"+e.getKey()+"}","drawable",idsList.get(e.getValue())});
    }
    for(String[] a:nodes){
      for(String v:a)if(!ids.containsKey(v)){
        ids.put(v,ids.size());offset.ints(strings.size());
        strings.half(v.length());for(char c:v.toCharArray())strings.half(c);strings.half(0);
      }
      Buffer b=new Buffer();b.ints(1,-1,-1,ids.get(a[0]),0x140014,a.length/2,0);
      if(a.length>1)s.append("<item");
      for(int i=1;i<a.length;i+=2){
        int value=ids.get(a[i+1]); b.ints(-1,ids.get(a[i]),value,0x03000008,value);
        s.append(" ").append(a[i]).append("=\"").append(a[i+1]).append("\"");
      }
      events.chunk(0x102,16,b);
      if(a.length>1){s.append("/>\n");end(events,ids.get("item"));}
    }
    if(!binary)return s.append("</resources>\n").toString().getBytes("UTF-8");
    end(events,0);
    while(strings.size()%4!=0)strings.write(0);
    Buffer pool=new Buffer(),body=new Buffer(),result=new Buffer();
    pool.ints(ids.size(),0,0,28+offset.size(),0);pool.append(offset);pool.append(strings);
    body.chunk(1,28,pool);body.append(events);result.chunk(3,8,body);return result.toByteArray();
  }
  static void end(Buffer e,int id){Buffer b=new Buffer();b.ints(1,-1,-1,id);e.chunk(0x103,16,b);}
  static void put(ZipOutputStream z,String name,byte[] bytes)throws IOException{
    ZipEntry e=new ZipEntry(name);
    if(name.equals("resources.arsc")){
      CRC32 crc=new CRC32();crc.update(bytes);
      e.setMethod(ZipEntry.STORED);e.setCompressedSize(bytes.length);e.setSize(bytes.length);e.setCrc(crc.getValue());
    }
    z.putNextEntry(e);z.write(bytes);z.closeEntry();
  }
  static void make(InputStream template,byte[] tableBytes,File tmp,File out,Source src,List<String> idsList,Map<String,Integer> map,PrivateKey key,X509Certificate cert)throws Exception{
    int count=idsList.size();
    if(count<1||count>512)throw new IOException("Seleziona da 1 a 512 icone");
    try(ZipInputStream in=new ZipInputStream(template);ZipOutputStream z=new ZipOutputStream(new FileOutputStream(tmp))){
      z.setLevel(1);
      // First entry starts at byte 30 + 14 = 44, aligned for Android 11+.
      put(z,"resources.arsc",rename(tableBytes,idsList));
      ZipEntry e;
      while((e=in.getNextEntry())!=null){
        String n=e.getName();
        if(n.startsWith("res/xml/"))continue;
        if(n.matches("res/drawable[^/]*/p[0-9]+.png")){
          int i=Integer.parseInt(n.substring(n.lastIndexOf('/')+2,n.length()-4));
          if(i<count){put(z,path(idsList.get(i)),src.read(i));continue;}
        }
        ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[8192];int r;
        while((r=in.read(buf))!=-1)b.write(buf,0,r);
        if(!n.equals("resources.arsc")) put(z,n,b.toByteArray());
      }
      for(boolean bin:new boolean[]{false,true})for(boolean filter:new boolean[]{true,false})
        put(z,(bin?"res/xml/":"assets/")+(filter?"appfilter":"drawable")+".xml",xml(filter?map:null,idsList,bin));
    }
    ApkSigner.SignerConfig signer=new ApkSigner.SignerConfig.Builder("links",key,Collections.singletonList(cert)).build();
    new ApkSigner.Builder(Collections.singletonList(signer)).setInputApk(tmp).setOutputApk(out)
      .setMinSdkVersion(26).setV1SigningEnabled(false).setV2SigningEnabled(true).setV3SigningEnabled(false).setV4SigningEnabled(false).build().sign();
  }
}
