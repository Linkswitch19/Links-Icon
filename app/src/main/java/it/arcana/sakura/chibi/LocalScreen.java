package it.arcana.sakura.chibi;
import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

abstract class LocalScreen extends android.app.Activity {
  protected void attachBaseContext(Context base){
    String choice=base.getSharedPreferences("appearance",0).getString("language","auto");
    Configuration cfg=new Configuration(base.getResources().getConfiguration());
    Locale phone=cfg.getLocales().get(0);
    if("auto".equals(choice))choice="it".equals(phone.getLanguage())?"it":"en";
    cfg.setLocale(Locale.forLanguageTag(choice));
    super.attachBaseContext(base.createConfigurationContext(cfg));
  }
  String localized(String value){
    switch(value){
      case "Telefono": return getString(R.string.li_phone_267);
      case "Messaggi": return getString(R.string.li_messages_268);
      case "Galleria": return getString(R.string.li_gallery_269);
      case "Impostazioni": return getString(R.string.li_settings_132);
      case "Orologio": return getString(R.string.li_clock_270);
      case "Calcolatrice": return getString(R.string.li_calculator_271);
      case "Rubrica": return getString(R.string.li_contacts_272);
      case "Calendario": return getString(R.string.li_calendar_273);
      case "Archivio": return getString(R.string.li_my_files_274);
      case "Registratore vocale": return getString(R.string.li_voice_recorder_275);
      case "Cartella": return getString(R.string.li_folder_276);
      case "Tutte le app": return getString(R.string.li_all_apps_277);
      case "Google Foto": return getString(R.string.li_google_photos_278);
      case "Impostazioni microG": return getString(R.string.li_microg_settings_279);
      case "APK troppo grande": return getString(R.string.li_apk_too_large_257);
      case "Download incompleto": return getString(R.string.li_incomplete_download_258);
      case "Indirizzo di download non valido": return getString(R.string.li_invalid_download_address_259);
      default:return value;
    }
  }
}
