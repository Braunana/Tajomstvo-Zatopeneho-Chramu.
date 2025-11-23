package cz.vse.adventurabraa13.logika;


/**
 * Trieda {@code PrikazUtok} reprezentuje príkaz "utok", ktorý umožňuje
 * hráčovi zaútočiť na nepriateľa počas súboja.
 * <p>
 * Tento príkaz je dostupný len počas aktívneho súboja. Po dvoch akciách hráča (útok/uhnutie)
 * sa otvorí možnosť doraziť protivníka alebo ho ušetriť.
 * Dorazenie ukončí súboj a zabije protivníka, čo môže ovplyvniť ďalší vývoj deja.
 * <p>
 * Príklad použitia: <pre>utok</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazUtok implements IPrikaz {

    private static final String NAZEV = "utok";
    private HerniPlan plan;

    /**
     * Konštruktor príkazu.
     *
     * @param plan herný plán obsahujúci stav hry a priestory
     */
    public PrikazUtok(HerniPlan plan) {
        this.plan = plan;
    }

    /**
     * Vykoná príkaz "utok".
     * <p>
     * Ak nie je súboj aktívny, príkaz nič neurobí. Po útoku sa zaznamená akcia hráča,
     * a po dvoch kolách sa otvorí možnosť doraziť protivníka. Ak sa tak hráč rozhodne,
     * súboj sa skončí a nepriateľ zomrie, pričom hráč získa špeciálnu odmenu.
     *
     * @param parametry tento príkaz neočakáva žiadne parametre
     * @return textový výstup opisu situácie podľa aktuálneho stavu hry
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (!plan.jeSubojAktivny()) {
            return "Nemáš na koho útočiť.";
        }

        if (plan.jeMoznostDorazenia()) {
            plan.ukonciSuboj();
            plan.setMarkusZivy(false);
            plan.getProstorPodlaNazvu("VelkaHala").vlozVec(new ExplozivnaVec("dynamit", 2));
            plan.dorazMarkusa();
            plan.setMarkusDorazeny(true);
            plan.setAktualniProstor(plan.getProstorPodlaNazvu("VelkaHala"));
            return "Dorazil si Markusa. Z jeho tela vypadol dynamit. Cítiš sa však zvláštne nepokojne...";
        }

        plan.pridajUtok();

        int pocetUtokov = plan.getPocetUtokov();
        int pocetUhnuti = plan.getPocetUhnuti();

        if (pocetUtokov + pocetUhnuti >= 2) {
            plan.nastavMoznostDorazenia(true);
            return "Markus padá na zem, máš šancu ho doraziť alebo ušetriť. Môžeš použiť 'utok' (dorazenie) alebo 'uhni' (ušetrenie).";
        }

        return "Zasiahol si Markusa! Pokračuj v súboji.";
    }

    /**
     * @return názov príkazu ako reťazec ("utok")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}