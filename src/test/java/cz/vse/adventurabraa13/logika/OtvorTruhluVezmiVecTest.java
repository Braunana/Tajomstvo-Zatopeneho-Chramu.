package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testuje, že hráč môže otvoriť truhlu a zobrať z nej predmet.
 */
public class OtvorTruhluVezmiVecTest {

    private Hra hra;
    private HerniPlan plan;
    private Batoh batoh;
    private Prostor miestnost;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        batoh = hra.getBatoh();

        // Priprav priestor s truhlou
        miestnost = new Prostor("TestMiestnost", "Testovacia miestnosť s truhlou");
        plan.setAktualniProstor(miestnost);

        Vec obvaz = VecFactory.vytvor("obvaz");
        miestnost.vlozVecDoTruhly(obvaz);
        miestnost.nastavTruhluPritomnu(true);
        miestnost.otvorTruhlu();
    }

    @Test
    public void testVezmiVecZTruhly() {
        String vystup = hra.zpracujPrikaz("vezmi obvaz");

        assertTrue(vystup.contains("Vzal si obvaz"), "Správa by mala potvrdiť zobratie obväzu.");
        assertTrue(batoh.obsahujeVec("obvaz"), "Obväz by mal byť v batohu.");
        assertNull(miestnost.odeberVecZTruhly("obvaz"), "Obväz by už nemal byť v truhle.");
    }
}