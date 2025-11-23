package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazVezmi} reprezentuje príkaz, ktorým si hráč môže
 * zobrať predmet z aktuálneho priestoru alebo z truhly (ak je otvorená).
 * <p>
 * Predmet sa pridá do batohu, ak je prenositeľný a hráč má naň dostatok miesta.
 * Trieda zároveň obsahuje špeciálne udalosti, ktoré môžu byť vyvolané
 * zobratie určitých predmetov (napr. zlatá maska alebo mapa pokladov).
 * <p>
 * Príklad použitia: <pre>vezmi fakla</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazVezmi implements IPrikaz {
    private HerniPlan plan;
    private Batoh batoh;
    private Hra hra;

    /**
     * Konštruktor nastaví herný plán, batoh a inštanciu hry.
     */
    public PrikazVezmi(HerniPlan plan, Batoh batoh, Hra hra) {
        this.plan = plan;
        this.batoh = batoh;
        this.hra = hra;
    }

    /**
     * Metóda vykoná príkaz "vezmi" – hráč sa pokúsi zobrať predmet.
     * <p>
     * Najprv sa kontroluje, či bol zadaný názov predmetu.
     * Potom sa hľadá v priestore, prípadne v otvorenej truhle.
     * Ak hráč splní všetky podmienky (prenositeľnosť, miesto v batohu),
     * predmet sa presunie do batohu.
     * <p>
     * Niektoré predmety (napr. "zlata_maska" alebo "mapa_pokladov") spúšťajú
     * špeciálne udalosti v hre.
     *
     * @param parametry názov predmetu, ktorý chce hráč vziať
     * @return výsledná správa hráčovi
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "Čo chceš zobrať?";
        }

        String nazovVeci = parametry[0];
        Prostor aktualny = plan.getAktualniProstor();

        if (!aktualny.obsahujeVec(nazovVeci)) {
            if (!aktualny.jeTruhlaOtvorena()) {
                return "Taká vec tu nie je.";
            }

            Vec vecZTruhly = aktualny.odeberVecZTruhly(nazovVeci);
            if (vecZTruhly == null) {
                return "Taká vec tu nie je.";
            }

            if (!vecZTruhly.isPrenositelna()) {
                return "Túto vec nemôžeš zobrať.";
            }

            if (batoh.getAktualnaHmotnost() + vecZTruhly.getHmotnost() > batoh.getKapacita()) {
                return "Vec '" + nazovVeci + "' je príliš ťažká. Nemáš na ňu miesto v batohu!";
            }

            batoh.vlozVec(vecZTruhly);
            return "Vzal si " + nazovVeci + " z truhly.";
        }

        // Vec je v priestore – pokračuj klasicky
        Vec vec = aktualny.getVec(nazovVeci);
        if (!vec.isPrenositelna()) {
            return "Túto vec nemôžeš zobrať.";
        }

        if (batoh.getAktualnaHmotnost() + vec.getHmotnost() > batoh.getKapacita()) {
            return "Vec '" + nazovVeci + "' je príliš ťažká. Nemáš na ňu miesto v batohu!";
        }

        if (batoh.vlozVec(vec)) {
            aktualny.odeberVec(nazovVeci);

            Prostor velkaHala = plan.getProstorPodlaNazvu("VelkaHala");

            // Špeciálna pasca na zlatú masku
            if (aktualny.getNazev().equals("JaskynaPokladov") && nazovVeci.equals("zlata_maska")) {
                if (!plan.jeMarkusZivy()) {
                    plan.setMaskaZobrata(true);
                    hra.setKonecHry(true);
                    return "Ako si zodvihol zlatú masku, pasca zo stropu sa spustila a padla ti na hlavu.\n" +
                            "Nikto ti neprišiel pomôcť. Zomrel si.\n\n>>> KONIEC HRY <<<";
                } else {
                    plan.zablokujChramovuSien();
                    plan.odstranDvere();
                    velkaHala.odstranVec("dvere");
                    plan.spristupniPortalovuKomnatuZVelkejHaly();
                    velkaHala.odstranPostavu("Markus");
                    velkaHala.setPopis("Vstúpil si do obrovskej miestnosti. Po zemi ležia rozhádzané obrazy. Markus je preč, no v miestnosti cítiť nepokoj." +
                            "\nZ jednej zo stien sa medzitým odsunul kameň – odhalil priechod, ktorý predtým neexistoval." +
                            "\nPortálová komnata je teraz prístupná.");
                    plan.setMaskaZobrata(true);
                    plan.setVelkaHalaZmenena(true);
                    return "Ako si zodvihol zlatú masku, zaznel obrovský rachot, spustila sa pasca, no Markus ťa na poslednú chvíľu zachránil! Bez slova opäť zmizol.";
                }
            }

            // Čarovné dvere
            if (nazovVeci.equals("mapa_pokladov")) {
                plan.vlozMagickeDvere();
                return "Vzal si " + vec.getNazev() + " (hmotnosť: " + vec.getHmotnost() + ").\n" +
                        "Ako si zobral mapu, v miestnosti sa vynorili žiarivé čarovné dvere!" +
                        "\nVýchody: ChramovaSien, Zaval" +
                        "\nPredmety: obraz, dvere";
            }

            // Zmena popisu po zobrati potapacskych okuliarov
            if (aktualny.getNazev().equals("BocnaUlicka") && nazovVeci.equals("potapacske_okuliare")) {
                aktualny.setPopis("Vstúpil si do úzkej Bočnej uličky. Na stene oproti tebe je pozoruhodný nápis, ktorý zachytáva slová z dávnej minulosti.");
            }

            return "Vzal si " + vec.getNazev() + " (hmotnosť: " + vec.getHmotnost() + ").";
        } else {
            return "Nepodarilo sa vložiť vec do batohu.";
        }
    }

    /**
     * @return názov príkazu ako reťazec ("vezmi")
     */
    @Override
    public String getNazev() {
        return "vezmi";
    }
}