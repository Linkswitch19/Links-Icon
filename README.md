# Links Icon · 1.23

In Aggiornamenti → Notifiche aggiornamenti puoi gestire gli avvisi. Con Internet disponibile Android pianifica una verifica circa ogni 24 ore, anche dopo un riavvio. Tocca la notifica per scaricare la nuova release e conferma l’installazione. Dopo l’aggiornamento premi Apri per aggiornare il pack.
Teams e Twitch usano anche le attività di avvio rilevate sul telefono quando generi il pack.
La schermata di preparazione mostra il conteggio delle icone elaborate. La firma e la verifica seguono la generazione delle immagini.
La cornice Cartella ha il centro trasparente e le tre eroine sul bordo inferiore. Nel widget 2×2 tocca il bordo inferiore per modificare le app.
In Crediti → Lingua scegli Italiano, English o Come il telefono. La scelta resta sul dispositivo. Aggiorna tutto mostra solo lo stato del pack e le conferme Android. Per aprire lo Studio usa il pulsante dedicato.
Amazon Luna viene associata anche alla WebAPK rilevata sul dispositivo quando generi Links Icon Pack.
**[Linkswitch19](https://github.com/Linkswitch19) · 2026**

## Scelta della versione

In Aggiornamenti → Scegli versione APK trovi le versioni stabili con APK tra le ultime 100 release. Archivio completo apre GitHub. Scaricare una versione precedente non garantisce il downgrade. Disinstallare elimina dati e chiavi locali.

In Studio sviluppatore → Pubblica release → App scegli Patch, Minor, Major o Personalizzata. Usa X.Y o X.Y.Z con Y da 0 a 99 e Z da 0 a 999. Il workflow rifiuta versioni già pubblicate o inferiori alla base. La scelta manuale pubblica il codice già presente su main. I push delle icone restano automatici e continuano dalla versione più alta.


## Installazione per gli utenti

Installa e apri Links Icon. In Theme Park scegli Links Icon. Se hai installato Links Icon Pack, apri Links Icon per nascondere la voce base e scegli il pacchetto con lo scrigno. Dopo la rimozione del pack riapri Links Icon per ripristinare la voce base. Ogni ZIP di reference include 00_Catalogo.png, la tavola di tutte le icone locali.
Links Icon usa la variante trasparente nel tema. Cartella è un disegno opzionale senza associazione automatica. Alla prima apertura dopo un aggiornamento, se il pack installato è più vecchio, Links Icon sincronizza il catalogo configurato, rigenera il pack e apre la conferma Android. Se necessario riapplica il tema in Theme Park.
Il comando Aggiorna tutto verifica anche il catalogo quando la versione APK è invariata. Gli APK vengono preparati nella cache privata e rimossi dopo la conferma dell’installazione. I download precedenti del browser restano invariati.

Studio → ＋ App mostra anche le app di sistema visibili ad Android. Senza attività di avvio è possibile copiarne il nome. Il filtro controlla il catalogo locale, senza leggere il tema Samsung. Tutte le app è una grafica manuale.

## Cartella Links

Tieni premuta la Home, scegli Widget → Links Icon → Cartella Links e trascina il widget 2×2. Tocca un + per aggiungere una delle quattro app. Tocca le eroine per cambiare o svuotare una posizione. Le app si aprono direttamente. Le scelte restano sul dispositivo. Il widget è separato dalle cartelle di One UI e non ne importa il contenuto.

## Release automatiche

I workflow funzionano sul ramo main. Abilita Actions nel repository e consenti la scrittura dei contenuti ai workflow. Se main richiede una pull request, il commit generato dal workflow del catalogo può essere bloccato. Non disabilitare le protezioni per aggirare un errore.

- **Catalogo**. Le modifiche ai PNG ic_*.png, al catalogo, alla mappa o al generatore attivano catalog.yml. Se l'indice cambia, viene creato un archivio con index.json e i PNG, accompagnato da note su aggiunte, modifiche e rimozioni. Si parte da icons-v1.0.0. Il tag avanza di una patch per pubblicazione. Le release del catalogo non sostituiscono la release principale dell'app.
- **Applicazione**. Ogni modifica alle icone su main avvia anche la compilazione dell’APK completo. Il workflow calcola la patch successiva dai tag Git (1.7, 1.7.1, 1.7.2…). Per una nuova serie imposta versionName X.Y e incrementa versionCode in app/build.gradle. Nessun aggiornamento silenzioso.
- **Firma**. In Settings → Secrets and variables → Actions configura LINKS_KEYSTORE_B64 (contenuto base64 del keystore PKCS12 a chiave singola) e LINKS_KEYSTORE_PASSWORD (password comune al keystore e alla chiave). Usa la stessa chiave per gli aggiornamenti. Non inserire mai questi valori nel codice. Se mancano i Secrets la pubblicazione dell'APK si ferma. Dopo la configurazione puoi rilanciarla da Actions → Pubblica APK Links Icon → Run workflow.
- **Dal telefono**. Collega il repository pubblico su main e un token fine-grained con Contents e Actions in lettura e scrittura. Studio sviluppatore → Pubblica release avvia il workflow scelto sul codice già inviato. Il comando non carica bozze locali. Verifica l'esito su Actions. Un tag esistente non viene sovrascritto.
- **Avviso in app**. Anche senza configurare GitHub, all'apertura della galleria viene controllata la release principale al massimo una volta ogni 24 ore dopo una verifica riuscita. Crediti → Verifica aggiornamenti forza il controllo. Il pulsante Scarica APK apre il download nel browser. Conferma l’aggiornamento in Android. Nessun servizio in background.

## Studio sviluppatore

Quando la modalità sviluppatore è attiva trovi Studio anche in alto nella galleria sugli schermi da 355 dp. In Studio i comandi si spostano a sinistra da 660 dp. Su schermi compatti in orizzontale scorri i comandi se necessario. Tocca una riga per cambiare il PNG o usa la spunta per includere o escludere l’icona.

In Crediti tocca sette volte Versione 1.23. Da quel momento Crediti mostra il pulsante Studio sviluppatore. Il menu consente di disattivare la modalità. I tocchi rendono visibile il menu, l’autorizzazione alla pubblicazione dipende da GitHub.

- Genera prompt multiagente → seleziona gruppo e abiti → Genera → Esporta ZIP. Estrai il testo e allega STILE e ABITO insieme al logo originale. La voce archivio completo contiene tutte le alternative.

- Per usare un fork apri Crea un fork su GitHub e completa la procedura nel browser. In GitHub nella gestione sincronizza autore/repository/main. I repository devono essere pubblici e avere la struttura di Links Icon. Per evitare pubblicazioni sul progetto originale controlla la destinazione prima di confermare.
- In Studio e GitHub → Collega account usa un token fine-grained limitato al repository con Contents in lettura e scrittura. Ricorda su questo dispositivo salva il token cifrato con AES-GCM e una chiave Android Keystore. Senza spunta resta nella sessione. Rimuovi token dal telefono cancella la copia locale. Anche cambiare repository, passare offline o disattivare Studio la elimina. Per revocarlo usa GitHub. Se scade usa Sostituisci token.
- In ＋ App cerca per nome o pacchetto e importa il PNG. Studio salva subito la modifica in locale. Scegli Solo sul telefono oppure verifica destinazione, nome e categoria e premi Pubblica su GitHub. Il commit include PNG normalizzato al 100%, indice e, per le nuove icone, catalogo e mappa con il componente di avvio. Per inviare una modifica in seguito usa Studio e GitHub → Pubblica modifiche locali.
- Il push è diretto e senza forzatura. Richiede un ramo scrivibile. In caso di conflitto ripeti la sincronizzazione e controlla le modifiche locali. Il workflow incluso aggiorna anche i sorgenti generati su main. Se Actions è disabilitato nel fork, esegui tools/generate.py prima della successiva compilazione. Il catalogo online viene aggiornato dal commit anche senza il workflow.
- Il nuovo APK aggiorna l’app, non i sorgenti del repository. Quando importi il progetto in un repository già attivo, conserva le eventuali modifiche successive a PNG, mappe e catalogo.
Il pulsante Crediti apre la scheda del progetto con il link al profilo GitHub.

<img src="app/src/main/res/drawable-nodpi/arcana.png" width="136" alt="Links Icon">

Icon pack Android fan-made ispirato a Fate/stay night. Include PNG trasparenti da 512 × 512, galleria offline, ricerca, categorie, anteprima su due sfondi ed esportazione tramite il selettore di sistema.

## Generatore locale · versione di prova

Apri **Crediti → Studio sviluppatore**. La galleria iniziale mostra i disegni di base. La gestione mostra la selezione effettiva, inclusi gli aggiornamenti remoti e i PNG personali.

1. Spunta le icone da includere. Tocca una riga per sostituire il PNG o ripristinarlo. **＋ App** rileva il componente di avvio di una app installata. Per usare una variante scegli il relativo PNG dalla memoria del telefono.
2. Scegli la dimensione fra 80% e 100%. Il generatore ritaglia i margini trasparenti e centra ogni immagine in 512 × 512. Il launcher determina la dimensione finale sulla Home.
3. Premi **Genera e installa Links Icon Pack**. Se richiesto consenti l'installazione da Links Icon e conferma. Puoi revocare il permesso dopo. Il pack non ha voce di avvio. In Theme Park crea o modifica un tema Icone, riseleziona Links Icon Pack, salva e applica.
4. Ripeti il punto 3 dopo ogni modifica. Il modello supporta 512 icone. I PNG personali devono essere al massimo 2048 × 2048 e 10 MB. Nomi e immagini personali restano sul dispositivo.

La chiave RSA del pacchetto generato vive in Android Keystore. Se disinstalli Links Icon o cancelli i suoi dati puoi perdere la chiave e le personalizzazioni. In quel caso, se Android rifiuta il nuovo pack, rimuovi il precedente Links Icon Pack dalle impostazioni. Conserva gli originali dei tuoi PNG.

## Catalogo online opzionale

Pubblica la radice del progetto su un repository pubblico GitHub. In **GitHub** inserisci autore/repository/main e sincronizza. Il valore precompilato è un esempio. Serve un repository che contenga app/src/main/assets/index.json e i PNG nella struttura del progetto. Usa solo fonti fidate. L'app invia richieste a raw.githubusercontent.com senza account. Controlla l'indice alla riapertura di Gestisci dopo 24 ore o su richiesta, scarica i PNG mancanti e verifica SHA-256 prima di attivare il catalogo. Non funziona in background ad app chiusa. Solo offline riattiva il catalogo incluso. I file scaricati restano nella memoria privata.

Il workflow .github/workflows/catalog.yml rigenera l'indice su push a main per i file grafici e le mappature. Abilita Actions e la scrittura sul ramo per il bot oppure rigenera l'indice a mano e includilo nel commit. Non vengono caricati PNG dal telefono. Per un aggiornamento del catalogo basta pubblicare i dati, senza ricompilare l'app.

## Verifiche

Dopo la compilazione con tools/build-sdk.sh esegui `bash tests/run.sh` su Linux con JDK 17 o 21. Controlla la firma, l'allineamento, le risorse e i PNG di due pacchetti generati sulla JVM. Per ricostruire template.bin e table.bin usa `bash tools/template.sh` con ANDROID_HOME impostato. Il generatore sostituisce i nomi interni p0…p511 con nomi cercabili come ic_firefox e ic_amazon_luna. I test su JVM non coprono Android Keystore, l'installazione su One UI o l'importazione in Theme Park.

Il progetto utilizza Android apksig 4.2.2 (Apache License 2.0) per la firma locale.

## Compilazione

Apri la cartella che contiene settings.gradle in Android Studio. Usa JDK 17, Android SDK Platform 35 e Build Tools 35.0.0. Alla prima sincronizzazione è necessaria la rete.

- Linux o macOS — `./gradlew :app:assembleDebug`
- Windows PowerShell — `.\gradlew.bat :app:assembleDebug`

Il risultato è in `app/build/outputs/apk/debug/app-debug.apk`. La variante di debug usa il suffisso `.dev` per convivere con l'app installata.

In alternativa, su Linux con JDK 17 o 21, Bash, zip e SDK configurato in ANDROID_HOME, esegui `bash tools/build-sdk.sh`. Produce `build/arcana-unsigned.apk`, da firmare prima dell'installazione. La versione viene letta da app/build.gradle.

## Aggiornare le illustrazioni

La cartella [drawable-nodpi](app/src/main/res/drawable-nodpi) contiene i PNG usati dal pack. Per cambiare solo il disegno di Firefox sostituisci `ic_firefox.png` mantenendo nome e formato. Rigenera sempre il catalogo per aggiornare gli hash. I file `arcana.png` e `cover.png` servono invece per l'identità dell'app.

### Aggiungere una nuova app

Esempio fittizio per “Diario lunare”. Sostituisci nome e componente con quelli reali.

1. Esporta un PNG RGBA 512 × 512 con sfondo trasparente. Salvalo in `app/src/main/res/drawable-nodpi/ic_diario_lunare.png`. Usa solo lettere minuscole ASCII, cifre e underscore nel nome del file.
2. In [catalog.json](tools/catalog.json) aggiungi questa coppia alla lista `apps` di una categoria esistente. Se la inserisci in fondo, metti una virgola dopo la coppia precedente.

   ```json
   ["Diario_Lunare", "Diario lunare"]
   ```

3. In [map.txt](tools/map.txt) aggiungi una riga. Il primo campo deve corrispondere esattamente all'identificatore del catalogo. Dopo lo spazio indica il pacchetto e l'attività di avvio separati da una barra. Per più varianti aggiungi altri componenti sulla stessa riga separati da spazi.

   ```text
   Diario_Lunare org.example.diario/org.example.diario.MainActivity
   ```

   Per trovare il componente con ADB su un dispositivo autorizzato, sostituisci il pacchetto di esempio e usa il risultato restituito dal telefono.

   ```sh
   adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER org.example.diario
   ```

4. Dalla radice del progetto esegui `python3 tools/generate.py` oppure `py -3 tools/generate.py` su Windows. Il comando aggiorna `Data.java` e i file `appfilter.xml` e `drawable.xml` sia in assets sia in res/xml. Includi anche questi file nel commit. L'ultimo valore stampato dovrebbe essere `set()`, cioè nessuna icona priva di associazione. Un componente già assegnato viene mantenuto sulla prima icona.
5. Se ci sono più protagoniste, aggiungi anche `R.drawable.ic_diario_lunare` nell'elenco `Arrays.asList` del filtro `cat == 8` in [Gallery.java](app/src/main/java/it/arcana/sakura/chibi/Gallery.java). Mantieni l'ordine delle categorie del catalogo perché i filtri usano indici numerici.
6. Compila, cerca il nome nella galleria e controlla la trasparenza su entrambi gli sfondi. Ricrea il tema in Theme Park e verifica l'associazione sul telefono. Prima di pubblicare una release incrementa la versione come indicato sotto.

## Prompt multiagente

Il modello in app/src/main/assets/prompt.txt viene compilato da ReferenceKit con i nomi delle immagini e istruzioni specifiche per ciascuna. Le tavole in assets/refs vengono distribuite con l’app.

## Firma e pubblicazione

Per una release usa Generate Signed Bundle / APK in Android Studio. Conserva la chiave e le password fuori dal repository. La chiave privata di firma non è inclusa. Per aggiornare quella installazione servono la stessa chiave e un versionCode superiore. Per una distribuzione indipendente scegli un applicationId tuo e modifica anche il package del modello in pack/AndroidManifest.xml.

## Compatibilità e privacy

Android 8 o successivo. In Samsung Theme Park seleziona Links Icon come icon pack e applica il tema. Le associazioni sono candidate e possono variare tra versioni e regioni. Amazon Luna può richiedere la selezione manuale. Calendario statico.

Nessun permesso Internet, pubblicità o tracker. La funzione Verifica app consulta localmente le attività avviabili e può richiedere la creazione di un collegamento sulla Home.

## Crediti

Progetto indipendente, senza affiliazione con TYPE-MOON, Samsung o i marchi raffigurati. Per alcuni identificativi delle attività sono stati consultati i cataloghi di Delta Icons e Arcticons. Nessuna licenza di riutilizzo è assegnata in questo archivio. Verifica le condizioni applicabili alle risorse di terzi prima della distribuzione.
