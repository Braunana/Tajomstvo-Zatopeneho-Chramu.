package cz.vse.adventurabraa13.logika;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Trieda {@code PrikazZapalit} reprezentuje príkaz, ktorým môže hráč zapáliť dynamit.
 * <p>
 * Tento príkaz je špeciálny, pretože spúšťa časovač (10 sekúnd), po ktorom dynamit exploduje,
 * ak hráč dovtedy nestihne dynamit vyhodiť na vhodnom mieste.
 * <p>
 * Príkaz funguje len v miestnosti "Zaval" a len na objekt "dynamit", ktorý musí mať hráč pri sebe.
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazZapalit implements IPrikaz {
    private static final String NAZEV = "zapalit";
    private HerniPlan plan;
    private Hra hra;
    private Timer timer;

    /**
     * Konštruktor príkazu nastaví herný plán a hlavnú hru.
     *
     * @param plan herný plán
     * @param hra  hlavná hra
     */
    public PrikazZapalit(HerniPlan plan, Hra hra) {
        this.plan = plan;
        this.hra = hra;
    }

    /**
     * Vráti názov príkazu ako reťazec.
     *
     * @return názov príkazu ("zapalit")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }

    /**
     * Vykoná príkaz "zapalit" – ak má hráč dynamit a nachádza sa v miestnosti "Zaval",
     * dynamit sa zapáli a spustí sa 10-sekundový časovač. Ak hráč dovtedy nevyhodí dynamit,
     * hra končí výbuchom.
     *
     * @param parametry očakáva jeden parameter – názov veci ("dynamit")
     * @return výstupná správa pre hráča
     */
    @Override
    public String provedPrikaz(String... parametry) {
        Batoh batoh = hra.getBatoh();

        if (parametry.length == 0) {
            return "Čo chceš zapáliť? Zadaj názov veci.";
        }

        String nazovVeci = parametry[0];

        if (!nazovVeci.equals("dynamit")) {
            return "Túto vec nemôžeš zapáliť";
        }

        if (!batoh.obsahujeVec("dynamit")) {
            return "Nemáš pri sebe žiadny dynamit.";
        }

        Prostor aktualna = plan.getAktualniProstor();

        if (!aktualna.getNazev().equalsIgnoreCase("Zaval")) {
            return "Tu by som dynamit radšej nezapalovaľ.";
        }

        if (plan.jeDynamitZapaleny()) {
            return "Dynamit je už zapálený!";
        }

        plan.setDynamitZapaleny(true);

        timer = new Timer();
        plan.setBombTimer(timer);
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (plan.jeDynamitZapaleny()) {
                    hra.setKonecHry(true);
                    hra.BucholDynamitUmrel();
                }
            }
        }, 10000);

        return "Zapálil si dynamit! Máš 10 sekúnd na to, aby si ho vyhodil.";
    }
}