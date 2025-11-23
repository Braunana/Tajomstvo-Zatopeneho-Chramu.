package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazOdpovedz} reprezentuje príkaz, ktorým hráč odpovedá
 * na hádanku položenej postavou v miestnosti.
 * <p>
 * Príkaz vyžaduje zadanie mena postavy a odpovede na hádanku.
 * <p>
 * Príklad použitia: <pre>odpovedz Sofia ohen</pre>
 * <p>
 * Tento príkaz umožňuje interakciu so špecifickými postavami ako je Sofia.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazOdpovedz implements IPrikaz {

    private static final String NAZEV = "odpovedz";
    private HerniPlan plan;

    /**
     * Konštruktor triedy.
     *
     * @param herniPlan herný plán, z ktorého sa získava aktuálna miestnosť a postavy
     */
    public PrikazOdpovedz(HerniPlan herniPlan) {
        this.plan = herniPlan;
    }

    /**
     * Vykoná príkaz "odpovedz". Skontroluje, či je postava prítomná,
     * a odošle odpoveď na jej hádanku.
     *
     * @param parametry očakáva sa meno postavy a odpoveď
     * @return textový výstup podľa toho, či je odpoveď správna alebo chybná
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length < 2) {
            return "Zadaj meno postavy a tvoju odpoveď. Napr: odpovedz Sofia mrtva";
        }

        String menoPostavy = parametry[0];
        String odpoved = parametry[1];
        Prostor aktualny = plan.getAktualniProstor();
        Postava postava = aktualny.getPostava(menoPostavy);

        if (postava == null) {
            return "Taká postava tu nie je.";
        }

        String vysledok = postava.interakciaHadanka(odpoved, aktualny);

        if (vysledok.toLowerCase().contains("správne") && postava.getMeno().equalsIgnoreCase("Sofia")) {
            aktualny.odstranPostavu("Sofia");
            aktualny.setPopis("Voda sa ticho vlní v tichej sieni. Sofia tu už nie je, zostala po nej len otvorená truhla.");

            vysledok += "\nSofia zhorela na popol, zostal po nej len kus kože.";
        }

        return vysledok;
    }

    /**
     * Vracia názov príkazu.
     *
     * @return reťazec "odpovedz"
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}
