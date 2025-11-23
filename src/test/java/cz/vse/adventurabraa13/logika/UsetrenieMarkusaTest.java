package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test ušetrenia Markusa počas súboja.
 * Overuje, že po použití príkazu "uhni", keď je dostupná možnosť doraziť:
 * - Markus ostane nažive
 * - Dynamit sa objaví vo Veľkej hale
 * - Výstup obsahuje zmienku o ušetrení
 */
public class UsetrenieMarkusaTest {

    private Hra hra;
    private HerniPlan plan;
    private Prostor velkaHala;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        velkaHala = plan.getProstorPodlaNazvu("VelkaHala");

        // Simuluj súboj s možnosťou ušetriť
        plan.zacniSuboj();
        plan.pridajUtok();
        plan.pridajUhni();
        plan.nastavMoznostDorazenia(true);
        plan.setAktualniProstor(velkaHala);
    }

    @Test
    public void testUsetrenieMarkusa() {
        String vystup = hra.zpracujPrikaz("uhni");

        assertTrue(plan.jeMarkusZivy(), "Markus by mal ostať nažive.");
        assertNotNull(velkaHala.getVec("dynamit"), "Vo Veľkej hale by sa mal objaviť dynamit.");
        assertTrue(vystup.toLowerCase().contains("ušetril") || vystup.toLowerCase().contains("markus"),
                "Výstup má obsahovať zmienku o ušetrení Markusa.");
    }
}