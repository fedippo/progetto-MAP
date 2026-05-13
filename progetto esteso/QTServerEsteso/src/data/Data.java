package data;

import database.*;
import java.sql.SQLException;
import java.util.*;

/**
 * La classe Data modella un dataset caricato da una tabella del database.
 * Gestisce una lista di transazioni e una lista di attributi che descrivono lo schema dei dati
 * @see ContinuousAttribute
 * @see DiscreteAttribute
 * @see ContinuousItem
 * @see DiscreteItem
 * @see Tuple
 * @see database.DbAccess
 * @see database.TableSchema
 * @see database.TableData
 * @see database.Example
 */
public class Data {

    /**
     * Lista di oggetti Example che contiene le transazioni del dataset.
     * Ogni elemento della lista rappresenta una riga (transazione) del dataset.
     */
    private List<Example> data = new ArrayList<Example>();

    /**
     * Numero totale di esempi (transazioni) contenuti nel dataset.
     */
    private int numberOfExamples;

    /**
     * Lista degli attributi che definiscono lo schema del dataset.
     */
    private List<Attribute> attributeSet = new LinkedList<>();

    /**
     * Costruttore della classe Data.
     * Carica i dati di addestramento da una tabella specificata nel database.
     * Inizializza la connessione al database, recupera lo schema della tabella,
     * popola la lista dei dati con le transazioni distinte creando
     * oggetti ContinuousAttribute o DiscreteAttribute a seconda dei metadati.
     * @param TableName Il nome della tabella del database da cui caricare i dati.
     * @throws DatabaseConnectionException Se fallisce la connessione al database.
     * @throws SQLException Se si verifica un errore durante l'esecuzione delle query SQL.
     * @throws EmptySetException Se la tabella specificata è vuota (nessuna tupla trovata).
     * @throws NoValueException Se non è possibile calcolare i valori aggregati (min/max) per gli attributi continui.
     * @throws EmptyDatasetException Se la tabella non contiene alcuna transazione.
     */
    public Data(String TableName) throws DatabaseConnectionException, SQLException,
            EmptySetException, NoValueException, EmptyDatasetException {
        //inizializza la connessione
        DbAccess db = new DbAccess();
        //apre la connessione
        db.initConnection();
        //recupera lo schema della tabella
        TableSchema ts = new TableSchema(db, TableName);
        //prepara il gestore dei dati
        TableData td = new TableData(db);
        //estrae le transazioni (tuple)
        List<Example> transazioni = td.getDistinctTransazioni(TableName);
        //inizializza numberOfExample
        numberOfExamples = transazioni.size();
        if(numberOfExamples==0){throw new EmptyDatasetException("The dataset is empty!");}
        //inizializza data
        data = transazioni;
        //creazione attributeSet
        for(int k=0; k< ts.getNumberOfAttributes(); k++){
            TableSchema.Column column = ts.getColumn(k);
            String columnName = column.getColumnName();

            //controllo se la colonna è numerica e quindi avremo un Continuous attribute o no e avremo un Discrete attribute
            if(column.isNumber()){
                //otteniamo i valori MIN e MAX della colonna
                double min = ((Number) td.getAggregateColumnValue(TableName, column, QUERY_TYPE.MIN)).doubleValue();
                double max = ((Number) td.getAggregateColumnValue(TableName, column, QUERY_TYPE.MAX)).doubleValue();

                attributeSet.add(new ContinuousAttribute(columnName, k, min, max));
            }else{
                //recupero valori distinti
                Set<Object> distinctObject = td.getDistinctColumnValues(TableName, column);
                Set<String> distinctString = new HashSet<>();
                //converte ogni oggetto del set in stringa
                for(Object o : distinctObject){
                    distinctString.add((String) o);
                }

                attributeSet.add(new DiscreteAttribute(columnName, k, distinctString));
            }
        }
        //chiusura connessione
        db.closeConnection();
    }

    /**
     * Restituisce il numero di esempi (transazioni) contenuti nel dataset.
     * @return Il numero di transazioni contenute nella lista dati.
     */
    public int getNumberOfExamples(){
        return numberOfExamples;
    }

    /**
     * Restituisce il numero di attributi (colonne) che compongono ogni esempio del dataset.
     * @return La dimensione della lista degli attributi.
     */
    public int getNumberOfAttributes(){
        return attributeSet.size();
    }

    /**
     * Restituisce lo schema degli attributi del dataset.
     * @return La lista degli oggetti Attribute (DiscreteAttribute o ContinuousAttribute)
     * che compongono lo schema del dataset.
     */
    public List<Attribute> getAttributeSchema(){
        return  attributeSet;
    }

    /**
     * Restituisce il valore dell'attributo nella posizione attributeIndex
     * per la transazione nella posizione exampleIndex.
     * @param exampleIndex L'indice della transazione nella lista dati.
     * @param attributeIndex L'indice dell'attributo nella transazione.
     * @return L'oggetto che rappresenta il valore richiesto.
     */
    public Object getValue(int exampleIndex, int attributeIndex){
        return data.get(exampleIndex).get(attributeIndex);
    }

    /**
     * Crea e restituisce un oggetto Tuple che modella la transazione in posizione index.
     * La tupla contiene una sequenza di oggetti Item (DiscreteItem o ContinuousItem)
     * creati in base al tipo di attributo e al valore presente nella lista dati.
     * @param index L'indice della transazione da recuperare.
     * @return L'oggetto Tuple che rappresenta la transazione specificata.
     */
    public Tuple getItemSet(int index){
        Tuple tuple=new Tuple(attributeSet.size());
        for(int i=0;i<attributeSet.size();i++) {
            Attribute attribute = attributeSet.get(i);

            if (attribute instanceof DiscreteAttribute) {
                tuple.add(new DiscreteItem((DiscreteAttribute) attribute, (String) data.get(index).get(i)), i);
            }else if (attribute instanceof ContinuousAttribute) {
                tuple.add(new ContinuousItem((ContinuousAttribute) attribute, (Double) data.get(index).get(i)), i);
            }

        }

        return tuple;
    }

    /**
     * Restituisce una rappresentazione testuale dell'intero dataset.
     * La stringa include l'intestazione degli attributi e l'elenco di tutti gli esempi con i relativi valori.
     * @return Una stringa che rappresenta il contenuto del dataset.
     */
    public String toString(){

        String stampa = "";
        List<Attribute> schema = getAttributeSchema();
        int numAttributes = getNumberOfAttributes();

        for (int j = 0; j < numAttributes; j++) {
            stampa += schema.get(j).getName();
            if (j < numAttributes - 1) {stampa += ",";}
        }
        stampa += "\n";

        for(int i=0;i<getNumberOfExamples();i++){
            stampa+=i+":";
            for(int j=0;j<numAttributes;j++){
                stampa+=getValue(i,j);
                if (j < numAttributes - 1) {stampa += ",";}
            }
            stampa+="\n";
        }
        return stampa;
    }
}
