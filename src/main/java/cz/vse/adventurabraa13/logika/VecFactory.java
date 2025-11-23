// Domácí úkol – návrhový vzor: Factory
package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code VecFactory} implementuje návrhový vzor <b>Factory</b>.
 * <p>
 * Slúži na vytváranie inštancií triedy {@link Vec} (alebo jej potomkov, napr. {@link ExplozivnaVec})
 * na základe reťazcového identifikátora.
 * <p>
 * Tento prístup zjednodušuje správu a rozšíriteľnosť zoznamu dostupných objektov v hre.
 * <p>
 * Použitie: <pre>Vec fakla = VecFactory.vytvor("fakla");</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class VecFactory {

    /**
     * Vytvorí objekt typu {@link Vec} na základe jeho názvu.
     * <p>
     * Ak názov zodpovedá špeciálnej veci (napr. "dynamit"), vráti sa jej konkrétna implementácia.
     *
     * @param nazov názov objektu, ktorý sa má vytvoriť
     * @return inštancia objektu {@code Vec} alebo jeho potomka
     * @throws IllegalArgumentException ak názov nezodpovedá žiadnej známej veci
     */
    public static Vec vytvor(String nazov) {
        switch (nazov) {
            case "fakla":
                return new Vec("fakla", true, 2);
            case "mec":
                return new Vec("mec", true, 3);
            case "potapacske_okuliare":
                return new Vec("potapacske_okuliare", true, 1);
            case "kluc":
                return new Vec("kluc", true, 1);
            case "zlata_maska":
                return new Vec("zlata_maska", true, 1);
            case "obvaz":
                return new Vec("obvaz", true, 1);
            case "amulet":
                return new Vec("amulet", true, 1);
            case "zlaty_ingot":
                return new Vec("zlaty_ingot", true, 2);
            case "truhla":
                return new Vec("truhla", false);
            case "napis":
                return new Vec("napis", false);
            case "dynamit":
                return new ExplozivnaVec("dynamit", 2);
            case "portal":
                return new Vec("portal", false);
            case "obraz":
                return new Vec("obraz", false);
            case "mapa_pokladov":
                return new Vec("mapa_pokladov", true, 1);
            case "koza_draka":
                return new Vec("koza_draka", true, 1);
            case "studna":
                return new Vec("studna", false);
            default:
                throw new IllegalArgumentException("Neznámy názov veci: " + nazov);
        }
    }
}