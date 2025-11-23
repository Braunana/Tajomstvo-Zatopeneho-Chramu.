// Domáci úkol – návrhový vzor: Command pattern
package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazVyhod} implementuje herný príkaz "vyhod",
 * ktorý umožňuje hráčovi vyhodiť predmet z batohu do aktuálneho priestoru.
 * <p>
 * Ak ide o špeciálny predmet (napr. zapálený dynamit), vykoná sa špeciálna akcia.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazVyhod implements IPrikaz {

    private static final String NAZEV = "vyhod";
    private HerniPlan plan;
    private Batoh batoh;
    private Hra hra;

    /**
     * Konštruktor príkazu "vyhod"
     *
     * @param herniPlan aktuálny herný plán
     * @param hra       hlavna hra
     */
    public PrikazVyhod(HerniPlan herniPlan, Hra hra) {
        this.plan = herniPlan;
        this.batoh = Batoh.getInstance(); // Singleton
        this.hra = hra;
    }

    /**
     * Metóda vykonáva príkaz "vyhod".
     * <p>
     * Skontroluje, či hráč zadal názov veci, ktorú chce vyhodiť,
     * či ju má v batohu a ak ide o špeciálny predmet (napr. dynamit),
     * vykoná sa osobitná logika (napr. explózia).
     *
     * @param parametry očakáva sa názov veci na vyhodenie
     * @return správa pre hráča o výsledku
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Čo chceš vyhodiť? Zadaj názov veci.";
        }

        String nazovVeci = parametry[0];
        Prostor aktualny = plan.getAktualniProstor();

        if (!batoh.obsahujeVec(nazovVeci)) {
            return "Takú vec v batohu nemáš.";
        }

        Vec vec = batoh.vyberVec(nazovVeci);

        // Domáci úkol – špecializovaná dědičná funkcionalita pre dynamit
        if (vec instanceof ExplozivnaVec dynamit &&
                nazovVeci.equalsIgnoreCase("dynamit") &&
                plan.jeDynamitZapaleny()) {

            plan.zrusBombTimer();
            plan.setDynamitZapaleny(false);

            if (aktualny.getNazev().equalsIgnoreCase("Zaval")) {
                plan.odstranPrekazkuZaval();
                aktualny.setPopis("Balvany sú preč. V miestnosti zostal len prach, trhliny v stenách a jemný zápach po výbušnine.");

                plan.nastavZavalOdpaleny(true);
                plan.setAktualniProstor(plan.getAktualniProstor());

                return dynamit.vybuchni() + "\nVýbuch rozmetal balvany. Môžeš pokračovať do Jaskyne pokladov!" +
                        "\nVýchody: VelkaHala, JaskynaPokladov";
            } else {
                hra.setKonecHry(true);
                return dynamit.vybuchni() + "\nDynamit ti vybuchol v rukách. Zomrel si.\n\n>>> KONIEC HRY <<<";
            }
        }

        // Normálne vyhodenie
        aktualny.vlozVec(vec);
        return "Vyhodil si vec '" + nazovVeci + "' do priestoru.";
    }

    /**
     * @return názov príkazu ako reťazec ("vyhod")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}