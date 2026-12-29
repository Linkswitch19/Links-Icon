package it.arcana.sakura.chibi;
import java.io.*;
import java.util.*;
import java.security.*;
import java.nio.file.*;
import java.util.zip.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
class PackTest {
 public static void main(String[] args)throws Exception{
   Path dir=Path.of(args[0]),base=Path.of("app/src/main/assets");
   KeyStore k=KeyStore.getInstance("PKCS12");
   char[] pass="testpass".toCharArray();
   k.load(Files.newInputStream(dir.resolve("test.p12")),pass);
   Map<String,Integer> m=new LinkedHashMap<>();
   List<String> icons=new ArrayList<>();
   NodeList nodes=DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(base.resolve("appfilter.xml").toFile()).getElementsByTagName("item");
   for(int i=0;i<nodes.getLength();i++){
     Element e=(Element)nodes.item(i);
     String name=e.getAttribute("drawable"),c=e.getAttribute("component");
     if(!icons.contains(name))icons.add(name);
     m.put(c.substring(14,c.length()-1),icons.indexOf(name));
   }
   NodeList listed=DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(base.resolve("drawable.xml").toFile()).getElementsByTagName("item");
   for(int i=0;i<listed.getLength();i++){String name=((Element)listed.item(i)).getAttribute("drawable");if(!icons.contains(name))icons.add(name);}
   for(String mode:new String[]{"all","one"}){
     if(mode.equals("one")){m.clear();m.put("test.app/test.app.Main",0);icons.subList(1,icons.size()).clear();}
     File apk=dir.resolve(mode+".apk").toFile();
     Pack.make(Files.newInputStream(base.resolve("template.bin")),Files.readAllBytes(base.resolve("table.bin")),dir.resolve("tmp.apk").toFile(),apk,
       i->Files.readAllBytes(Path.of("app/src/main/res/drawable-nodpi/"+icons.get(i)+".png")),icons,m,
       (PrivateKey)k.getKey("test",pass),(java.security.cert.X509Certificate)k.getCertificate("test"));
     try(ZipFile zip=new ZipFile(apk)){
       for(int i=0;i<icons.size();i++){
         if(!Arrays.equals(zip.getInputStream(zip.getEntry(Pack.path(icons.get(i)))).readAllBytes(),
           Files.readAllBytes(Path.of("app/src/main/res/drawable-nodpi/"+icons.get(i)+".png"))))throw new AssertionError();
       }
     }
     System.out.println(icons.size()+" PNG / "+m.size()+" mappings");
   }
 }
}
