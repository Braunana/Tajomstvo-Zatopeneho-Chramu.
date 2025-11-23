package cz.vse.adventurabraa13.logika;

import cz.vse.adventurabraa13.main.HomeController;
import cz.vse.adventurabraa13.main.Pozorovatel;
import cz.vse.adventurabraa13.main.PredmetPozorovani;
import cz.vse.adventurabraa13.main.ZmenaHry;

import java.util.*;

/**
 * Trieda HerniPlan predstavuje mapu a stav herného sveta.
 * Obsahuje všetky priestory, aktuálny priestor, postavy a hernú logiku ako otváranie dverí,
 * boj so zradcom, manipuláciu s portálmi a časové udalosti.
 * <p>
 * Trieda tiež udržiava informácie o priebehu hry (či je dynamit zapálený, obraz preskúmaný,
 * počet útokov, apod.) a slúži ako centrálny bod herného plánu.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class HerniPlan implements PredmetPozorovani {

    private Prostor aktualniProstor;
    private Prostor viteznyProstor;
    private Map<String, Prostor> priestory; // MAPA VSETKYCH PRIESTOROV
    private boolean chramoveDvereOtvorene = false;
    private Timer pasazTimer;
    private boolean obrazPreskumany = false;
    private boolean subojAktivny = false;
    private boolean markusZradca = false;
    private int pocetUtokov = 0;
    private int pocetUhnuti = 0;
    private boolean moznostDorazenia = false;
    private boolean markusZivy = true;
    private boolean dynamitZapaleny = false;
    private Timer bombTimer = null;
    private boolean chramovaSienZablokovana = false;
    private Map<ZmenaHry, Set<Pozorovatel>> seznamPozorovatelu = new HashMap<>();
    private boolean markusPorazeny = false;
    private boolean maskaZobrata = false;
    private boolean velkaHalaZmenena = false;
    private boolean markusDorazeny = false;
    private boolean portalAktivovany = false;

    /**
     * Konstruktor který vytváří jednotlivé prostory a propojuje je pomocí východů.
     * Jako výchozí aktuální prostor nastaví halu.
     */
    public HerniPlan() {
        priestory = new HashMap<>();
        zalozProstoryHry();
        for(ZmenaHry zmenaHry : ZmenaHry.values()) {
            seznamPozorovatelu.put(zmenaHry, new HashSet<>());
        }
    }

    public void notifikujZmenuPredmetov() {
        upozorniPozorovatele(ZmenaHry.ZMENA_PREDMETOV);
    }

    /**
     * Vytvára všetky priestory v hre, navzájom ich prepája a osadzuje predmetmi a postavami.
     * Používa sa pri inicializácii hry.
     */
    private void zalozProstoryHry() {
        // === Vytváranie miestností ===
        Prostor VstupnaJaskyna = new Prostor("VstupnaJaskyna", "Vlhká a tmavá miestnosť. Na zemi leží zranený chudák, ktorý sa zúfalo snaží pohnúť.\nJeho zranenia sú vážne a zjavne potrebuje pomoc.");
        Prostor HlavnaChodba = new Prostor("HlavnaChodba", "Vstúpil si do tmavej chodby, kde na konci stojí Markus, žoldnier. 'Čo hľadáš?' pýta sa, premeriavajúc ťa pohľadom.\n'Možno sa môžeme dohodnúť.'");
        Prostor ZaplavenaSien = new Prostor("ZaplavenaSien", "Vstúpil si do miestnosti, ktorá je po členky zaplavená vodou.\nVoda sa ticho vlní, vytvárajúc jemné šumenie v tomto vlhkom a chladnom priestore.\n" + "V strede miestnosti stojí Sofia, strážkyňa pasáže. Jej oči sú plné záhadnosti, a na perách sa jej objaví tajomný úsmev.\n" + "V odlahľom rohu leží truhla, vyzerá to tak že by sa dala otvoriť.");
        Prostor PodvodnaPasaz = new Prostor("PodvodnaPasaz", "Úzka podvodná chodba. Na dne pri kovovej bráne leží železný kľúč. Ponáhľaj sa, tvoj dych vydrží iba 20 sekúnd.");
        Prostor ChramovaSien = new Prostor("ChramovaSien", "Vstúpil si do impozantnej miestnosti, kde sa zo zlatých stien odráža jemné svetlo. V strede stojí Lorien, strážca podvodného kráľovstva,\n" + "zahalený v starých vodných šatách. Jeho oči ťa sledujú s chladným pohľadom.");
        Prostor VelkaHala = new Prostor("VelkaHala", "Vstúpil si do obrovskej miestnosti, kde steny zdobia desiatky starobylých obrazov. Každý z nich zachytáva rôzne scény z minulosti,\n" + "ich farby a detaily sú nezvyčajne živé. Miestnosť je priestranná a ticho je prerušené len zvukom vlastných krokov.\n" + "Zdá sa že na zemi leží jeden nezvyčajne vyzerajúci obraz");
        Prostor Zaval = new Prostor("Zaval", "Cesta pred tebou je zatarasená obrovskými balvanmi, ktoré blokujú akýkoľvek pokus o postup.\n" + "Ich váha a rozmer naznačujú, že tu už niekto dávno nechal stopu, a je jasné, že nebude ľahké sa cez ne dostať.");
        Prostor JaskynaPokladov = new Prostor("JaskynaPokladov", "Vstúpil si do miestnosti plnej zlata, kde sa každý kúsok povrchu trblieta v oslnivom svetle. Zlatá podlaha a steny vytvárajú pocit, akoby si vstúpil do iného sveta.\n" + "V strede miestnosti na oltári leží Zlatá maska, ktorá svojím nadpozemským leskom vyniká nad všetkým ostatným a priťahuje tvoju pozornosť ako pravý poklad.");
        Prostor PortalovaKomnata = new Prostor("PortalovaKomnata", "Len čo vstúpiš, miestnosťou sa rozľahne desivý krik, akoby sa ozýval zo stoviek hrdiel naraz.\nV strede stojí kamenný portál pokrytý podivnými symbolmi. Jeho povrch je starý a opotrebovaný, no stále z neho sála zvláštna energia.\nV kúte miestnosti zbadáš starú studňu, z ktorej to vyzerá že sa tieto strašné hlasy ozývajú...");
        Prostor SkrzPortal = new Prostor("SkrzPortal", "");
        Prostor BocnaUlicka = new Prostor("BocnaUlicka", "Vstúpil si do úzkej Bočnej uličky, kde sa na zemi nachádzajú staré potápačské okuliare, pokryté jemnou vrstvou prachu.\n" + "Na stene oproti tebe si všimneš pozoruhodný nápis, ktorý zachytáva slová z dávnej minulosti.\n" + "Vyzerá to tak že v nápise su vytesané riešenia na rôzne hádanky.");

        // === Pridanie miestností do mapy ===
        priestory.put("VstupnaJaskyna", VstupnaJaskyna);
        priestory.put("HlavnaChodba", HlavnaChodba);
        priestory.put("ZaplavenaSien", ZaplavenaSien);
        priestory.put("PodvodnaPasaz", PodvodnaPasaz);
        priestory.put("ChramovaSien", ChramovaSien);
        priestory.put("Zaval", Zaval);
        priestory.put("VelkaHala", VelkaHala);
        priestory.put("JaskynaPokladov", JaskynaPokladov);
        priestory.put("PortalovaKomnata", PortalovaKomnata);
        priestory.put("SkrzPortal", SkrzPortal);
        priestory.put("BocnaUlicka", BocnaUlicka);

        // === Nastavenie východov medzi miestnosťami ===
        VstupnaJaskyna.setVychod(HlavnaChodba);
        VstupnaJaskyna.setVychod(ZaplavenaSien);
        HlavnaChodba.setVychod(VstupnaJaskyna);
        ZaplavenaSien.setVychod(PodvodnaPasaz);
        ZaplavenaSien.setVychod(VstupnaJaskyna);
        ZaplavenaSien.setVychod(BocnaUlicka);
        BocnaUlicka.setVychod(ZaplavenaSien);
        PodvodnaPasaz.setVychod(ChramovaSien);
        PodvodnaPasaz.setVychod(ZaplavenaSien);
        ChramovaSien.setVychod(VelkaHala);
        ChramovaSien.setVychod(PodvodnaPasaz);
        VelkaHala.setVychod(Zaval);
        VelkaHala.setVychod(ChramovaSien);
        Zaval.setVychod(VelkaHala);
        JaskynaPokladov.setVychod(Zaval);
        PortalovaKomnata.setVychod(VelkaHala);

        // === Nastavenie východiskovej miestnosti ===
        aktualniProstor = VstupnaJaskyna;

        // === Nastavenie víťazného priestoru ===
        viteznyProstor = SkrzPortal;

        // === Vytvorenie a pridanie predmetov do miestností ===
        Vec mec = VecFactory.vytvor("mec");
        Vec potapacske_okuliare = VecFactory.vytvor("potapacske_okuliare");
        Vec kluc = VecFactory.vytvor("kluc");
        Vec zlata_maska = VecFactory.vytvor("zlata_maska");
        Vec obvaz = VecFactory.vytvor("obvaz");
        Vec amulet = VecFactory.vytvor("amulet");
        Vec zlaty_ingot = VecFactory.vytvor("zlaty_ingot");
        Vec truhla = VecFactory.vytvor("truhla");
        Vec napis = VecFactory.vytvor("napis");
        Vec dynamit = VecFactory.vytvor("dynamit");
        Vec portal = VecFactory.vytvor("portal");
        Vec obraz = VecFactory.vytvor("obraz");
        Vec studna = VecFactory.vytvor("studna");

        // === Priradenie predmetov do miestností ===
        PodvodnaPasaz.vlozVec(kluc);
        JaskynaPokladov.vlozVec(zlata_maska);
        ZaplavenaSien.vlozVec(truhla);
        ZaplavenaSien.vlozVecDoTruhly(obvaz);
        ZaplavenaSien.vlozVecDoTruhly(zlaty_ingot);
        ZaplavenaSien.nastavTruhluPritomnu(true);
        BocnaUlicka.vlozVec(potapacske_okuliare);
        BocnaUlicka.vlozVec(napis);
        PortalovaKomnata.vlozVec(portal);
        PortalovaKomnata.vlozVec(studna);
        VelkaHala.vlozVec(obraz);

        // === Vytvorenie postáv ===
        Postava rudolf = new Postava("Rudolf", "Stratený prieskumník, vyzerá zranene.");
        Postava sofia = new Postava("Sofia", "Strážkyňa pasáže s nezvyčajným úsmevom");
        sofia.nastavHadanku("Som hladná, ale nikdy nejem. Piť môžem, ale nikdy sa nenapijem. Čo som?", "ohen", "koza_draka");
        Postava lorien = new Postava("Lorien", "Strážca priechodu.");
        Postava markus = new Postava("Markus", "Žoldnier hľadajúci cennosti.");

        // Nastaviť herný plán pre postavy
        rudolf.setPlan(this);
        sofia.setPlan(this);
        lorien.setPlan(this);
        markus.setPlan(this);

        // === Priradenie úloh Markusovi ===
        markus.pridajUlohu("zlaty_ingot", mec);
        markus.pridajUlohu("mapa_pokladov", dynamit);
        markus.pridajUlohu("koza_draka", amulet);

        // === Pridanie postáv do miestností ===
        VstupnaJaskyna.pridajPostavu(rudolf);
        ZaplavenaSien.pridajPostavu(sofia);
        HlavnaChodba.pridajPostavu(markus);
        ChramovaSien.pridajPostavu(lorien);

        for (Prostor prostor : priestory.values()) {
            prostor.setPlan(this);
        }
    }

    /**
     * Metoda vrací odkaz na aktuální prostor, ve ktetém se hráč právě nachází.
     *
     * @return aktuální prostor
     */
    public Prostor getAktualniProstor() {
        return aktualniProstor;
    }

    public Prostor getViteznyProstor() {
        return viteznyProstor;
    }


    /**
     * Metoda nastaví aktuální prostor, používá se nejčastěji při přechodu mezi prostory
     *
     * @param prostor nový aktuální prostor
     */
    public void setAktualniProstor(Prostor prostor) {
        // Zavri truhlu pri odchode z miestnosti
        if (aktualniProstor != null) {
            aktualniProstor.zavriTruhlu();
        }
        this.aktualniProstor = prostor;
        upozorniPozorovatele(ZmenaHry.ZMENA_MISTNOSTI);
    }

    /**
     * Vracia priestor podľa jeho názvu.
     *
     * @param nazev názov priestoru
     * @return priestor alebo null, ak neexistuje
     */
    public Prostor getProstorPodlaNazvu(String nazev) {
        return priestory.get(nazev);
    }

    /**
     * Zablokuje Chrámovú sieň.
     */
    public void zablokujChramovuSien() {
        this.chramovaSienZablokovana = true;
    }

    /**
     * Zistí, či je Chrámová sieň zablokovaná.
     */
    public boolean jeChramovaSienZablokovana() {
        return chramovaSienZablokovana;
    }

    /**
     * Odstráni východ z Veľkej haly do Hlavnej chodby.
     */
    public void odstranDvere() {
        Prostor velkaHala = getProstorPodlaNazvu("VelkaHala");
        Prostor chodba = getProstorPodlaNazvu("HlavnaChodba");
        velkaHala.odstranVychod(chodba);
    }

    public boolean jeVelkaHalaZmenena() {
        return velkaHalaZmenena;
    }

    public void setVelkaHalaZmenena(boolean hodnota) {
        this.velkaHalaZmenena = hodnota;
    }

    /**
     * Aktivuje portál spojením miestností PortalovaKomnata a SkrzPortal.
     */
    public void aktivujPortal() {
        Prostor PortalovaKomnata = getProstorPodlaNazvu("PortalovaKomnata");
        Prostor SkrzPortal = getProstorPodlaNazvu("SkrzPortal");

        if (PortalovaKomnata != null && SkrzPortal != null) {
            PortalovaKomnata.setVychod(SkrzPortal);
            upozorniPozorovatele(ZmenaHry.ZMENA_MISTNOSTI);
        }
    }

    /**
     * Odstráni prekážku v miestnosti Zaval a spojí ju s Jaskyňou pokladov.
     */
    public void odstranPrekazkuZaval() {
        Prostor zaval = getProstorPodlaNazvu("Zaval");
        Prostor poklad = getProstorPodlaNazvu("JaskynaPokladov");
        if (zaval != null && poklad != null) {
            zaval.setVychod(poklad);
            upozorniPozorovatele(ZmenaHry.ZMENA_MISTNOSTI);
        }
    }

    /**
     * Sprístupní portálovú komnatu ako výstup z Veľkej haly.
     */
    public void spristupniPortalovuKomnatuZVelkejHaly() {
        Prostor velkaHala = getProstorPodlaNazvu("VelkaHala");
        Prostor portalovaKomnata = getProstorPodlaNazvu("PortalovaKomnata");
        if (velkaHala != null && portalovaKomnata != null) {
            velkaHala.setVychod(portalovaKomnata);
        }
    }

    /**
     * Zistí, či je dynamit zapálený.
     */
    public boolean jeDynamitZapaleny() {
        return dynamitZapaleny;
    }

    private boolean zavalOdpaleny = false;

    public boolean jeZavalOdpaleny() {
        return zavalOdpaleny;
    }

    public void nastavZavalOdpaleny(boolean hodnota) {
        this.zavalOdpaleny = hodnota;
    }


    /**
     * Nastaví stav dynamitu (zapálený / nezapálený).
     */
    public void setDynamitZapaleny(boolean zapaleny) {
        this.dynamitZapaleny = zapaleny;
    }

    /**
     * Nastaví časovač pre bombu.
     */
    public void setBombTimer(Timer timer) {
        this.bombTimer = timer;
    }

    /**
     * Zruší časovač bomby, ak existuje.
     */
    public void zrusBombTimer() {
        if (bombTimer != null) {
            bombTimer.cancel();
            bombTimer = null;
        }
    }

    /**
     * Zistí, či prebieha súboj.
     */
    public boolean jeSubojAktivny() {
        return subojAktivny;
    }

    /**
     * Ukončí aktuálny súboj.
     */
    public void ukonciSuboj() {
        subojAktivny = false;
    }

    public boolean jeMaskaZobrata() {
        return maskaZobrata;
    }

    public void setMaskaZobrata(boolean hodnota) {
        this.maskaZobrata = hodnota;
    }

    public boolean jePortalAktivovany() {
        return portalAktivovany;
    }

    public void nastavPortalAktivovany(boolean hodnota) {
        this.portalAktivovany = hodnota;
    }

    /**
     * Pridá jeden útok hráča do štatistiky.
     */
    public void pridajUtok() {
        pocetUtokov++;
    }

    /**
     * Pridá jedno uhýbanie hráča do štatistiky.
     */
    public void pridajUhni() {
        pocetUhnuti++;
    }

    /**
     * Vracia počet útokov hráča počas súboja.
     */
    public int getPocetUtokov() {
        return pocetUtokov;
    }

    /**
     * Vracia počet únikov hráča počas súboja.
     */
    public int getPocetUhnuti() {
        return pocetUhnuti;
    }

    /**
     * Nastavuje, či Markus útočí (neimplementované).
     */
    public void nastavMarkusUtoci(boolean utoci) {
    }

    public boolean jeMarkusDorazeny() {
        return markusDorazeny;
    }

    public void setMarkusDorazeny(boolean hodnota) {
        this.markusDorazeny = hodnota;
    }


    /**
     * Zistí, či je Markus zradca.
     */
    public boolean jeMarkusZradca() {
        return markusZradca;
    }

    /**
     * Nastaví stav, či je Markus zradca.
     */
    public void nastavMarkusZradca(boolean zradca) {
        this.markusZradca = zradca;
    }

    /**
     * Dorazí Markusa a vloží dynamit do miestnosti.
     */
    public void dorazMarkusa() {
        Prostor velkaHala = getProstorPodlaNazvu("VelkaHala");
        Vec dynamit = VecFactory.vytvor("dynamit");
        velkaHala.vlozVec(dynamit);

        subojAktivny = false;
        markusZivy = false;
    }

    /**
     * Začne nový súboj – vynuluje štatistiky.
     */
    public void zacniSuboj() {
        subojAktivny = true;
        pocetUtokov = 0;
        pocetUhnuti = 0;
    }

    /**
     * Otvorí chrámové dvere.
     */
    public void otvorChramoveDvere() {
        chramoveDvereOtvorene = true;
    }

    /**
     * Zistí, či sú chrámové dvere otvorené.
     */
    public boolean suChramoveDvereOtvorene() {
        return chramoveDvereOtvorene;
    }

    /**
     * Spustí časovač na utopenie v podvodnej pasáži.
     */
    public void spustiCasovacNaUtopenie(Hra hra) {
        zrusCasovac();
        pasazTimer = new Timer();
        pasazTimer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                hra.setKonecHry(true);
                hra.utopenieSa();
            }
        }, 20_000);
    }

    /**
     * Zruší bežiaci časovač na utopenie.
     */
    public void zrusCasovac() {
        if (pasazTimer != null) {
            pasazTimer.cancel();
            pasazTimer = null;
        }
    }

    /**
     * Vloží magické dvere medzi Veľkú halu a Hlavnú chodbu.
     */
    public void vlozMagickeDvere() {
        Prostor velkaHala = getProstorPodlaNazvu("VelkaHala");
        Prostor hlavnaChodba = getProstorPodlaNazvu("HlavnaChodba");

        Vec magickeDvere = new Vec("dvere", false);
        velkaHala.vlozVec(magickeDvere);
        velkaHala.setVychod(hlavnaChodba);
    }

    /**
     * Zistí, či už bol obraz vo Veľkej hale preskúmaný.
     */
    public boolean jeObrazPreskumany() {
        return obrazPreskumany;
    }

    /**
     * Nastaví, či je obraz vo Veľkej hale preskúmaný.
     */
    public void setObrazPreskumany(boolean preskumany) {
        this.obrazPreskumany = preskumany;
    }

    /**
     * Nastaví, či je aktívna možnosť doraziť Markusa.
     */
    public void nastavMoznostDorazenia(boolean hodnota) {
        this.moznostDorazenia = hodnota;
    }

    /**
     * Zistí, či je aktívna možnosť doraziť Markusa.
     */
    public boolean jeMoznostDorazenia() {
        return moznostDorazenia;
    }

    /**
     * Nastaví, či je Markus nažive.
     */
    public void setMarkusZivy(boolean zivy) {
        this.markusZivy = zivy;
    }

    /**
     * Zistí, či je Markus nažive.
     */
    public boolean jeMarkusZivy() {
        return markusZivy;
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

    public boolean jeMarkusPorazeny() {
        return markusPorazeny;
    }

    public void setMarkusPorazeny(boolean porazeny) {
        this.markusPorazeny = porazeny;
    }

}