package cz.vse.adventurabraa13.logika;

import cz.vse.adventurabraa13.main.Pozorovatel;
import cz.vse.adventurabraa13.main.PredmetPozorovani;
import cz.vse.adventurabraa13.main.ZmenaHry;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Třída Hra - třída představující logiku adventury.
 * <p>
 * Toto je hlavní třída  logiky aplikace.  Tato třída vytváří instanci třídy HerniPlan, která inicializuje mistnosti hry
 * a vytváří seznam platných příkazů a instance tříd provádějící jednotlivé příkazy.
 * Vypisuje uvítací a ukončovací text hry.
 * Také vyhodnocuje jednotlivé příkazy zadané uživatelem.
 *
 * @author Michael Kolling, Lubos Pavlicek, Jarmila Pavlickova
 * @version pro školní rok 2016/2017
 */

public class Hra implements IHra{
    private SeznamPrikazu platnePrikazy; // obsahuje seznam přípustných příkazů
    private HerniPlan plan;
    private boolean konecHry = false;
    private Batoh batoh;
    private Map<ZmenaHry, Set<Pozorovatel>> seznamPozorovatelu = new HashMap<>();

    /**
     * Vytváří hru a inicializuje místnosti (prostřednictvím třídy HerniPlan) a seznam platných příkazů.
     */
    public Hra() {
        plan = new HerniPlan();
        batoh = Batoh.getInstance();

        platnePrikazy = new SeznamPrikazu();
        platnePrikazy.vlozPrikaz(new PrikazNapoveda(platnePrikazy));
        platnePrikazy.vlozPrikaz(new PrikazJdi(plan, batoh, this));
        platnePrikazy.vlozPrikaz(new PrikazKonec(this));
        platnePrikazy.vlozPrikaz(new PrikazVezmi(plan, batoh, this));
        platnePrikazy.vlozPrikaz(new PrikazPokecajS(plan));
        platnePrikazy.vlozPrikaz(new PrikazOdpovedz(plan));
        platnePrikazy.vlozPrikaz(new PrikazInventar(batoh));
        platnePrikazy.vlozPrikaz(new PrikazOtvor(plan));
        platnePrikazy.vlozPrikaz(new PrikazDaj(plan, batoh));
        platnePrikazy.vlozPrikaz(new PrikazVyhod(plan, this));
        platnePrikazy.vlozPrikaz(new PrikazPozri(plan));
        platnePrikazy.vlozPrikaz(new PrikazNasadit(batoh));
        platnePrikazy.vlozPrikaz(new PrikazUtok(plan));
        platnePrikazy.vlozPrikaz(new PrikazUhni(plan));
        platnePrikazy.vlozPrikaz(new PrikazZapalit(plan, this));
        for(ZmenaHry zmenaHry : ZmenaHry.values()){
            seznamPozorovatelu.put(zmenaHry, new HashSet<>());
        }
    }

    /**
     * Vrátí úvodní zprávu pro hráče.
     */
    public String vratUvitani() {
        return
                "\nPrebudíš sa zmätený a otrasený vo vlhkej a tmavej jaskyni. Tvoje kroky sa ozývajú tichým kvapkaním vody zo stropu. \n" +
                        "Naproti tebe, v slabom svetle, si všimneš ľudskú postavu opretú o stenu, vyzerá zranene. \n" +
                        "Cítiš, že toto miesto skrýva tajomstvá – a nebezpečenstvá. Jediná cesta vedie hlbšie do jaskyne… \n\n" +
                        "Ak si nevieš rady, použi príkaz 'napoveda', ktorý ti ukáže dostupné možnosti. \n" +
                        plan.getAktualniProstor().dlouhyPopis();
    }

    public Batoh getBatoh() {
        return batoh;
    }


    /**
     * Vrátí závěrečnou zprávu pro hráče.
     */
    public String vratEpilog() {
        return "\nVstúpil si do sviežeho tropického vzduchu, ktorý ťa okamžite osvieži.\nCítiš, ako ti slnečné lúče prehrievajú plecia a vôňa čerstvej vegetácie napĺňa tvoje pľúca. Konečne si na slobode!\n" +
                "Všetko sa zdá byť v poriadku, až kým sa nepozrieš na svoju tvár a nepokúsiš sa dať Zlatú masku dole.\nS prekvapením zisťuješ, že je pevne pripevnená, akoby sa stala jej neoddeliteľnou súčasťou.\n" +
                "Pokúšaš sa ju stiahnuť, ale maska je nehybná, neustále prítomná na tvojej tvári.\nTvoj pohľad na svet sa začína meniť, ako keby sa všetko okolo teba stávalo vzdialenejším a rozmazanejším.\n" +
                "Pocit voľnosti, ktorý si mal pri úniku z jaskyne, sa pomaly vytráca, a zostáva len ťaživý pocit, že maska ťa spútala viac, než si si myslel.";
    }

    private String poslednaSprava = "";

    public void utopenieSa() {
        this.poslednaSprava = "\nZdržal si sa príliš dlho v podvodnej pasáži a utopil si sa.\n\n>>> KONIEC HRY <<<";
        this.konecHry = true;
        upozorniPozorovatele(ZmenaHry.KONEC_HRY);
    }

    public String getPoslednaSprava() {
        return poslednaSprava;
    }

    public String BucholDynamitUmrel() {
        return "Dynamit ti vybuchol v rukách. Zomrel si.";
    }

    /**
     * Vrací true, pokud hra skončila.
     */
    public boolean konecHry() {
        return konecHry;
    }

    /**
     * Metoda zpracuje řetězec uvedený jako parametr, rozdělí ho na slovo příkazu a další parametry.
     * Pak otestuje zda příkaz je klíčovým slovem  např. jdi.
     * Pokud ano spustí samotné provádění příkazu.
     *
     * @param radek text, který zadal uživatel jako příkaz do hry.
     * @return vrací se řetězec, který se má vypsat na obrazovku
     */
    public String zpracujPrikaz(String radek) {
        String[] slova = radek.split("[ \t]+");
        String slovoPrikazu = slova[0];
        String[] parametry = new String[slova.length - 1];
        for (int i = 0; i < parametry.length; i++) {
            parametry[i] = slova[i + 1];
        }
        String textKVypsani = " .... ";
        if (platnePrikazy.jePlatnyPrikaz(slovoPrikazu)) {
            IPrikaz prikaz = platnePrikazy.vratPrikaz(slovoPrikazu);
            textKVypsani = prikaz.provedPrikaz(parametry);
            if (plan.getAktualniProstor() == plan.getViteznyProstor()){
                setKonecHry(true);
            }
        } else {
            textKVypsani = "\nNeplatný príkaz. Ak si nevieš rady, použi príkaz 'napoveda', ktorý ti ukáže dostupné možnosti.";
        }
        return textKVypsani;
    }


    /**
     * Nastaví, že je konec hry, metodu využívá třída PrikazKonec,
     * mohou ji použít i další implementace rozhraní Prikaz.
     *
     * @param konecHry hodnota false= konec hry, true = hra pokračuje
     */
    void setKonecHry(boolean konecHry) {
        this.konecHry = konecHry;
        upozorniPozorovatele(ZmenaHry.KONEC_HRY);
    }

    /**
     * Vracia, či hra skončila.
     *
     * @return true, ak je koniec hry, inak false
     */
    public boolean jeKonecHry() {
        return konecHry;
    }

    /**
     * Vráti zoznam všetkých platných príkazov v hre.
     */
    public SeznamPrikazu getSeznamPrikazu() {
        return platnePrikazy;
    }

    /**
     * Metoda vrátí odkaz na herní plán, je využita hlavně v testech,
     * kde se jejím prostřednictvím získává aktualní místnost hry.
     *
     * @return odkaz na herní plán
     */
    public HerniPlan getPlan() {
        return plan;
    }

    @Override
    public void registruj(ZmenaHry zmenaHry, Pozorovatel pozorovatel) {
        seznamPozorovatelu.get(zmenaHry).add(pozorovatel);
    }

    private void upozorniPozorovatele(ZmenaHry zmenaHry) {
        for (Pozorovatel pozorovatel : seznamPozorovatelu.get(zmenaHry)){
            pozorovatel.aktualizuj();
        }
    }
}