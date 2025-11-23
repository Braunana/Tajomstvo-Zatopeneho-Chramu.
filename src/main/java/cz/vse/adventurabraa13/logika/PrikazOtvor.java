package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazOtvor} reprezentuje príkaz na otváranie rôznych objektov v hre,
 * ako sú truhly, portály alebo dvere.
 * <p>
 * Tento príkaz spracováva kontext aktuálneho priestoru a podľa typu cieľa (napr. "truhla",
 * "portal", "dvere") vykoná zodpovedajúcu akciu – otvorenie truhly a zobrazenie jej obsahu,
 * aktiváciu portálu alebo otvorenie dverí v podvodnej pasáži.
 * <p>
 * Príklad použitia: <pre>otvor truhla</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazOtvor implements IPrikaz {

    private static final String NAZEV = "otvor";
    private HerniPlan plan;

    /**
     * Konštruktor príkazu "otvor".
     *
     * @param herniPlan herný plán, ktorý obsahuje informácie o miestnostiach a ich stave
     */
    public PrikazOtvor(HerniPlan herniPlan) {
        this.plan = herniPlan;
    }

    /**
     * Vykoná príkaz "otvor" – umožňuje hráčovi otvoriť:
     * <p>
     * truhlu (ak je prítomná)
     * portál (v portálovej miestnosti)
     * dvere (v podvodnej pasáži)
     * <p>
     * Ak je cieľ neplatný alebo sa v danom priestore nenachádza, vypíše sa chybová správa.
     *
     * @param parametry očakáva sa jeden parameter – cieľ otvorenia
     * @return výstupná správa pre hráča
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Čo chceš otvoriť? (napr. 'truhlu' alebo 'dvere')";
        }

        String ciel = parametry[0].toLowerCase();
        Prostor aktualnyProstor = plan.getAktualniProstor();

        // Otvorenie truhly, ak je prítomná
        if (ciel.equals("truhla")) {
            if (!aktualnyProstor.jeTruhlaPritomna()) {
                return "Tu žiadna truhla nie je.";
            }

            if (aktualnyProstor.getTruhlaObsah().isEmpty()) {
                return "Truhla je prázdna.";
            }

            aktualnyProstor.otvorTruhlu();

            StringBuilder vypis = new StringBuilder("Otvoril si truhlu. Vidíš:\n");
            for (Vec vec : aktualnyProstor.getTruhlaObsah()) {
                vypis.append("- ").append(vec.getNazev())
                        .append(" (").append(vec.getHmotnost()).append(")\n");
            }
            return vypis.toString();
        }

        // Aktivácia portálu
        if (ciel.equals("portal")) {
            if (!aktualnyProstor.getNazev().equalsIgnoreCase("PortalovaKomnata")) {
                return "Tu žiadny portál nie je.";
            }

            plan.aktivujPortal();
            plan.nastavPortalAktivovany(true);
            return "Kamenný portál sa rozozvučal hlbokým dunením a jeho symboly sa rozžiarili oslnivým svetlom." +
                    "\nVzduch sa zachvel a z portálu sa začal valiť zvláštny, fialový opar." +
                    "\nPriechod do iného sveta je otvorený." +
                    "\nPriestory: SkrzPortal, VelkaHala";
        }

        // Otvorenie dverí v podvodnej pasáži
        if (ciel.equals("dvere")) {
            if (aktualnyProstor.getNazev().equalsIgnoreCase("PodvodnaPasaz")) {
                plan.otvorChramoveDvere();
                aktualnyProstor.setPopis("Úzka podvodná chodba. Ponáhľaj sa, tvoj dych vydrží iba 20 sekúnd.");
                return "Pomocou kľúča si odomkol hrdzavé železné dvere. Ťažko sa otvárajú, ale podarilo sa ti to.";
            } else {
                return "Tu žiadne dvere nie sú.";
            }
        }

        return "To nemôžeš otvoriť.";
    }

    /**
     * @return názov príkazu ako reťazec ("otvor")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}
