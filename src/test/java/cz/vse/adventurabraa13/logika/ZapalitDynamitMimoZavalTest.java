package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testuje, že príkaz "zapalit" nefunguje mimo priestoru "Zaval".
 */
public class ZapalitDynamitMimoZavalTest {

    private Hra hra;
    private Batoh batoh;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        batoh = hra.getBatoh();
        batoh.vlozVec(new ExplozivnaVec("dynamit", 2));
    }

    @Test
    public void testZapalitMimoZaval() {
        // Hráč sa nachádza vo východiskovej miestnosti (napr. Chrámová sieň)
        String vystup = hra.zpracujPrikaz("zapalit dynamit");
        assertEquals("Tu by som dynamit radšej nezapalovaľ.", vystup);
    }
}
