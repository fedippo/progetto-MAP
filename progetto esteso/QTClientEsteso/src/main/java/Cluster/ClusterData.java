package Cluster;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Classe che rappresenta un cluster con tutti i suoi dati.
 * Contiene tutte le informazioni relative a un cluster: numero identificativo,
 * valori del centroide, distanza media e lista degli esempi appartenenti al cluster.
 * @see ClusterExample
 */
public class ClusterData {

    /**
     * Numero identificativo del cluster.
     */
    private final int clusterNumber;

    /**
     * Valori del centroide come stringa formattata.
     */
    private final String centroid;

    /**
     * Distanza media degli esempi dal centroide.
     */
    private final double avgDistance;

    /**
     * Lista osservabile degli esempi appartenenti al cluster.
     */
    private final ObservableList<ClusterExample> examples;

    /**
     * Costruttore della classe ClusterData.
     * @param clusterNumber il numero identificativo del cluster
     * @param centroid i valori del centroide come stringa formattata
     * @param avgDistance la distanza media degli esempi dal centroide
     * @param examples la lista osservabile degli esempi del cluster
     */
    public ClusterData(int clusterNumber, String centroid, double avgDistance, ObservableList<ClusterExample> examples) {
        this.clusterNumber = clusterNumber;
        this.centroid = centroid;
        this.avgDistance = avgDistance;
        this.examples = examples;
    }

    /**
     * Restituisce il numero identificativo del cluster.
     * @return il numero del cluster
     */
    public int getClusterNumber() { return clusterNumber; }

    /**
     * Restituisce i valori del centroide come stringa formattata.
     * @return la stringa rappresentante il centroide
     */
    public String getCentroid() { return centroid; }

    /**
     * Restituisce la distanza media degli esempi dal centroide.
     * @return la distanza media
     */
    public double getAvgDistance() { return avgDistance; }

    /**
     * Restituisce la lista osservabile degli esempi del cluster.
     * @return una vista non modificabile della lista degli esempi
     */
    public ObservableList<ClusterExample> getExamples() {
        return FXCollections.unmodifiableObservableList(examples);
    }
}
