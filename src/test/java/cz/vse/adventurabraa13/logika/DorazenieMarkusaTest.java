package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test dorazenia Markusa počas súboja.
 * Overuje, že po dorazení:
 * - Markus nie je živý
 * - Dynamit sa objaví vo Veľkej hale
 * - Výstup obsahuje zmienku o dorazení
 */
public class DorazenieMarkusaTest {

    private Hra hra;
    private HerniPlan plan;
    private Prostor velkaHala;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();
        velkaHala = plan.getProstorPodlaNazvu("VelkaHala");

        // Aktivuj súboj a vykonaj 2 akcie, aby sa aktivovala možnosť doraziť
        plan.zacniSuboj();
        plan.pridajUtok();
        plan.pridajUhni();
        plan.nastavMoznostDorazenia(true);
        plan.setAktualniProstor(velkaHala);
    }

    @Test
    public void testDorazenieMarkusa() {
        String vystup = hra.zpracujPrikaz("utok");

        assertFalse(plan.jeMarkusZivy(), "Markus by mal byť mŕtvy po dorazení.");
        assertNotNull(velkaHala.getVec("dynamit"), "Vo Veľkej hale by sa mal objaviť dynamit.");
        assertTrue(vystup.toLowerCase().contains("dorazil") || vystup.toLowerCase().contains("markusa"),
                "Výstup má obsahovať zmienku o dorazení Markusa.");
    }
}