package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazInventar} reprezentuje príkaz na zobrazenie
 * aktuálneho obsahu batohu hráča.
 * <p>
 * Po zadaní príkazu "inventar" sa hráčovi vypíše celková váha vecí,
 * voľná kapacita a zoznam vecí, ktoré má momentálne v batohu.
 * <p>
 * Tento príkaz slúži na orientáciu hráča počas hry.
 * <p>
 * Príklad použitia: <pre>inventar</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazInventar implements IPrikaz {

    private static final String NAZEV = "inventar";
    private Batoh batoh;
    //
    /**
     * Konštruktor príkazu.
     *
     * @param batoh hráčov batoh, ktorého obsah sa má zobraziť
     */
    public PrikazInventar(Batoh batoh) {
        this.batoh = batoh;
    }

    /**
     * Vykoná príkaz "inventar" – zobrazí aktuálny stav batohu.
     * Vrátane využitej a voľnej kapacity a zoznamu uložených vecí.
     *
     * @param parametry neočakávajú sa žiadne parametre
     * @return textový výpis obsahu batohu
     */
    @Override
    public String provedPrikaz(String... parametry) {
        int aktualnaHmotnost = batoh.getAktualnaHmotnost();
        int kapacita = batoh.getKapacita();
        int volneMiesto = kapacita - aktualnaHmotnost;

        StringBuilder vypis = new StringBuilder();
        vypis.append("Použité miesto: ").append(aktualnaHmotnost).append("\n");
        vypis.append("Voľné miesto: ").append(volneMiesto).append("\n");

        if (batoh.getObsah().isEmpty()) {
            vypis.append("Batoh je prázdny.");
        } else {
            vypis.append("Veci v batohu:\n");
            for (Vec vec : batoh.getObsah()) {
                vypis.append("- ").append(vec.getNazev())
                        .append(" (").append(vec.getHmotnost()).append(")\n");
            }
        }

        return vypis.toString();
    }

    /**
     * @return názov príkazu ako reťazec ("inventar")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}
