package cz.vse.adventurabraa13.logika;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test pre príkaz "pozri" na objekt "obraz" vo Veľkej hale – prvé preskúmanie.
 */
public class PozriObrazPrvyKratTest {

    private Hra hra;
    private HerniPlan plan;
    private Prostor velkaHala;
    private PrikazPozri prikazPozri;

    @BeforeEach
    public void setUp() {
        hra = new Hra();
        plan = hra.getPlan();

        // Nastavíme aktuálny priestor na Veľkú halu
        velkaHala = plan.getProstorPodlaNazvu("VelkaHala");
        plan.setAktualniProstor(velkaHala);

        // Uistíme sa, že obraz ešte nebol preskúmaný
        plan.setObrazPreskumany(false);

        prikazPozri = new PrikazPozri(plan);
    }

    @Test
    public void testPozriObrazPrvyKrat() {
        String vystup = prikazPozri.provedPrikaz("obraz");

        assertTrue(vystup.contains("mapa"), "Výstup by mal obsahovať zmienku o mape.");
        assertTrue(plan.jeObrazPreskumany(), "Obraz by mal byť označený ako preskúmaný.");
        assertTrue(velkaHala.obsahujeVec("mapa_pokladov"), "Mapa by mala byť vložená do miestnosti.");
    }
}
