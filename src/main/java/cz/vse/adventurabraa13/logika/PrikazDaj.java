package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazDaj} implementuje príkaz "daj",
 * ktorý umožňuje hráčovi darovať alebo odovzdať predmet nejakej postave v aktuálnom priestore.
 * <p>
 * Príkaz sa používa napríklad pri plnení úloh alebo pri špeciálnych interakciách (napr. zrada Markusa).
 * <p>
 * Príklad použitia: <pre>daj Rudolf obvaz</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazDaj implements IPrikaz {

    private static final String NAZEV = "daj";
    private HerniPlan plan;
    private Batoh batoh;

    /**
     * Konštruktor triedy.
     *
     * @param herniPlan odkaz na aktuálny herný plán
     * @param batoh     hráčov inventár
     */
    public PrikazDaj(HerniPlan herniPlan, Batoh batoh) {
        this.plan = herniPlan;
        this.batoh = batoh;
    }

    /**
     * Vykonanie príkazu "daj". Overí platnosť postavy a predmetu,
     * následne spustí logiku interakcie medzi hráčom a postavou.
     *
     * @param parametry očakáva sa meno postavy a názov predmetu
     * @return výstupná správa po vykonaní interakcie
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length < 2) {
            return "Zadaj meno postavy a názov predmetu. Napr.: daj Rudolf obvaz";
        }

        String menoPostavy = parametry[0];
        String nazovPredmetu = parametry[1];

        Prostor aktualny = plan.getAktualniProstor();
        Postava postava = aktualny.getPostava(menoPostavy);

        if (postava == null) {
            return "Taká postava tu nie je.";
        }

        if (!batoh.obsahujeVec(nazovPredmetu)) {
            return "Nemáš pri sebe predmet '" + nazovPredmetu + "'.";
        }

        Vec vec = batoh.getVec(nazovPredmetu);

        //Špeciálna logika pre Markusa a mapu pokladu
        if (postava.getMeno().equalsIgnoreCase("Markus") &&
                vec.getNazev().equalsIgnoreCase("mapa_pokladov")) {

            plan.getProstorPodlaNazvu("HlavnaChodba").odstranPostavu("Markus");
            plan.nastavMarkusUtoci(true);
            plan.nastavMarkusZradca(true);
            aktualny.setPopis("Markus zmizol v temnote a chodba ostala tichá. Napriek jeho neprítomnosti máš pocit, že niečo stále sleduje každý tvoj krok.");
        }

        String vysledok;
        if (postava.getMeno().equalsIgnoreCase("Rudolf")) {
            vysledok = postava.interakciaRudolf(vec, batoh);
        } else {
            vysledok = postava.interakciaMarkus(vec, batoh);
        }
        return vysledok;
    }

    /**
     * @return názov príkazu ako reťazec ("daj")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}