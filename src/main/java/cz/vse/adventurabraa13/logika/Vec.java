package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code Vec} reprezentuje predmet, s ktorým môže hráč manipulovať v hre.
 * <p>
 * Každý predmet má názov, možnosť prenositeľnosti a (ak je prenositeľný)
 * aj svoju hmotnosť. Neprenositeľné predmety majú hmotnosť {@code null}.
 * <p>
 * Používa sa na manipuláciu s predmetmi v miestnostiach a v batohu.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class Vec {

    private String nazev;
    private boolean prenositelna;
    private Integer hmotnost; // Integer pretoze u neprenositelnych bude hodnota null
    private String obrazok;

    /**
     * Konštruktor pre prenositeľný alebo neprenositeľný predmet so zadanou hmotnosťou.
     *
     * @param nazev        názov predmetu
     * @param prenositelna či je predmet prenositeľný
     * @param hmotnost     hmotnosť predmetu (môže byť {@code null} pre neprenositeľné)
     */
    public Vec(String nazev, boolean prenositelna, Integer hmotnost) {
        this.nazev = nazev;
        this.prenositelna = prenositelna;
        this.hmotnost = hmotnost;
        this.obrazok = obrazok;
    }

    /**
     * Konštruktor pre prenositeľný predmet bez určenej hmotnosti.
     * Prenositeľný predmet získa hmotnosť {@code 0}, inak {@code null}.
     *
     * @param nazev        názov predmetu
     * @param prenositelna či je predmet prenositeľný
     */
    public Vec(String nazev, boolean prenositelna) {
        this.nazev = nazev;
        this.prenositelna = prenositelna;

        if (prenositelna) {
            this.hmotnost = 0;
        } else {
            this.hmotnost = null;
        }
    }

    /**
     * Vráti názov predmetu.
     *
     * @return názov
     */
    public String getNazev() {
        return nazev;
    }

    /**
     * Zisťuje, či je predmet prenositeľný.
     *
     * @return {@code true}, ak je prenositeľný, inak {@code false}
     */
    public boolean isPrenositelna() {
        return prenositelna;
    }

    /**
     * Vráti hmotnosť predmetu.
     *
     * @return hmotnosť alebo {@code null}, ak nie je prenositeľný
     */
    public Integer getHmotnost() {
        return hmotnost;
    }

    @Override
    public String toString() {
        return nazev;
    }

    /**
     * Vráti názov súboru obrázka pre túto vec
     */
    public String getObrazok() {
        return obrazok;
    }
}