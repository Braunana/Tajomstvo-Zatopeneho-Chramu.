// Domácí úkol – dedičnosť
package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code Nepriatel} predstavuje nepriateľskú postavu v hre.
 * <p>
 * Rozširuje triedu {@link Postava} a pridáva výstražnú hlášku pri útoku.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class Nepriatel extends Postava {

    /**
     * Konštruktor vytvorí nového nepriateľa so zadaným menom a popisom.
     *
     * @param meno  meno nepriateľa
     * @param popis popis nepriateľa
     */
    public Nepriatel(String meno, String popis) {
        super(meno, popis);
    }

    /**
     * Vracia výstražnú hlášku, ktorú nepriateľ vysloví pri útoku.
     */
    public String hrozba() {

        return "Zrazu sa z výšky ozve výkrik a zo stropu na teba dopadne Markus v oblaku prachu!\n" +
                "„Prekvapenie!“ zarehoce sa, šmarí ti piesok do očí a vytasí meč.\n" +
                getMeno() + ": „Dúfal si, že sa ma zbavíš? Tvoja tvár bude moja trofej, hrdina!“";
    }
}