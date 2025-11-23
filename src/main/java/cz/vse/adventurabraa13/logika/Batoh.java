// Domácí úkol - Singelton
package cz.vse.adventurabraa13.logika;

import cz.vse.adventurabraa13.main.Pozorovatel;
import cz.vse.adventurabraa13.main.PredmetPozorovani;
import cz.vse.adventurabraa13.main.ZmenaHry;
import javafx.application.Platform;

import java.util.*;

/**
 * Trieda Batoh reprezentuje hráčov inventár v hre.
 * Umožňuje vkladať a vyberať prenositeľné veci s obmedzenou hmotnostnou kapacitou.
 * Implementovaná ako Singleton.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class Batoh implements PredmetPozorovani {
    private static Batoh instance;
    private Map<String, Vec> veci;
    private int kapacita;
    private int aktualnaHmotnost = 0;
    private Set<String> nasadeneVeci = new HashSet<>();
    private Map<ZmenaHry, Set<Pozorovatel>> zoznamPozorovatelov = new HashMap<>();

    private Batoh() {
        this.kapacita = 7; // nastavujeme napevno vo vnútri Singletonu
        this.veci = new HashMap<>();
        zoznamPozorovatelov.put(ZmenaHry.ZMENA_BATOHU, new HashSet<>());
    }

    public static Batoh getInstance() {
        if (instance == null) {
            instance = new Batoh();
        }
        return instance;
    }

    @Override
    public void registruj(ZmenaHry zmenahry, Pozorovatel pozorovatel) {
        if (zmenahry == ZmenaHry.ZMENA_BATOHU) {
            zoznamPozorovatelov.get(ZmenaHry.ZMENA_BATOHU).add(pozorovatel);
        }
    }

    private void upovedomPozorovatelov() {
        Set<Pozorovatel> pozorovatelia = zoznamPozorovatelov.get(ZmenaHry.ZMENA_BATOHU);
        if (pozorovatelia != null) {
            Platform.runLater(() -> {
                for (Pozorovatel p : pozorovatelia) {
                    p.aktualizuj();
                }
            });
        }
    }

    /**
     * Označí vec ako nasadenú.
     */
    public void nasadVec(String nazovVeci) {
        nasadeneVeci.add(nazovVeci.toLowerCase());
        upovedomPozorovatelov();
    }

    /**
     * Zistí, či je vec nasadená.
     */
    public boolean jeNasadena(String nazovVeci) {
        return nasadeneVeci.contains(nazovVeci.toLowerCase());
    }

    /**
     * Pokúsi sa vložiť vec do batohu.
     *
     * @return true ak úspešne, false ak kapacita plná alebo vec nie je prenositeľná.
     */
    public boolean vlozVec(Vec vec) {
        if (!vec.isPrenositelna()) {
            return false;
        }
        if (aktualnaHmotnost + vec.getHmotnost() > kapacita) {
            return false;
        }
        veci.put(vec.getNazev(), vec);
        aktualnaHmotnost += vec.getHmotnost();
        upovedomPozorovatelov();
        return true;
    }

    /**
     * Vyberie (odstráni) vec z batohu podľa názvu.
     */
    public Vec vyberVec(String nazov) {
        Vec odstranena = veci.remove(nazov);
        if (odstranena != null) {
            aktualnaHmotnost -= odstranena.getHmotnost();
            upovedomPozorovatelov();
        }
        return odstranena;
    }

    /**
     * Zisti, či má hráč v batohu vec s daným názvom.
     */
    public boolean obsahujeVec(String nazov) {
        return veci.containsKey(nazov);
    }

    /**
     * Vráti textový zoznam vecí v batohu.
     */
    public String vypisVeci() {
        if (veci.isEmpty()) {
            return "Batoh je prázdny.";
        }
        return String.join(", ", veci.keySet());
    }

    /**
     * Aktuálna zaplnená hmotnosť batohu.
     */
    public int getAktualnaHmotnost() {
        return aktualnaHmotnost;
    }

    /**
     * Maximálna kapacita (hmotnosť) batohu.
     */
    public int getKapacita() {
        return kapacita;
    }

    /**
     * Vráti vec podľa názvu (null, ak nie je v batohu).
     */
    public Vec getVec(String nazov) {
        return veci.get(nazov);
    }

    /**
     * Vráti zoznam všetkých vecí v batohu.
     */
    public Collection<Vec> getObsah() {
        return veci.values();
    }

    /**
     * Resetuje batoh - vyčistí všetky veci a nasadené predmety.
     * Používa sa pri novej hre.
     */
    public void reset() {
        veci.clear();
        nasadeneVeci.clear();
        aktualnaHmotnost = 0;
        upovedomPozorovatelov();
    }
}