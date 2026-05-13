# Autore
Federico Ippino

# Introduzione al QTMiner

QTMiner è un'applicazione di clustering distribuito basata sull'algoritmo Quality Threshold (QT).  
Il sistema utilizza un'architettura Client-Server e permette l'analisi di grandi quantità di dati prelevati da database MySQL.

## Cos'è il clustering?

Il clustering è una tecnica di data mining che raggruppa oggetti simili tra loro in insiemi chiamati cluster.  
Gli elementi dello stesso cluster risultano più simili tra loro che rispetto agli elementi di altri cluster.  
Questo metodo è utile in vari ambiti, tra cui analisi di mercato, bioinformatica e riconoscimento di pattern.

## Breve descrizione di QTMiner

QTMiner usa l'algoritmo Quality Threshold, che crea cluster includendo tutti gli elementi la cui distanza dal centroide è inferiore o uguale a un raggio scelto dall'utente.  
A differenza di altri metodi, evita la creazione di cluster di bassa qualità.  
La modalità distribuita migliora le prestazioni e la scalabilità quando si lavora con dataset di grandi dimensioni.

# Requisiti

Per usare QTMiner occorre:

- JRE/JDK 8 o superiore  
- MySQL installato e attivo  
- Database `MapDB` configurato con utente `MapUser`

# Istruzioni di avvio

1. Aprire la cartella `run` del progetto.  
2. Avviare il server con `server.bat`.  
3. Avviare il client con `client.bat`.  

Il server deve essere avviato per primo, in ascolto sulla porta **8080**, per permettere al client di connettersi correttamente.

# Istruzioni di utilizzo

All'avvio, il client si connette automaticamente al server e mostra il menu principale con due opzioni:

```
(1) Carica cluster da file
(2) Carica dati da database
(1/2):
```

## 1. Caricamento da Database (opzione 2)

Consente di ottenere i dati direttamente da una tabella MySQL ed eseguire il clustering.  
Procedura:

1. Selezionare l'opzione `2` (Carica dati da database).
2. Inserire il nome della tabella da caricare.
3. Inserire il raggio da utilizzare per il clustering (deve essere un valore maggiore di 0).

I cluster vengono calcolati e mostrati a video con il numero di cluster trovati e i dettagli di ciascuno:

Al termine del clustering, il programma chiede se si desidera salvare i risultati su file:

```
Vuoi salvare i cluster su file? (y/n)
```

In caso affermativo, inserire il nome del file in cui salvare il clustering.  
Il file verrà salvato sul lato server e potrà essere caricato in seguito con l'opzione 1.

Alla fine è possibile ripetere il clustering con un raggio diverso sullo stesso dataset:

```
Vuoi ripetere?(y/n)
```

## 2. Caricamento da File (opzione 1)

Consente di caricare cluster già generati e salvati in precedenza sul server.  
Procedura:

1. Selezionare l'opzione `1` (Carica cluster da file).
2. Inserire il nome del file in cui è stato salvato il clustering.

Il caricamento da file funziona solo se esiste già un file di clustering salvato con quel nome sul server.  
Viene mostrata a video la rappresentazione sintetica dei centroidi dei cluster caricati.

# Interpretazione dei risultati

Di seguito un esempio reale ottenuto dal client:

![esempioCluster](immagini/esempioCluster.png)

### Cosa significano questi valori?

- **Centroid=(...)** indica il punto centrale del cluster, un esempio reale del dataset che rappresenta il cluster.  
- **Examples** elenca tutti gli elementi appartenenti al cluster.  
- **dist=...** indica la distanza di ciascun elemento dal centroide; più è bassa, più l'elemento è simile al centro del cluster.  
- **AvgDistance** è la distanza media tra tutti gli elementi del cluster e il centroide.

### Interpretazione generale

- Cluster con un solo elemento avranno sempre `AvgDistance=0.0`.  
- Cluster con più elementi mostrano la distanza di ogni esempio dal centroide e la distanza media complessiva.  
- Modificando il raggio si possono ottenere cluster più piccoli e numerosi o cluster più grandi e pochi.  
- Se il raggio scelto è troppo grande, tutte le tuple finiscono in un unico cluster: in questo caso il server risponde con un messaggio di errore.

# Note importanti

- Il server MySQL deve essere attivo prima di avviare il server.  
- Il server deve essere avviato prima del client.  
- Il raggio deve essere un valore numerico positivo maggiore di 0.  
- I file di clustering vengono salvati e letti sul lato server, non sul lato client.  