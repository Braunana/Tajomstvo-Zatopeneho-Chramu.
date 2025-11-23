package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testuje, že ak hráč zapáli dynamit a vyhodí ho mimo miestnosti "Zaval",
 * hra končí výbuchom (neúspech).
 */
public class VyhodDynamitMimoZavalTest {

    private Hra hra;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        Batoh batoh = hra.getBatoh();
        HerniPlan plan = hra.getPlan();

        // Hráč má zapálený dynamit v batohu
        ExplozivnaVec dynamit = new ExplozivnaVec("dynamit", 2);
        batoh.vlozVec(dynamit);
        plan.setDynamitZapaleny(true);
    }

    @Test
    public void testVyhodZapalenyDynamitMimoZaval() {
        String vystup = hra.zpracujPrikaz("vyhod dynamit");

        assertTrue(hra.konecHry(), "Hra by mala skončiť, dynamit explodoval mimo Zaval.");
        assertTrue(vystup.contains("KONIEC HRY"), "Výstup by mal obsahovať hlášku o konci hry.");
    }
}