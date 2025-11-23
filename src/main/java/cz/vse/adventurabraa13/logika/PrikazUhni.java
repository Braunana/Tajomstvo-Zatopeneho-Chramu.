package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazUhni} reprezentuje príkaz "uhni", ktorý umožňuje
 * hráčovi vyhnúť sa útoku počas súboja s nepriateľom.
 * <p>
 * V špeciálnych prípadoch vedie uhýbanie k možnosti doraziť alebo ušetriť protivníka,
 * čo ovplyvňuje ďalší priebeh hry.
 * <p>
 * Príklad použitia: <pre>uhni</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazUhni implements IPrikaz {

    private static final String NAZEV = "uhni";
    private HerniPlan plan;

    /**
     * Konštruktor príkazu.
     *
     * @param plan herný plán obsahujúci stav hry a priestory
     */
    public PrikazUhni(HerniPlan plan) {
        this.plan = plan;
    }

    /**
     * Vykoná príkaz "uhni".
     * <p>
     * Ak prebieha súboj, hráč sa pokúsi uhýbať. Po dvoch kolách súboja vznikne možnosť doraziť alebo ušetriť nepriateľa.
     * Ak hráč ušetrí protivníka, získa špeciálnu odmenu a súboj končí mierovou cestou.
     *
     * @param parametry tento príkaz neočakáva žiadne parametre
     * @return textový výstup opisu situácie podľa aktuálneho stavu hry
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (!plan.jeSubojAktivny()) {
            return "Nemáš sa pred kým uhýbať.";
        }

        // Ak je možnosť doraziť a hráč sa rozhodne uhýbať, nepriateľ je ušetrený
        if (plan.jeMoznostDorazenia()) {
            plan.ukonciSuboj();
            plan.setMarkusZivy(true);

            Prostor velkaHala = plan.getProstorPodlaNazvu("VelkaHala");
            velkaHala.vlozVec(new ExplozivnaVec("dynamit", 2));
            velkaHala.setPopis("Vstúpil si do obrovskej miestnosti. Po zemi ležia rozhádzané obrazy. Markus sedí opretý o stenu, zranený, no živý. Mlčky ťa sleduje – boj je za vami.");
            plan.setAktualniProstor(velkaHala);

            return "Ušetril si Markusa. Kľakol na kolená a mlčky ti podáva dynamit – v očiach má vďačnosť aj hanbu.." +
                    "\nPredmety: obraz, dvere, dynamit";
        }

        plan.pridajUhni();

        int pocetUtokov = plan.getPocetUtokov();
        int pocetUhnuti = plan.getPocetUhnuti();

        if (pocetUtokov + pocetUhnuti >= 2) {
            plan.nastavMoznostDorazenia(true);
            return "Markus padá na zem, máš šancu ho doraziť alebo ušetriť. Môžeš použiť 'utok' (dorazenie) alebo 'uhni' (ušetrenie).";
        }

        return "Uhýbaš pred Markusovým útokom! Pokračuj v súboji.";
    }

    /**
     * @return názov príkazu ako reťazec ("uhni")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}