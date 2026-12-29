package it.arcana.sakura.chibi;
import java.nio.file.*;
import java.util.zip.*;
public class ReferenceKitTest {
 public static void main(String[] args)throws Exception{
  Path root=Paths.get("app/src/main");
  String template=Files.readString(root.resolve("assets/prompt.txt"));
  for(String group:new String[]{"","Rin","Saber","Sakura","Rin e Sakura","Saber e Sakura","Rin e Saber","Rin, Saber e Sakura"}){
   for(int n=0;n<8;n++){
    ReferenceKit kit=new ReferenceKit(template,"GitHub Codespaces, ambiente di sviluppo cloud",group,n&1,n>>1&1,n>>2,group.equals("Rin e Saber")?"Rin concentrata, Saber sorridente":"Felice",
     !group.equals("Rin e Saber")?"":"Segui soprattutto Firefox per le proporzioni. Rin seduta a sinistra di tre quarti digita su un portatile visto di lato, con una sola tastiera rivolta verso di lei. Sul retro del coperchio rivolto a noi campeggia il simbolo GitHub bianco su smalto prugna bordato d’oro. Il piccolo emblema azzurro di VS Code è appuntato in basso a destra sul coperchio. Saber, in ginocchio a destra appena più in alto, guarda il lato interno dello schermo e indica l’angolo superiore senza coprire i loghi. Non mostrare il codice sul retro");
    if(group.isEmpty()&&kit.files.size()!=17)throw new AssertionError();
    if(group.equals("Rin")&&kit.text.replace("Osserva la varietà delle pose di Rin, Saber e Sakura.", "").contains("Saber"))throw new AssertionError();
    boolean demo=group.equals("Rin e Saber")&&n==0;
    try(ZipOutputStream z=new ZipOutputStream(demo&&args.length>0?Files.newOutputStream(Paths.get(args[0])):java.io.OutputStream.nullOutputStream())){
      kit.write(z,path->Files.newInputStream(root.resolve(path.startsWith("refs/")?"assets/"+path:"res/drawable-nodpi/"+path+".png")));
    }
   }
  }
 }
}
