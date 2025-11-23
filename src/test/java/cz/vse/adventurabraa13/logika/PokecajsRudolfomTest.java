package cz.vse.adventurabraa13.logika;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test triedy PrikazPokecaj – testovanie rozhovoru s Rudolfom,
 * ktorý by mal hráčovi pridať obväz do batohu.
 */
public class PokecajsRudolfomTest {

    private Hra hra;
    private HerniPlan plan;
    private Batoh batoh;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        batoh = hra.getBatoh();

        Prostor ulicka = plan.getProstorPodlaNazvu("BocnaUlicka");
        plan.setAktualniProstor(ulicka);

        Postava rudolf = new Postava("Rudolf", "Stojí tu ticho a sleduje ťa.");
        ulicka.pridajPostavu(rudolf);
    }

    @Test
    public void testRudolfDaFaklu() {
        hra.zpracujPrikaz("jdi ZaplavenaSien");
        hra.zpracujPrikaz("otvor truhla");
        hra.zpracujPrikaz("vezmi obvaz");
        hra.zpracujPrikaz("jdi VstupnaJaskyna");
        String vystup = hra.zpracujPrikaz("daj Rudolf obvaz");
        assertTrue(batoh.obsahujeVec("fakla"), "Po rozhovore s Rudolfom má byť fakla v batohu.");
        assertTrue(vystup.toLowerCase().contains("fakľu"), "Výstup má spomenúť fakľu.");
    }
}
