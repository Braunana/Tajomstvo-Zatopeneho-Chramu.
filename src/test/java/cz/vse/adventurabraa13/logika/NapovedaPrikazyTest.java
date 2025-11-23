package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test pre príkaz "napoveda" – overuje výpis platných príkazov.
 */
public class NapovedaPrikazyTest {

    private Hra hra;
    private PrikazNapoveda prikazNapoveda;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        prikazNapoveda = new PrikazNapoveda(hra.getSeznamPrikazu());
    }

    @Test
    public void testNapovedaObsahujePrikazy() {
        String vystup = prikazNapoveda.provedPrikaz();

        assertTrue(vystup.contains("napoveda"), "Výstup by mal obsahovať príkaz 'napoveda'.");
        assertTrue(vystup.contains("vezmi"), "Výstup by mal obsahovať príkaz 'vezmi'.");
        assertTrue(vystup.contains("jdi"), "Výstup by mal obsahovať príkaz 'jdi'.");
        assertTrue(vystup.contains("konec"), "Výstup by mal obsahovať príkaz 'konec'.");
    }
}
