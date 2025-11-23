package cz.vse.adventurabraa13.logika;

import cz.vse.adventurabraa13.logika.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test automatického výbuchu dynamitu po 10 sekundách, ak ho hráč nevyhodí.
 * POZOR: Tento test simuluje výbuch časovaného objektu, môže trvať cca 11 sekúnd.
 */
public class DynamitCasTest {

    @Test
    public void testVybusPo10Sekundach() throws InterruptedException {
        Hra hra = new Hra();
        HerniPlan plan = hra.getPlan();
        Batoh batoh = hra.getBatoh();

        Prostor zaval = plan.getProstorPodlaNazvu("Zaval");
        plan.setAktualniProstor(zaval);

        Vec dynamit = VecFactory.vytvor("dynamit");
        batoh.vlozVec(dynamit);

        PrikazZapalit zapal = new PrikazZapalit(plan, hra);
        String vystup = zapal.provedPrikaz("dynamit");

        assertTrue(vystup.contains("Zapálil si dynamit"));

        // Počkáme 11 sekúnd, aby sme simulovali oneskorenie výbuchu
        Thread.sleep(11000);

        assertTrue(hra.jeKonecHry(), "Po 10 sekundách bez vyhodenia dynamitu by hra mala skončiť výbuchom.");
    }
}
