package Cluster;


/**
 * Classe che rappresenta un esempio all'interno di un cluster.
 * Contiene la stringa rappresentante l'esempio e la sua distanza dal centroide
 * del cluster.
 */
public class ClusterExample {

    /**
     * stringa rappresentante l'esempio.
     */
    private final String exampleString;

    /**
     * distanza dell'esempio dal centroide.
     */
    private final double distance;

    /**
     * Costruttore della classe ClusterExample.
     * @param exampleString la stringa rappresentante l'esempio
     * @param distance la distanza dell'esempio dal centroide del cluster
     */
    public ClusterExample(String exampleString, double distance) {
        this.exampleString = exampleString;
        this.distance = distance;
    }

    /**
     * Restituisce la stringa rappresentante l'esempio.
     * @return la stringa dell'esempio
     */
    public String getExampleString() { return exampleString; }

    /**
     * Restituisce la distanza dell'esempio dal centroide.
     *
     * @return la distanza dal centroide
     */
    public double getDistance() { return distance; }
}
