package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazPozri} reprezentuje príkaz "pozri", ktorý umožňuje hráčovi
 * preskúmať konkrétne objekty v aktuálnom priestore hry.
 * <p>
 * Na základe názvu objektu a priestoru, v ktorom sa hráč nachádza, môže príkaz
 * spustiť špeciálne herné udalosti alebo zobraziť popis.
 * <p>
 * Príklad použitia: <pre>pozri obraz</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazPozri implements IPrikaz {

    private static final String NAZEV = "pozri";
    private HerniPlan plan;

    /**
     * Konštruktor príkazu.
     *
     * @param herniPlan aktuálny herný plán
     */
    public PrikazPozri(HerniPlan herniPlan) {
        this.plan = herniPlan;
    }

    /**
     * Vykoná príkaz "pozri". Skontroluje zadaný objekt v aktuálnom priestore a
     * prípadne zobrazí dodatočné informácie alebo spustí špeciálnu udalosť.
     *
     * @param parametry očakáva sa jeden parameter – názov objektu (napr. "obraz")
     * @return reakcia hry na preskúmanie objektu
     */
    @Override
    public String provedPrikaz(String... parametry) {
        Prostor aktualny = plan.getAktualniProstor();

        if (parametry.length == 0) {
            return "Čo sa chceš pozrieť? Skús napríklad: pozri obraz";
        }

        String ciel = parametry[0].toLowerCase();

        // Nápis v Bočnej uličke
        if (aktualny.getNazev().equalsIgnoreCase("BocnaUlicka") && ciel.equals("napis")) {
            return "Na stene je vyrytý nápis:\n" +
                    "\"Som hladná, ale nikdy nejem. Piť môžem, ale nikdy sa nenapijem.\"\n" +
                    "Pod tým niekto dopísal krvou: oheň.";
        }

        // Obraz vo Veľkej hale
        if (aktualny.getNazev().equalsIgnoreCase("VelkaHala") && ciel.equals("obraz")) {
            if (!plan.jeObrazPreskumany()) {
                Vec mapa = VecFactory.vytvor("mapa_pokladov");
                aktualny.vlozVec(mapa);
                plan.setObrazPreskumany(true);
                return "Keď sa prizrieš bližšie, zistíš, že obraz na zemi nie je obyčajný — ide o starú mapu. Je voľne uchytená, mohol by si ju strhnúť." +
                        "\n- " + mapa.getNazev() + " (" + mapa.getHmotnost() + ")";
            } else {
                return "Už si ten obraz preskúmal. Mapa pokladu už tam nie je.";
            }
        }

        // Studňa v Portálovej komnate
        if (aktualny.getNazev().equalsIgnoreCase("PortalovaKomnata") && ciel.equals("studna")) {
            aktualny.setPopis("V miestnosti panuje hlboké ticho. Kamenný portál jemne pulzuje slabým svetlom, akoby na niečo čakal...");
            return "Hlasy stíchli. Zostalo len nepríjemné ticho..." +
                    "\nPo chvíli sa zo studne ozve tlmený ženský hlas, kričí: „Otvor portál!“";
        }

        // Dvere vo Veľkej hale
        if (aktualny.getNazev().equalsIgnoreCase("VelkaHala") && ciel.equals("dvere")) {
            return "Tieto dvere sú veľmi pozoruhodné, skús do nich vstúpiť.";
        }

        // Portál v Portálovej komnate
        if (aktualny.getNazev().equalsIgnoreCase("PortalovaKomnata") && ciel.equals("portal")) {
            return "Portál pôsobí, akoby dýchal vlastným životom. Symboly na ňom slabnú a žiaria v nepravidelnom rytme, ako srdce niečoho, čo ešte spí... alebo sa práve prebúdza.";
        }

        return "Na " + ciel + " nie je nič zaujímavé.";
    }

    /**
     * @return názov príkazu ako reťazec ("pozri")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}
