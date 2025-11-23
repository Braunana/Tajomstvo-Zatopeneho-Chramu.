package cz.vse.adventurabraa13.logika;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Trieda {@code Postava} reprezentuje postavu v hre, s ktorou môže hráč interagovať.
 * Podporuje rôzne typy interakcií: dialógy, riešenie hádaniek a výmenu predmetov.
 * Postava môže mať aj zoznam úloh s požadovaným predmetom a odmenami.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class Postava {
    private String meno;
    private String popis;
    private String hadankaOtazka;
    private String hadankaOdpoved;
    private String hadankaOdmena;
    private HerniPlan plan;

    // Úlohy – každá má svoj požadovaný predmet a zoznam odmien
    private List<Uloha> ulohy = new ArrayList<>();

    /**
     * Konštruktor vytvorí novú postavu s menom a popisom.
     */
    public Postava(String meno, String popis) {
        this.meno = meno;
        this.popis = popis;
    }

    public void setPlan(HerniPlan plan){
        this.plan = plan;
    }

    /**
     * Pomocná vnútorná trieda reprezentujúca úlohu pre postavu.
     */
    private static class Uloha {
        String pozadovanyPredmet;
        List<Vec> odmeny;
        boolean splnena;

        public Uloha(String pozadovanyPredmet, Vec... odmeny) {
            this.pozadovanyPredmet = pozadovanyPredmet;
            this.odmeny = Arrays.asList(odmeny);
            this.splnena = false;
        }
    }

    /**
     * Pridá úlohu postave – definuje predmet, ktorý postava chce,
     * a odmeny, ktoré poskytne po jeho odovzdaní.
     */
    public void pridajUlohu(String pozadovanyPredmet, Vec... odmeny) {
        ulohy.add(new Uloha(pozadovanyPredmet, odmeny));
    }

    /**
     * Nastaví hádanku, ktorú postava položí hráčovi.
     */
    public void nastavHadanku(String otazka, String odpoved, String odmena) {
        this.hadankaOtazka = otazka;
        this.hadankaOdpoved = odpoved.toLowerCase();
        this.hadankaOdmena = odmena;
    }

    public String getMeno() {
        return meno;
    }

    public String getPopis() {
        return popis;
    }

    /**
     * Špeciálna interakcia pre Rudolfa – ak dostane obväz, dá hráčovi fakľu.
     */
    public String interakciaRudolf(Vec predmet, Batoh batoh) {
        if (predmet.getNazev().equalsIgnoreCase("obvaz")) {
            batoh.vyberVec(predmet.getNazev());
            batoh.vlozVec(VecFactory.vytvor("fakla"));
            return "Rudolf sa na chvíľu prestane triasť, keď mu obviažeš nohu.\n" +
                    "Zhlboka sa nadýchne, akoby sa po dlhom čase na okamih cítil bezpečne.\n" +
                    "Ty… ty si mi pomohol… zašepká prekvapene.\n" +
                    "Oči mu na chvíľu zmäknú.\n" +
                    "Neviem, či to zastaví to… čo tu je… ale aspoň už necítim tú bolesť.\n" +
                    "Natiahne ruku a podá ti niečo.\n" +
                    "Vezmi si toto. Možno ti to pomôže viac než mne...\n\n" +
                    "Získal si fakľu.";
        }

        return "„Čo to je?!“\n" +
                "Oči mu šialene zažiaria, trasie sa ešte viac.\n" +
                "Snažíš sa mi ublížiť? Si s nimi?!\n" +
                "Začne sa od teba pomaly odťahovať, vydesený.\n" +
                "Odíď… nechaj ma… nechaj ma na pokoj!";
    }

    /**
     * Interakcia s Markusom alebo inou postavou pri výmene predmetov.
     */
    public String interakciaMarkus(Vec predmet, Batoh batoh) {

        if (this.meno.equalsIgnoreCase("Markus") && predmet.getNazev().equalsIgnoreCase("mapa_pokladov")) {
            Prostor hlavnaChodba = najdiPriestor("HlavnaChodba");
            if (hlavnaChodba != null) {
                hlavnaChodba.setObrazokNazov("HlavnaChodba2");
                if (plan != null) {
                    plan.setAktualniProstor(plan.getAktualniProstor());
                }
            }
            batoh.vyberVec(predmet.getNazev());
            return meno + ": Takže si mi ju naozaj dal... Hahaha... Naivný hlupák! Táto mapa je moja vstupenka k večnej sláve. Maj sa!" +
                    "\nKým sa stihneš spamätať, rozbehne sa k východu a zmizne v tieňoch chodby. Zanechal po sebe len víriaci prach a ozvenu svojho posmešného smiechu.";
        }

        for (Uloha uloha : ulohy) {
            if (!uloha.splnena && predmet.getNazev().equalsIgnoreCase(uloha.pozadovanyPredmet)) {
                batoh.vyberVec(predmet.getNazev());

                StringBuilder sprava = new StringBuilder(meno + ": Ďakujem za " + predmet.getNazev() + ". Tu máš: ");
                for (Vec odmena : uloha.odmeny) {
                    if (batoh.vlozVec(odmena)) {
                        sprava.append(odmena.getNazev()).append(", ");
                    } else {
                        sprava.append("(nemáš miesto na ").append(odmena.getNazev()).append("), ");
                    }
                }

                uloha.splnena = true;
                sprava.setLength(sprava.length() - 2); // odstráni poslednú čiarku
                return sprava.toString();
            }
        }
        return meno + ": Toto nepotrebujem.";
    }

    private Prostor najdiPriestor(String nazov) {
        return (plan != null) ? plan.getProstorPodlaNazvu(nazov) : null;
    }



    /**
     * Spracovanie hráčovej odpovede na hádanku.
     */
    public String interakciaHadanka(String odpoved, Prostor priestor) {
        if (odpoved != null && (odpoved.toLowerCase().equals(hadankaOdpoved) || odpoved.toLowerCase().equals("oheň"))) {

            if (hadankaOdmena != null) {
                Vec odmena = new Vec(hadankaOdmena, true, 1);
                priestor.vlozVec(odmena);
            }

            Prostor zaplavenaSien = najdiPriestor("ZaplavenaSien");
            if (zaplavenaSien != null) {
                zaplavenaSien.setObrazokNazov("ZaplavenaSien2");
                if (plan != null) {
                    plan.setAktualniProstor(plan.getAktualniProstor()); // obnoví obraz v UI
                }
            }

            priestor.odstranPostavu("Sofia");
            priestor.setPopis("Voda sa ticho vlní v tichej sieni. Sofia tu už nie je, zostala po nej len otvorená truhla.");

            return "Pozoruhodné. V tvojej mysli je viac svetla, než som si myslela.\n\n" + meno + " sa následovne premenila na popol a zmizla. Na zemi po nej zostal len kus kože \n" +
                    "Predmety: koza_draka, truhla";
        }

        if (odpoved != null && (odpoved.toLowerCase().equals("mrtva") || (odpoved.toLowerCase().equals("mrtvola")))) {
            return "Sofia na chvíľu zmĺkne. Jej úsmev sa vytratí.\n" +
                    "Mŕtvola… zopakuje šeptom, akoby to slovo malo hmotnosť.\n" +
                    "Zaujímavé, že práve to ti napadlo ako prvé...\n\n" +
                    "Potom sa na teba dlhšie zahľadí.\n\n" +
                    "Možno si k nej bližšie, než si myslíš.";
        }

        return meno + ": „Zlá odpoveď...“ zašepká pomaly, ako by ju chuť sklamania tešila.\n" +
                "„Skús znova. Ale pamätaj, nie každý dostane druhú šancu.“";
    }

    public String getHadankaOtazka() {
        return hadankaOtazka;
    }

    /**
     * Vráti zoznam požadovaných predmetov pre nesplnené úlohy.
     */
    public List<String> getZoznamPoziadaviek() {
        List<String> poziadavky = new ArrayList<>();
        for (Uloha uloha : ulohy) {
            if (!uloha.splnena) {
                poziadavky.add(uloha.pozadovanyPredmet);
            }
        }
        return poziadavky;
    }
}
