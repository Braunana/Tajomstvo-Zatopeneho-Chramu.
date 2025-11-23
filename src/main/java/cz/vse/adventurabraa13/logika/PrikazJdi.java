package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazJdi} implementuje herný príkaz "jdi", ktorý slúži na pohyb medzi miestami v hre.
 * <p>
 * Okrem jednoduchého prechodu medzi miestami rieši aj herné obmedzenia a podmienky:
 * napríklad potrebu mať určitý predmet alebo splniť špecifické udalosti.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazJdi implements IPrikaz {
    public static final String NAZEV = "jdi";
    private HerniPlan plan;
    private Batoh batoh;
    private Hra hra;

    /**
     * Konštruktor príkazu "jdi"
     *
     * @param plan  herný plán s priestormi
     * @param batoh batoh hráča
     * @param hra   referencia na hlavnú triedu hry
     */
    public PrikazJdi(HerniPlan plan, Batoh batoh, Hra hra) {
        this.plan = plan;
        this.batoh = batoh;
        this.hra = hra;
    }


    /**
     * Vykoná príkaz "jdi".
     * Kontroluje existenciu cieľového priestoru a podmienky pre vstup (napr. fakľa, kľúc, maska).
     * Rieši aj udalosti ako spustenie súboja, časovač na utopenie alebo blokádu priestoru.
     *
     * @param parametry očakáva sa 1 parameter - názov cieľového priestoru
     * @return textová odpoveď pre hráča
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "\nNevieš kam máš ísť. Musíš zadať miesto priechodu.";
        }

        String smer = parametry[0];
        Prostor aktualny = plan.getAktualniProstor();
        Prostor cielovy = aktualny.vratSousedniProstor(smer);

        if (cielovy == null) {
            return "\nTam sa odtiaľto nedostaneš!";
        }

        // do Hlavnej chodby treba fakľu
        if (cielovy.getNazev().equalsIgnoreCase("HlavnaChodba")) {
            if (!batoh.obsahujeVec("fakla")) {
                return "\nJe tam prílišná tma. Bez fakle tam nemôžeš ísť.";
            }
        }

        // zo ZaplavenejSiene do Bočnej uličky treba meč
        if (aktualny.getNazev().equalsIgnoreCase("ZaplavenaSien") &&
                cielovy.getNazev().equalsIgnoreCase("BocnaUlicka")) {
            if (!batoh.obsahujeVec("mec")) {
                return "\nCestu blokujú riasy a korene. Meč by ti pomohol ich preseknúť.";
            }
        }

        // z Podvodnej pasáže do Chrámovej siene treba kľúč a odomknuté dvere
        if (aktualny.getNazev().equalsIgnoreCase("PodvodnaPasaz") &&
                cielovy.getNazev().equalsIgnoreCase("ChramovaSien")) {

            if (!plan.suChramoveDvereOtvorene()) {
                if (!batoh.obsahujeVec("kluc")) {
                    return "\nBrána je zamknutá. Bez kľúča sa ďalej nedostaneš.";
                }
                return "\nHrdzavé železné dvere sú zatvorené. Skús najprv príkaz: otvor dvere.";
            }
        }

        // ak hráč ide do podvodnej pasáže tak spustí časovač
        if (cielovy.getNazev().equalsIgnoreCase("PodvodnaPasaz")) {
            if (!batoh.jeNasadena("potapacske_okuliare")) {
                return "\nChodba je úplne pod vodou. Bez potápačských okuliarov na očiach by som to neskúšal.";
            }
            plan.spustiCasovacNaUtopenie(hra);
        }

        // ak hráč odchádza z podvodnej pasáže tak zruš časovač
        if (aktualny.getNazev().equalsIgnoreCase("PodvodnaPasaz") &&
                !cielovy.getNazev().equalsIgnoreCase("PodvodnaPasaz")) {
            plan.zrusCasovac();
        }

        // z ChramovaSien do VelkaHala treba amulet
        if (aktualny.getNazev().equalsIgnoreCase("ChramovaSien") &&
                cielovy.getNazev().equalsIgnoreCase("VelkaHala")) {
            if (!batoh.jeNasadena("amulet")) {
                return "\nLorien ťa zastaví, jeho hlas znie ako šepot hlbín: " +
                        "\n'Kroky nehodného sa v tieni chrámu rozplynú...' " +
                        "\nZ jeho očí sála ticho proroctva: 'Bez amuletu starých nebudeš vpustený. Duchovia predkov by roztrhali tvoju dušu skôr, než by si prekročil prah!'";
            }
        }

        // MARKUS ÚTOK LOGIKA
        if (cielovy.getNazev().equalsIgnoreCase("VelkaHala") &&
                plan.jeMarkusZivy() &&
                plan.jeMarkusZradca() &&
                !plan.jeSubojAktivny() &&
                !plan.jeMoznostDorazenia()) {

            Nepriatel markus = new Nepriatel("Markus", "Ťažko dýcha, no stále ťa sleduje.");
            cielovy.pridajPostavu(markus);
            plan.nastavMarkusUtoci(false);
            plan.zacniSuboj();


            return markus.hrozba() + "\n" +
                    "Použi príkaz 'utok', ak chceš zaútočiť.\n" +
                    "Použi príkaz 'uhni', ak sa chceš vyhnúť jeho útoku.";
        }

        if (plan.jeSubojAktivny()) {
            return "Si uprostred súboja! Použi 'utok' alebo 'uhni'.";
        }

        //Zamedzenie návratu do Chrámovej siene po zobrati masky
        if (cielovy.getNazev().equalsIgnoreCase("ChramovaSien") && plan.jeChramovaSienZablokovana()) {
            return "Po zobratí masky sa cesta do Chrámovej siene zatarasila obrovskými balvanmi. Už sa sem nedostaneš.";
        }

        //Z VelkejHaly do PortalovaKomnata treba mat nasadenú zlatu masku
        if (aktualny.getNazev().equalsIgnoreCase("VelkaHala") &&
                cielovy.getNazev().equalsIgnoreCase("PortalovaKomnata")) {
            if (!batoh.jeNasadena("zlata_maska")) {
                return "\nLen čo sa priblížiš k priechodu, z ničoho nič sa pred tebou zjaví neviditeľná bariéra." +
                        "\nZnie ozvena dávneho hlasu: „Len ten, kto nosí tvár kráľa, smie vstúpiť.“" +
                        "\nZdá sa, že bez nasadenej zlatej masky ťa portál nepustí ďalej.";
            }
        }

        if (cielovy.getNazev().equalsIgnoreCase("SkrzPortal")) {
            plan.setAktualniProstor(cielovy);
            hra.setKonecHry(true);
            return hra.vratEpilog();
        }

        // Všetko OK, prechod do cielového priestoru
        plan.setAktualniProstor(cielovy);
        return cielovy.dlouhyPopis();
    }

    /**
     * Vracia názov príkazu.
     *
     * @return "jdi"
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}