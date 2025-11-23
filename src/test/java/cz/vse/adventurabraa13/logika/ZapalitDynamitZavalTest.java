package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test pre zapálenie dynamitu v miestnosti Zaval.
 */
public class ZapalitDynamitZavalTest {

    private Hra hra;
    private HerniPlan plan;
    private Batoh batoh;
    private Prostor zaval;
    private PrikazZapalit prikazZapalit;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        batoh = hra.getBatoh();

        // Vložíme hráča do miestnosti Zaval
        zaval = plan.getProstorPodlaNazvu("Zaval");
        plan.setAktualniProstor(zaval);

        // Pridáme dynamit do batohu
        Vec dynamit = VecFactory.vytvor("dynamit");
        batoh.vlozVec(dynamit);

        prikazZapalit = new PrikazZapalit(plan, hra);
    }

    @Test
    public void testZapalitDynamitVZavale() {
        String vystup = prikazZapalit.provedPrikaz("dynamit");

        assertTrue(plan.jeDynamitZapaleny(), "Dynamit by mal byť zapálený.");
        assertTrue(vystup.contains("Zapálil si dynamit"), "Výstup by mal potvrdiť zapálenie.");
    }
}
