# Autore
Federico Ippino

# Introduzione al QTminer

QTminer è un'applicazione di clustering distribuito basata sull'algoritmo Quality Threshold (QT).  
Il sistema utilizza un'architettura Client-Server: il **server** accede al database MySQL ed esegue i calcoli, mentre il **client** offre un'interfaccia grafica JavaFX moderna per configurare i parametri, avviare l'analisi e visualizzare i risultati.

## Cos'è il clustering?

Il clustering è una tecnica di data mining che raggruppa oggetti simili tra loro in insiemi chiamati cluster.  
Gli elementi dello stesso cluster risultano più simili tra loro che rispetto agli elementi di altri cluster.  
Questo metodo è utile in vari ambiti, tra cui analisi di mercato, bioinformatica e riconoscimento di pattern.

## Breve descrizione di QTminer

QTminer usa l'algoritmo Quality Threshold, che crea cluster includendo tutti gli elementi la cui distanza dal centroide è inferiore o uguale a un raggio scelto dall'utente.  
A differenza di altri metodi come K-Means, non richiede di specificare a priori il numero di cluster.  
La modalità distribuita migliora le prestazioni e la scalabilità quando si lavora con dataset di grandi dimensioni.


# Requisiti

Per usare QTminer occorre:

- JRE/JDK 17 o superiore  
- JavaFX SDK (incluso nella distribuzione del client)  
- MySQL installato e attivo con il database `MapDB` configurato  


# Configurazione del Database

Il server si connette al database MySQL con i seguenti parametri predefiniti, configurati nella classe `DbAccess`:

- **Host:** `localhost`  
- **Porta:** `3306`  
- **Database:** `MapDB`  
- **Utente:** `MapUser`  
- **Password:** `map`  

Per modificare questi valori è sufficiente aggiornare i campi corrispondenti nella classe `DbAccess.java` lato server.


# Istruzioni di avvio

1. Aprire la cartella run
2. Avviare il server con start_server.bat
3. Avviare il client con start_client.bat

Il server deve essere avviato per primo per permettere al client di connettersi correttamente.  
Se la connessione fallisce, il client mostra immediatamente un alert di errore e si chiude.


# Istruzioni di utilizzo

QTminer permette tre modalità operative principali, accessibili dal menu principale.

![Menu principale](immagini/menu.png)

### 5.1. Carica dati da DB

Permette di caricare una tabella dal database MySQL, visualizzarne il contenuto e avviare il clustering specificando un raggio.

### 5.2. Carica cluster da file

Permette di visualizzare rapidamente i centroidi dei cluster salvati in una sessione precedente, selezionando il file direttamente da una lista proposta dall'applicazione.

### 5.3. Come funziona

Apre una schermata informativa con la guida teorica sull'algoritmo QT, l'architettura del sistema e le istruzioni rapide d'uso.


# Carica dati da DB

![Schermata Visualizza Dati](immagini/visualizzaDati.png)

* **Funzione:** Questa è la modalità principale per avviare un nuovo processo di clustering. Il Client raccoglie il nome della tabella, recupera i dati dal Server e li mostra in una tabella interattiva prima di procedere all'analisi.

* **Interfaccia e Parametri:**
    * **Nome tabella:** Nome della tabella MySQL da cui estrarre i dati (es. `playtennis`).
    * **Pulsante "Carica":** Invia la richiesta al Server e popola la TableView con i dati ricevuti.

* **Processo:**
    1. L'utente inserisce il nome della tabella e preme **Carica**.
    2. Il Server estrae le transazioni distinte dalla tabella specificata.
    3. I dati vengono visualizzati nella TableView con colonne dinamiche generate automaticamente dallo schema della tabella.
    4. L'utente verifica i dati e preme **Clusterizza >** per passare alla schermata successiva.

* **Navigazione:**
    * **Clusterizza >** — disponibile solo dopo aver caricato correttamente una tabella. Se si tenta di procedere senza dati caricati, l'applicazione mostra un alert di errore.
    * **Torna indietro** — ritorna al menu principale.

* **Output di Esempio (Visualizzato):** Una TableView con le colonne della tabella (es. `outlook`, `temperature`, `humidity`, `wind`, `play`) e tutte le righe distinte del dataset.


# Esecuzione del Clustering

![Schermata Clustering](immagini/cluster.png)

* **Funzione:** Questa schermata permette di impostare il **raggio** dell'algoritmo QT e avviare il clustering sul dataset precedentemente caricato. I risultati vengono mostrati come card visive stilizzate.

* **Interfaccia e Parametri:**
    * **Raggio (radius):** Il valore massimo per la distanza dal centroide. Definisce la soglia di qualità per l'algoritmo QT. Deve essere un numero positivo maggiore di zero.
    * **Pulsante "Esegui Clustering":** Invia il raggio al Server e avvia l'algoritmo.

* **Processo:**
    1. Il Server esegue l'algoritmo QT sul dataset caricato usando il raggio fornito.
    2. Il set di cluster risultante viene inviato al Client per la visualizzazione.
    3. I cluster vengono mostrati come **card** nell'area centrale, con intestazione, tabella degli esempi e distanza media.

* **Struttura di ogni card:**
    * **CLUSTER #N** — numero identificativo del cluster (in blu) e centroide in grigio corsivo.
    * **Tabella esempi** — lista di tutti gli esempi del cluster con la distanza individuale dal centroide.
    * **Distanza Media** — valore dell'AvgDistance evidenziato in azzurro nel footer della card.

* **Errori gestiti:**
    * Se il raggio è troppo grande e tutte le tuple finiscono in un unico cluster, il Server restituisce un errore e il Client mostra un alert. Ridurre il raggio e riprovare.
    * Se il campo raggio è vuoto o non numerico, l'applicazione mostra un avviso prima di contattare il server.

* **Salvataggio:** Dopo aver ottenuto i risultati, è possibile salvarli premendo il pulsante **Salva su file** (vedi sezione successiva).

* **Navigazione:**
    * **Salva su file** — apre la finestra modale di salvataggio.
    * **Torna al menu** — ritorna al menu principale.


# Salvataggio dei Risultati su File

![Finestra Salva su File](immagini/salvaSuFile.png)

* **Funzione:** Questa finestra modale permette di **salvare il ClusterSet** calcolato nell'ultima sessione di clustering in un file binario sul server. Il file può essere ricaricato in futuro senza rieseguire l'algoritmo.

* **Interfaccia e Parametri:**
    * **Campo nome file:** Nome descrittivo per il file di salvataggio, senza estensione (es. `playtennis_r2`).
    * **Pulsante "Salva":** Invia la richiesta di serializzazione al server.
    * **Pulsante "Annulla":** Chiude la finestra senza effettuare operazioni.

* **Processo:**
    1. L'utente inserisce il nome del file e preme **Salva**.
    2. Il Server serializza il `ClusterSet` corrente e lo scrive nella directory `saves/`.
    3. In caso di successo, appare un alert di conferma e la finestra si chiude automaticamente.

* **Comportamento:**
    * **Se il campo è vuoto:** L'applicazione mostra un alert di avviso e non invia la richiesta.
    * **Se esiste già un file con lo stesso nome:** Il file precedente viene sovrascritto.

* **Nota:** La directory `saves/` viene creata automaticamente dal server al primo salvataggio se non esiste.


# Carica Cluster da File

![Schermata Scelta File](immagini/sceltaFile.png)

* **Funzione:** Questa modalità permette di **caricare i centroidi di un'analisi di clustering precedentemente salvata** su disco e visualizzarli, senza dover rieseguire l'algoritmo QT né ricaricare il database.

* **Interfaccia e Parametri:**
    * **Menu a tendina (ChoiceBox):** Mostra automaticamente la lista di tutti i file presenti nella directory `saves/` del server. Popolata al caricamento della schermata.
    * **Selezione automatica:** Non è necessario premere alcun pulsante: non appena si seleziona un file dalla lista, i cluster vengono caricati e visualizzati.

* **Processo:**
    1. All'apertura della schermata, il Client richiede al Server la lista dei file disponibili (comando `4`).
    2. L'utente seleziona il file desiderato dalla ChoiceBox.
    3. Il Client richiede al Server di caricare il file (comando `3`).
    4. I centroidi dei cluster vengono visualizzati come card nell'area centrale.

* **Output:** Ogni card mostra il numero del cluster e il valore del centroide. Non vengono mostrati gli esempi dettagliati né la distanza media, poiché il dataset originale non è disponibile in questa sessione.

* **Errori gestiti:**
    * Se la directory `saves/` è vuota o non contiene file, il Server risponde con un messaggio di errore e il Client mostra un alert informativo.
    * Se il file selezionato è corrotto o non leggibile, viene mostrato un alert di errore.

* **Navigazione:**
    * **Torna al Menu** — ritorna alla schermata principale.


# Come funziona (Guida Teorica)

* **Funzione:** Questa schermata fornisce una guida teorica interattiva e scorrevole sull'algoritmo QT e sull'architettura del sistema. È accessibile dal menu principale tramite il pulsante **Come funziona**.

* **Contenuto:** La schermata è divisa in quattro sezioni:
    1. **Cos'è il Data Mining e il Clustering** — introduzione ai concetti fondamentali.
    2. **Come funziona l'algoritmo Quality Threshold (QT)** — spiegazione iterativa del processo con i tre passi dell'algoritmo.
    3. **Architettura Client-Server** — descrizione del ruolo del server (calcolo, database) e del client (interfaccia, parametri).
    4. **Guida Rapida all'Uso** — riepilogo operativo delle tre funzionalità principali.

* **Navigazione:** Al termine della lettura, premere il pulsante **HO CAPITO** per tornare al menu principale.


# Protocollo di Comunicazione Client-Server

La comunicazione avviene tramite socket TCP con oggetti Java serializzati. Il Client invia un codice intero per identificare l'operazione richiesta.

| Codice | Operazione            | Parametri inviati       | Risposta del Server                                        |
|--------|-----------------------|-------------------------|------------------------------------------------------------|
| `0`    | Carica tabella DB     | Nome tabella (String)   | `OK` + rappresentazione CSV del dataset                    |
| `1`    | Esegui clustering     | Raggio (Double)         | `OK` + numero cluster (Integer) + stringa cluster          |
| `2`    | Salva su file         | Nome file (String)      | `OK`                                                       |
| `3`    | Carica da file        | Nome file (String)      | `OK` + stringa dei centroidi                               |
| `4`    | Lista file salvati    | (nessuno)               | `OK` + array nomi file (String)                            |

In caso di errore, il Server risponde con una stringa che inizia con `KO:` seguita dal messaggio di errore. Il Client intercetta questa risposta e la mostra all'utente tramite un alert.


# Interpretazione dei risultati

Di seguito un esempio reale ottenuto dal client dopo l'esecuzione del clustering sulla tabella `playtennis` con raggio `2.5`:

```
1:Centroid=(overcast,0.1,normal,strong,yes)
Examples:
[overcast,0.1,normal,strong,yes] dist=0.0
AvgDistance=0.0

2:Centroid=(rain,0.0,normal,weak,yes)
Examples:
[rain,0.0,normal,weak,yes] dist=0.0
[rain,12.0,normal,weak,yes] dist=0.3380281690140845
AvgDistance=0.16901408450704225

3:Centroid=(sunny,30.3,high,weak,no)
Examples:
[sunny,30.3,high,weak,no] dist=0.0
[sunny,30.3,high,strong,no] dist=1.0
[sunny,13.0,high,weak,no] dist=0.4873239436619718
AvgDistance=0.49577464788732395
```

### Cosa significano questi valori?

- **Centroid=(...)** indica il punto centrale del cluster, un esempio reale del dataset che rappresenta il gruppo.  
- **Examples** elenca tutti gli elementi assegnati al cluster in questa esecuzione.  
- **dist=...** indica la distanza di ciascun elemento dal centroide; più è bassa, più l'elemento è simile al centro del cluster.  
- **AvgDistance** è la distanza media tra tutti gli elementi del cluster e il centroide: misura la coesione del gruppo.

### Interpretazione generale

- Cluster con un solo elemento avranno sempre `AvgDistance=0`.  
- Cluster con `AvgDistance` bassa (< 0.3) sono molto coesi: gli elementi si assomigliano molto.  
- Cluster con `AvgDistance` alta (> 0.6) sono eterogenei: considerare di ridurre il raggio.  
- Molti cluster con un solo elemento indicano un raggio troppo piccolo: aumentarlo per ottenere gruppi più significativi.  
- Un unico cluster con tutti gli elementi indica un raggio troppo grande: il Server segnala l'errore e il Client mostra un alert.


# Note importanti

- Il server MySQL deve essere attivo prima di avviare il server QTMiner.  
- Il server QTMiner deve essere avviato prima del client.  
- I file di salvataggio sono in formato binario (serializzazione Java): non modificarli manualmente per evitare corruzione.  
