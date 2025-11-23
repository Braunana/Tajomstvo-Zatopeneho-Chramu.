// Domácí úkol – dedičnosť
package cz.vse.adventurabraa13.logika;

/**
 * Trieda ExplozivnaVec reprezentuje špeciálny typ veci, ktorá môže explodovať.
 * Dedi od triedy Vec a je vždy prenositeľná.
 * <p>
 * Používa sa napríklad na dynamit alebo iné výbušné predmety v hre.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class ExplozivnaVec extends Vec {

    /**
     * Vytvorí novú explozívnu vec s daným názvom a hmotnosťou.
     *
     * @param nazev    Názov veci
     * @param hmotnost Hmotnosť veci
     */
    public ExplozivnaVec(String nazev, int hmotnost) {
        super(nazev, true, hmotnost);
    }
    //
     //
    /**
     * Aktivuje explóziu danej veci.
     *
     * @return Textový popis explózie
     */
    public String vybuchni() {
        return "Dynamit explodoval!";
    }
}