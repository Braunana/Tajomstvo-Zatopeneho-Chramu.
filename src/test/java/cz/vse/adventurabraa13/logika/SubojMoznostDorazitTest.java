package cz.vse.adventurabraa13.logika;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test triedy PrikazUtok a PrikazUhni – overuje,
 * že po dvoch akciách počas súboja sa objaví možnosť doraziť nepriateľa.
 */
public class SubojMoznostDorazitTest {

    private Hra hra;
    private HerniPlan plan;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();

        // Simuluj, že súboj začal
        plan.zacniSuboj(); // predpokladaná metóda
        plan.setMarkusZivy(true); // pre istotu

        // Nastav aktuálny priestor (napr. VelkaHala)
        plan.setAktualniProstor(plan.getProstorPodlaNazvu("VelkaHala"));
    }

    @Test
    public void testMoznostDorazitPoDvochAkciach() {
        // 1. akcia – útok
        String vystup1 = hra.zpracujPrikaz("utok");
        assertFalse(plan.jeMoznostDorazenia(), "Po prvej akcii by možnosť doraziť nemala byť aktívna.");

        // 2. akcia – uhni
        String vystup2 = hra.zpracujPrikaz("uhni");
        assertTrue(plan.jeMoznostDorazenia(), "Po druhej akcii by mala byť možnosť doraziť aktívna.");
        assertTrue(vystup2.toLowerCase().contains("doraziť") || vystup2.toLowerCase().contains("dorazenie"),
                "Výstup má naznačiť možnosť doraziť súpera.");
    }
}