package utility;

import javafx.scene.control.Button;

/**
 * Classe di utilità per la gestione stilistica dinamica dei componenti JavaFX.
 * Fornisce metodi statici per standardizzare l'aspetto dei pulsanti dell'applicazione,
 * gestendo in modo programmatico gli stili CSS e gli effetti di transizione
 * al passaggio del mouse (hover).
 */
public class ButtonColor {

    /**
     * Costruttore privato per impedire l'istanziazione della classe.
     * Questa è una classe di utilità con soli metodi statici.
     */
    private ButtonColor(){}

    /**
     * Costruisce una stringa CSS per stilizzare un pulsante.
     * @param color    il colore di sfondo
     * @param radius   il raggio degli angoli in pixel
     * @param minWidth la larghezza minima in pixel
     * @param minHeight l'altezza minima in pixel
     * @return la stringa CSS formattata
     */
    private static String buildStyle(String color, int radius, int minWidth, int minHeight) {
        return String.format(
                "-fx-background-color: %s; -fx-text-fill: white; " +
                        "-fx-background-radius: %d; -fx-cursor: hand; " +
                        "-fx-min-width: %dpx; -fx-min-height: %dpx;",
                color, radius, minWidth, minHeight);
    }

    /**
     * Configura l'aspetto grafico di un pulsante e definisce il comportamento al passaggio del mouse.
     * Il metodo genera internamente stringhe CSS basate sui parametri forniti e le applica
     * al pulsante. Gestisce inoltre gli eventi {@code MouseEntered} e {@code MouseExited}
     * per simulare l'effetto hover.
     * @param b          Il riferimento al {@link Button} da configurare.
     * @param baseColor  Stringa rappresentante il colore di sfondo predefinito.
     * @param hoverColor Stringa rappresentante il colore di sfondo quando il mouse è sopra il componente.
     * @param radius     Il raggio di curvatura degli angoli espresso in pixel.
     * @param minWidth   La larghezza minima che il pulsante deve assumere.
     * @param minHeight  L'altezza minima che il pulsante deve assumere.
     */
    public static void configuraHover(Button b, String baseColor, String hoverColor,
                                      int radius, int minWidth, int minHeight) {

        String stileBase  = buildStyle(baseColor,  radius, minWidth, minHeight);
        String stileHover = buildStyle(hoverColor, radius, minWidth, minHeight);

        b.setStyle(stileBase);
        b.setOnMouseEntered(e -> b.setStyle(stileHover));
        b.setOnMouseExited(e -> b.setStyle(stileBase));
    }
}