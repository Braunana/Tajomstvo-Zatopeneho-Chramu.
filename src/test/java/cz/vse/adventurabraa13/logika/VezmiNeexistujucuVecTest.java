package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testuje správanie príkazu "vezmi", keď sa hráč pokúsi zobrať neexistujúci predmet.
 */
public class VezmiNeexistujucuVecTest {

    private Hra hra;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
    }

    @Test
    public void testVezmiNeexistujucuVec() {
        String vystup = hra.zpracujPrikaz("vezmi lietadlo");
        assertEquals("Taká vec tu nie je.", vystup);
    }
}
