package it.arcana.sakura.chibi;

import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

final class TokenStore {
  private static final String ALIAS="links-github-v1";
  private final SharedPreferences prefs;
  TokenStore(SharedPreferences prefs){this.prefs=prefs;}
  private KeyStore store()throws Exception{
    KeyStore s=KeyStore.getInstance("AndroidKeyStore");s.load(null);return s;
  }
  void clear(){
    prefs.edit().remove("githubSecret").remove("githubRepo").apply();
    try{store().deleteEntry(ALIAS);}catch(Exception ignored){}
  }
  private Cipher cipher(String repo,int mode,byte[] iv)throws Exception{
    SecretKey key=(SecretKey)store().getKey(ALIAS,null);
    if(key==null && mode==Cipher.ENCRYPT_MODE){
      KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
      g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256).build());
      key=g.generateKey();
    }
    Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
    if(iv==null)c.init(mode,key);else c.init(mode,key,new GCMParameterSpec(128,iv));
    c.updateAAD(repo.getBytes(StandardCharsets.UTF_8));return c;
  }
  void save(String repo,String token)throws Exception{
    Cipher c=cipher(repo,Cipher.ENCRYPT_MODE,null);
    String data=Base64.encodeToString(c.getIV(),Base64.NO_WRAP)+"."+Base64.encodeToString(c.doFinal(token.getBytes(StandardCharsets.UTF_8)),Base64.NO_WRAP);
    if(!prefs.edit().putString("githubRepo",repo).putString("githubSecret",data).commit())
      throw new java.io.IOException("Salvataggio locale non riuscito");
  }
  String read(String repo)throws Exception{
    if(repo.isEmpty()||!repo.equals(prefs.getString("githubRepo","")))return "";
    String[] data=prefs.getString("githubSecret","").split("[.]");
    Cipher c=cipher(repo,Cipher.DECRYPT_MODE,Base64.decode(data[0],Base64.NO_WRAP));
    return new String(c.doFinal(Base64.decode(data[1],Base64.NO_WRAP)),StandardCharsets.UTF_8);
  }
}
