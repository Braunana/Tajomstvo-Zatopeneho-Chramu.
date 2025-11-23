package cz.vse.adventurabraa13.logika;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Trieda {@code Prostor} reprezentuje jedno konkrétne miesto (miestnosť, priestor)
 * v hernom svete adventúry.
 * <p>
 * Každý priestor má svoj názov, popis, môže obsahovať predmety, postavy,
 * a môže mať pripojené susedné priestory ako východy.
 * <p>
 * Rozšírené o truhlu, interakcie s postavami a špeciálne správanie.
 *
 * @author Michael Kolling, Lubos Pavlicek, Jarmila Pavlickova
 * @version pre školský rok 2016/2017, upravil Andrej 2025
 */
public class Prostor {

    private String nazev;
    private String popis;
    private Set<Prostor> vychody; // obsahuje sousední místnosti
    private Map<String, Vec> veci; // predmety v priestore
    private Map<String, Postava> postavy; // postavy v priestore
    private HerniPlan plan;
    private Map<String, Vec> truhla; // obsah truhly
    private boolean jeTruhlaOtvorena = false;
    private boolean jeTruhlaPritomna = false;
    private String obrazokNazov;

    /**
     * Konštruktor – vytvára nový priestor so zadaným názvom a popisom.
     *
     * @param nazev názov priestoru (napr. "hala")
     * @param popis textový popis prostredia
     */
    public Prostor(String nazev, String popis) {
        this.nazev = nazev;
        this.popis = popis;
        this.obrazokNazov = nazev;
        vychody = new HashSet<>();
        veci = new HashMap<>();
        postavy = new HashMap<>();
        truhla = new HashMap<>();
    }

    /**
     * Nastaví vlastný názov obrázka pre tento priestor.
     *
     * @param obrazokNazov názov súboru obrázka (bez prípony)
     */
    public void setObrazokNazov(String obrazokNazov) {
        this.obrazokNazov = obrazokNazov;
    }

    /**
     * Vráti názov obrázka pre tento priestor.
     *
     * @return názov obrázka
     */
    public String getObrazokNazov() {
        return obrazokNazov;
    }

    /**
     * Skontroluje, či sa vec v priestore nachádza.
     */
    public boolean obsahujeVec(String nazevVeci) {
        return veci.containsKey(nazevVeci);
    }

    /**
     * Získa vec podľa názvu (bez odobratia).
     */
    public Vec getVec(String nazevVeci) {
        return veci.get(nazevVeci);
    }

    /**
     * Vráti zoznam vecí v priestore ako text.
     */
    public String seznamVeci() {
        if (veci.isEmpty()) {
            return "žiadne predmety";
        }
        return String.join(", ", veci.keySet());
    }

    /**
     * Definuje východ z prostoru (sousední/vedlejsi prostor). Vzhledem k tomu,
     * že je použit Set pro uložení východů, může být sousední prostor uveden
     * pouze jednou (tj. nelze mít dvoje dveře do stejné sousední místnosti).
     * Druhé zadání stejného prostoru tiše přepíše předchozí zadání (neobjeví se
     * žádné chybové hlášení). Lze zadat též cestu ze do sebe sama.
     *
     * @param vedlejsi prostor, který sousedi s aktualnim prostorem.
     */
    public void setVychod(Prostor vedlejsi) {
        vychody.add(vedlejsi);
    }

    /**
     * Metoda equals pro porovnání dvou prostorů. Překrývá se metoda equals ze
     * třídy Object. Dva prostory jsou shodné, pokud mají stejný název. Tato
     * metoda je důležitá z hlediska správného fungování seznamu východů (Set).
     * <p>
     * Bližší popis metody equals je u třídy Object.
     *
     * @param o object, který se má porovnávat s aktuálním
     * @return hodnotu true, pokud má zadaný prostor stejný název, jinak false
     */
    @Override
    public boolean equals(Object o) {
        // porovnáváme zda se nejedná o dva odkazy na stejnou instanci
        if (this == o) {
            return true;
        }
        // porovnáváme jakého typu je parametr
        if (!(o instanceof Prostor)) {
            return false;    // pokud parametr není typu Prostor, vrátíme false
        }
        // přetypujeme parametr na typ Prostor
        Prostor druhy = (Prostor) o;

        //metoda equals třídy java.util.Objects porovná hodnoty obou názvů.
        //Vrátí true pro stejné názvy a i v případě, že jsou oba názvy null,
        //jinak vrátí false.

        return (java.util.Objects.equals(this.nazev, druhy.nazev));
    }

    /**
     * metoda hashCode vraci ciselny identifikator instance, ktery se pouziva
     * pro optimalizaci ukladani v dynamickych datovych strukturach. Pri
     * prekryti metody equals je potreba prekryt i metodu hashCode. Podrobny
     * popis pravidel pro vytvareni metody hashCode je u metody hashCode ve
     * tride Object
     */
    @Override
    public int hashCode() {
        int vysledek = 3;
        int hashNazvu = java.util.Objects.hashCode(this.nazev);
        vysledek = 37 * vysledek + hashNazvu;
        return vysledek;
    }

    /**
     * Vrací název prostoru (byl zadán při vytváření prostoru jako parametr
     * konstruktoru)
     *
     * @return název prostoru
     */
    public String getNazev() {
        return nazev;
    }

    /**
     * Vrací "dlouhý" popis prostoru, který může vypadat následovně: Jsi v
     * mistnosti/prostoru vstupni hala budovy VSE na Jiznim meste. vychody:
     * chodba bufet ucebna
     *
     * @return Dlouhý popis prostoru
     */
    public String dlouhyPopis() {
        String result = "\n" + popis + ".\n"
                + popisVychodu() + "\n"
                + "Predmety: " + seznamVeci();

        if (!postavy.isEmpty()) {
            for (Postava postava : postavy.values()) {
                if (!(this.nazev.equalsIgnoreCase("VelkaHala") && postava.getMeno().equalsIgnoreCase("Markus") && !plan.jeMarkusZivy())) {
                    result += "\n" + postava.getMeno() + ": " + postava.getPopis();
                }
            }
        }

        return result;
    }

    /**
     * Vrací textový řetězec, který popisuje sousední východy, například:
     * "vychody: hala ".
     *
     * @return Popis východů - názvů sousedních prostorů
     */
    private String popisVychodu() {
        StringBuilder vracenyText = new StringBuilder("Východy: ");
        boolean prvy = true;
        for (Prostor sousedni : vychody) {
            if (!prvy) {
                vracenyText.append(", ");
            }
            vracenyText.append(sousedni.getNazev());
            prvy = false;
        }
        return vracenyText.toString();
    }

    /**
     * Vrací prostor, který sousedí s aktuálním prostorem a jehož název je zadán
     * jako parametr. Pokud prostor s udaným jménem nesousedí s aktuálním
     * prostorem, vrací se hodnota null.
     *
     * @param nazevSouseda Jméno sousedního prostoru (východu)
     * @return Prostor, který se nachází za příslušným východem, nebo hodnota
     * null, pokud prostor zadaného jména není sousedem.
     */
    public Prostor vratSousedniProstor(String nazevSouseda) {
        List<Prostor> hledaneProstory =
                vychody.stream()
                        .filter(sousedni -> sousedni.getNazev().equals(nazevSouseda))
                        .collect(Collectors.toList());

        if (nazevSouseda.equalsIgnoreCase("dvere") && this.nazev.equalsIgnoreCase("VelkaHala")) {
            return vratSousedniProstor("HlavnaChodba");
        }

        if (hledaneProstory.isEmpty()) {
            return null;
        } else {
            return hledaneProstory.get(0);
        }
    }

    /**
     * Vrací kolekci obsahující prostory, se kterými tento prostor sousedí.
     * Takto získaný seznam sousedních prostor nelze upravovat (přidávat,
     * odebírat východy) protože z hlediska správného návrhu je to plně
     * záležitostí třídy Prostor.
     *
     * @return Nemodifikovatelná kolekce prostorů (východů), se kterými tento
     * prostor sousedí.
     */
    public Collection<Prostor> getVychody() {
        return Collections.unmodifiableCollection(vychody);
    }

    /**
     * Vloží vec do priestoru.
     */
    public void vlozVec(Vec vec) {
        veci.put(vec.getNazev(), vec);
        if (plan != null) {
            plan.notifikujZmenuPredmetov();
        }
    }

    /**
     * Nastaví herný plán (napr. pre prístup k živému Markovi).
     */
    public void setPlan(HerniPlan herniPlan) {
        this.plan = herniPlan;
    }

    /**
     * Vloží predmet do truhly.
     */
    public void vlozVecDoTruhly(Vec vec) {
        truhla.put(vec.getNazev(), vec);
    }

    /**
     * Odoberie vec z priestoru podľa názvu (napr. pri "vezmi").
     * Ak tam nie je, vráti null.
     */
    public Vec odeberVec(String nazevVeci) {
        Vec vec = veci.remove(nazevVeci);

        if (vec != null && plan != null) {
            plan.notifikujZmenuPredmetov();
        }
        return vec;
    }

    /**
     * Odstráni predmet z truhly podľa názvu.
     */
    public Vec odeberVecZTruhly(String nazevVeci) {
        Vec odstranena = truhla.remove(nazevVeci);

        if (odstranena != null && plan != null) {
            plan.notifikujZmenuPredmetov();
        }

        return odstranena;
    }

    /**
     * Vráti všetky predmety nachádzajúce sa v truhle.
     */
    public Collection<Vec> getTruhlaObsah() {
        return truhla.values();
    }

    /**
     * Pridá postavu do priestoru.
     */
    public void pridajPostavu(Postava postava) {
        postavy.put(postava.getMeno(), postava);
    }

    /**
     * Vráti postavu podľa jej mena.
     */
    public Postava getPostava(String meno) {
        return postavy.get(meno);
    }

    /**
     * Odstráni postavu z priestoru.
     */
    public void odstranPostavu(String meno) {
        postavy.remove(meno);
    }

    /**
     * Nastaví nový popis priestoru.
     */
    public void setPopis(String novyPopis) {
        this.popis = novyPopis;
    }

    /**
     * Odstráni konkrétny východ.
     */
    public void odstranVychod(Prostor aky) {
        vychody.remove(aky);
    }

    /**
     * Odstráni predmet z priestoru podľa názvu.
     */
    public void odstranVec(String meno) {
        if (veci.remove(meno) != null && plan != null) {
            plan.notifikujZmenuPredmetov();
        }
    }

    /**
     * Nastaví, či sa v priestore nachádza truhla.
     */
    public void nastavTruhluPritomnu(boolean hodnota) {
        this.jeTruhlaPritomna = hodnota;
    }

    /**
     * Zistí, či sa v priestore nachádza truhla.
     */
    public boolean jeTruhlaPritomna() {
        return jeTruhlaPritomna;
    }

    /**
     * Označí truhlu ako otvorenú.
     */
    public void otvorTruhlu() {
        jeTruhlaOtvorena = true;
        if (plan != null) {
            plan.notifikujZmenuPredmetov();
        }
    }

    /**
     * Označí truhlu ako zatvorenú.
     */
    public void zavriTruhlu() {
        jeTruhlaOtvorena = false;
        if (plan != null) {
            plan.notifikujZmenuPredmetov();
        }
    }

    /**
     * Zistí, či je truhla aktuálne otvorená.
     */
    public boolean jeTruhlaOtvorena() {
        return jeTruhlaOtvorena;
    }

    /**
     * Vracia kolekciu vecí nachádzajúcich sa v priestore.
     *
     * @return kolekcia vecí v priestore
     */
    public Collection<Vec> getVeci() {
        if (jeTruhlaOtvorena) {
            // Vráť veci z priestoru aj z truhly
            Collection<Vec> vsetkyVeci = new ArrayList<>(veci.values());
            vsetkyVeci.addAll(truhla.values());
            return vsetkyVeci;
        }
        return veci.values();
    }

    @Override
    public String toString() {
        return getNazev();
    }
}
