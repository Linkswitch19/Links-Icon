# Links Icon · 1.0.2

**[Linkswitch19](https://github.com/Linkswitch19) · 2026**

Il pulsante Crediti apre la scheda del progetto con il link al profilo GitHub.

<img src="app/src/main/res/drawable-nodpi/arcana.png" width="136" alt="Links Icon">

Icon pack Android fan-made ispirato a Fate/stay night. Include 89 PNG trasparenti da 512 × 512, galleria offline, ricerca, categorie, anteprima su due sfondi ed esportazione tramite il selettore di sistema.

## Generatore locale · versione di prova

Apri **Gestisci e installa icone**. La galleria iniziale mostra i disegni di base. La gestione mostra la selezione effettiva, inclusi gli aggiornamenti remoti e i PNG personali.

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

In alternativa, su Linux con JDK 17 o 21, Bash, zip e SDK configurato in ANDROID_HOME, esegui `bash tools/build-sdk.sh`. Produce `build/arcana-unsigned.apk`, da firmare prima dell'installazione. Se cambi versione, aggiorna anche i parametri dello script.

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

## Prompt multiagente per le prossime icone

Allega i PNG originali pertinenti tra quelli qui sotto insieme al logo dell'app da personalizzare. Se il team ha accesso al repository, può aprirli direttamente.

| Rin | Sakura | Saber | Duo | Trio |
|---|---|---|---|---|
| ![Camera](app/src/main/res/drawable-nodpi/ic_camera.png) | ![Messaggi](app/src/main/res/drawable-nodpi/ic_messaggi.png) | ![Telefono](app/src/main/res/drawable-nodpi/ic_telefono.png) | ![Firefox](app/src/main/res/drawable-nodpi/ic_firefox.png) | ![Discord](app/src/main/res/drawable-nodpi/ic_discord.png) |

Copia il blocco e sostituisci i campi tra parentesi quadre.

```text
Progetto Links Icon · Linkswitch19
App [nome e funzione] | ID [identificatore] | Protagoniste [scelta o automatico]
Riferimenti [logo dell'app e PNG del pack] | Vincoli [eventuali richieste]

Crea una singola icona originale per ciascuna app nello stile delle reference.
Coordina agenti distinti e fai verificare i risultati da un revisore indipendente.
Se non puoi attivare agenti separati, dichiaralo e svolgi i passaggi in sequenza.

1. Coordinatore
Leggi catalog.json e confronta le icone esistenti. Assegna ogni app a una
protagonista o a un gruppo di due o tre. Bilancia le presenze nella serie.
Registra ID, concept, responsabile, revisioni e stato di ogni icona.

2. Direzione artistica
Confronta ic_camera, ic_messaggi, ic_telefono, ic_firefox e ic_discord.
Conserva proporzioni chibi giapponesi, volti grandi, guance rosate, occhi
luminosi, linee bruno scuro modulabili, cel shading a più toni, riflessi
pittorici e luce dall'alto a sinistra. Mantieni la stessa densità di dettaglio.
Rin Tohsaka ha occhi turchesi, capelli castano scuro con due code e fiocchi
neri. Scegli un solo abito: dolcevita rosso con sottile croce bianca oppure
cappotto cremisi su gilet cammello, camicia bianca e nastro rosso senza croce.
Sakura Matou ha capelli viola lisci, fiocco laterale rosso, occhi viola,
camicia bianca, gilet beige e nastro bordeaux.
Saber ha capelli biondi, chignon intrecciato, ciuffo arcuato, nastro blu,
occhi verdi e abito blu reale e avorio con finiture oro e argento.

3. Concept e illustrazione
Proponi due composizioni distinte, scegli la più leggibile a 48 px e disegnala.
Usa un unico simbolo grande in primo piano e una posa legata alla funzione.
Per i gruppi accosta i volti e lascia che le mani interagiscano con l'oggetto.
Mantieni la silhouette e i colori distintivi del logo. Usa solo le tre eroine
indicate. Evita mascotte casuali, sfondi pieni, cornici, testo aggiuntivo,
firme sul disegno, effetto plastica 3D e decorazioni ripetute.
Genera ogni illustrazione separatamente in alta risoluzione su vera trasparenza.

4. Revisione indipendente
Confronta ogni risultato con almeno due PNG del pack. Verifica occhi, fiocchi,
vestiti, mani, capelli, leggibilità del simbolo e assenza di artefatti.
Esamina a 48, 64 e 96 px su fondo rosa chiaro e viola scuro. Se il soggetto
è tagliato, il logo ambiguo o il tratto incoerente, richiedi una nuova versione
e controllala di nuovo. Distingui i controlli effettuati da quelli mancanti.

5. Consegna
Esporta ic_[id_minuscolo].png in RGBA 512 × 512. Centra senza deformare.
Come nella Max Edition, punta a circa 510 px sul lato lungo del disegno,
lasciando margini trasparenti e preservando ogni ciocca. Consegna PNG,
anteprima comparativa e breve esito della revisione. Attendi approvazione
prima di sostituire i file del progetto o compilare un APK.
```

## Firma e pubblicazione

Per una release usa Generate Signed Bundle / APK in Android Studio. Conserva la chiave e le password fuori dal repository. La firma della versione 1.0.2 distribuita separatamente non è inclusa. Per aggiornare quella installazione servono la stessa chiave e un versionCode superiore. Per una distribuzione indipendente scegli un applicationId tuo e modifica anche il package del modello in pack/AndroidManifest.xml.

## Compatibilità e privacy

Android 8 o successivo. In Samsung Theme Park seleziona Links Icon Pack come icon pack e applica il tema. Le 411 associazioni sono candidate e possono variare tra versioni e regioni. Amazon Luna può richiedere la selezione manuale. Calendario statico.

Nessun permesso Internet, pubblicità o tracker. La funzione Verifica app consulta localmente le attività avviabili e può richiedere la creazione di un collegamento sulla Home.

## Crediti

Progetto indipendente, senza affiliazione con TYPE-MOON, Samsung o i marchi raffigurati. Per alcuni identificativi delle attività sono stati consultati i cataloghi di Delta Icons e Arcticons. Nessuna licenza di riutilizzo è assegnata in questo archivio. Verifica le condizioni applicabili alle risorse di terzi prima della distribuzione.
