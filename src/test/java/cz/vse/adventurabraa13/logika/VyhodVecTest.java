package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testovacia trieda pre príkaz "vyhod".
 */
public class VyhodVecTest {

    private Hra hra;
    private Batoh batoh;
    private HerniPlan plan;
    private Prostor aktualny;
    private Vec fakla;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        batoh = hra.getBatoh();
        aktualny = plan.getAktualniProstor();

        fakla = VecFactory.vytvor("fakla");
        batoh.vlozVec(fakla);
    }

    @Test
    public void testVyhodenieVeciZBatohu() {
        IPrikaz prikazVyhod = new PrikazVyhod(plan, hra);
        String vystup = prikazVyhod.provedPrikaz("fakla");

        assertFalse(batoh.obsahujeVec("fakla"), "Fakla by nemala byť v batohu.");
        assertTrue(aktualny.obsahujeVec("fakla"), "Fakla by mala byť v priestore.");
        assertTrue(vystup.contains("Vyhodil si vec"), "Výstup by mal obsahovať správnu hlášku.");
    }
}