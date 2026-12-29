package it.arcana.sakura.chibi;
import java.io.*;
import java.util.*;
import java.util.zip.*;
final class ReferenceKit {
  interface Source {InputStream open(String path)throws IOException;}
  final Map<String,String> files=new LinkedHashMap<>();
  final StringBuilder guide=new StringBuilder();
  final String text;
  void add(String key,String hint){
    boolean png=key.startsWith("ic_");
    String file=(png?"STILE_":"ABITO_")+key+(png?".png":".webp");
    if(files.containsKey(file))return;
    files.put(file,png?key:"refs/"+key+".webp");
    guide.append("• ").append(file).append(" — ").append(hint).append("\n");
  }
  ReferenceKit(String template,String title,String cast,int rin,int saber,int sakura,String face,String pose){
    boolean all=cast.isEmpty(),r=all||cast.contains("Rin"),b=all||cast.contains("Saber"),s=all||cast.contains("Sakura");
    String clothes="";
    if(r&&b&&s)add("ic_discord","Tre figure distinte a più altezze attorno al simbolo.");
    if(r&&b)add("ic_firefox","Coppia in diagonale, corpi visibili e un solo oggetto dominante.");
    if(r&&s)add("ic_reddit","Interazione e sguardi diversi, emblema in primo piano.");
    if(r){
      if(rin==0||all)add("ic_chatgpt","Rin in cappotto, scala della figura rispetto al simbolo dorato.");
      add("ic_camera","Viso di Rin, capelli scuri, occhi turchesi e riflessi.");
      clothes+=rin==0?" Rin con cappotto cremisi aperto, gilet beige, camicia bianca, nastro rosso e gonna nera.":" Rin con dolcevita rosso con croce bianca e gonna nera.";
    }
    if(b){
      add("ic_claude","Proporzioni di Saber e posa raccolta accanto al simbolo.");
      if(!r||all)add("ic_telefono","Ciuffo, treccia e gesto naturale con l’oggetto.");
      clothes+=saber==0?" Saber in blu reale con spallacci argentati e finiture oro.":" Saber con camicia bianca, fiocco e gonna blu navy.";
    }
    if(s){
      add("ic_messaggi","Capelli viola e fiocco di Sakura, rosa dei petali.");
      add("ic_gemini","Movimento di gonna e capelli, mani orientate verso il simbolo.");
      clothes+=sakura==0?" Sakura con gilet beige, camicia bianca, fiocco rosso e gonna nera.":" Sakura con cardigan rosa e gonna lunga crema.";
    }
    if(r&&(all||rin==0))add("rin_cappotto","Cappotto e uniforme di Rin.");
    if(r&&(all||rin==1)){add("rin_maglia","Dolcevita di Rin.");add("rin_maglia_pose","Croce e fiocchi.");}
    if(b&&(all||saber==0)){add("saber_armatura","Spallacci e abito blu.");add("saber_armatura_pose","Gonna e stivali.");}
    if(b&&(all||saber==1))add("saber_camicia","Completo bianco e blu.");
    if(s&&(all||sakura==0))add("sakura_uniforme","Uniforme scolastica.");
    if(s&&(all||sakura==1))add("sakura_cardigan","Completo rosa e crema.");
    text=all?"00_Catalogo.png mostra tutte le icone. Archivio completo. Scegli una sola variante per personaggio. Per il kit personalizzato usa Genera prompt multiagente.\n"+guide:
      template.replace("[guide]",guide).replace("[cast]",cast).replace("[clothes]",clothes).replace("[face]",face).replace("[app]",title).replace("[pose]",pose.trim().isEmpty()?"Inventa un gesto legato alla funzione dell’app":pose);
  }
  void write(ZipOutputStream z,Source src)throws IOException{
    Pack.put(z,"00_LEGGIMI.txt",text.getBytes("UTF-8"));
    for(Map.Entry<String,String> e:files.entrySet())Pack.put(z,e.getKey(),Pack.bytes(src.open(e.getValue()),8000000));
  }
}
