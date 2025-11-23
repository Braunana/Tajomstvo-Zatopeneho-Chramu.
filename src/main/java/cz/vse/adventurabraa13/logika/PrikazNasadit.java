package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazNasadit} reprezentuje príkaz na nasadenie vecí z batohu.
 * <p>
 * Tento príkaz umožňuje hráčovi nasadiť špeciálne predmety (napr. amulet, potápačské okuliare, zlatú masku),
 * ktoré sú potrebné na postup hrou. Po nasadení sa daná vec odstráni z batohu a označí ako aktívna.
 * <p>
 * Príklad použitia: <pre>nasadit amulet</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazNasadit implements IPrikaz {

    private static final String NAZEV = "nasadit";
    private Batoh batoh;

    /**
     * Konštruktor príkazu.
     *
     * @param batoh hráčov batoh, z ktorého sa vec nasadzuje
     */
    public PrikazNasadit(Batoh batoh) {
        this.batoh = batoh;
    }

    /**
     * Vykoná príkaz "nasadit" – umožní hráčovi nasadiť špeciálny predmet.
     * Predmet sa musí nachádzať v batohu a musí patriť medzi povolené typy (amulet, maska, okuliare).
     *
     * @param parametry očakáva sa názov veci na nasadenie
     * @return výstupná hláška s výsledkom príkazu
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Čo si chceš nasadiť? Zadaj názov veci z batohu.";
        }

        String nazovVeci = parametry[0];

        if (!batoh.obsahujeVec(nazovVeci)) {
            return "Takú vec nemáš v batohu.";
        }

        if (!nazovVeci.equals("amulet") && !nazovVeci.equals("zlata_maska") && !nazovVeci.equals("potapacske_okuliare")) {
            return "Túto vec si nemôžeš nasadiť.";
        }

        batoh.nasadVec(nazovVeci);
        batoh.vyberVec(nazovVeci);
        return "Nasadil si si: " + nazovVeci + ".";
    }

    /**
     * @return názov príkazu ako reťazec ("nasadit")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}