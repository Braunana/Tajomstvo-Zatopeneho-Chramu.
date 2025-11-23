package cz.vse.adventurabraa13.logika;

/**
 * Trieda {@code PrikazPokecajS} reprezentuje príkaz "pokecajS", ktorý umožňuje hráčovi komunikovať
 * s postavami v aktuálnom priestore.
 * <p>
 * Tento príkaz spracováva špeciálne reakcie niektorých postáv – napr. hádanky alebo úlohy,
 * a podľa mena postavy vypíše jej repliky alebo požiadavky.
 * <p>
 * Príklad použitia: <pre>pokecajS Rudolf</pre>
 *
 * @author Andrej
 * @version 2025-06-06
 */
public class PrikazPokecajS implements IPrikaz {

    private static final String NAZEV = "pokecajS";
    private HerniPlan plan;

    /**
     * Konštruktor príkazu.
     *
     * @param herniPlan herný plán s aktuálnym priestorom a postavami
     */
    public PrikazPokecajS(HerniPlan herniPlan) {
        this.plan = herniPlan;
    }

    /**
     * Vykoná príkaz "pokecajS" – hráč komunikuje s postavou v aktuálnom priestore.
     * Môže ísť o špeciálnu interakciu s hádankou, úlohou alebo len jednoduchý rozhovor.
     *
     * @param parametry očakáva sa jedno slovo – meno postavy
     * @return textová reakcia postavy alebo chybová hláška
     */
    @Override
    public String provedPrikaz(String... parametry) {
        if (parametry.length == 0) {
            return "S kým chceš pokecať? Zadaj meno postavy.";
        }

        String menoPostavy = parametry[0];
        Prostor aktualniProstor = plan.getAktualniProstor();
        Postava postava = aktualniProstor.getPostava(menoPostavy);

        if (postava == null) {
            return "Taká postava tu nie je.";
        }

        StringBuilder sprava = new StringBuilder();

        // Rudolf
        if (postava.getMeno().equalsIgnoreCase("Rudolf")) {
            sprava.append("\nPomoc... prosím... Niečo ma tu prenasleduje... Cítim to... Je to niečo, čo ma sleduje... stále za mnou. ")
                    .append("\nMoje oči... nie sú moje... Niekto... niekto ma tu drží. Prosím, nechaj ma ísť... nedotýkaj sa... nič neber... musíme odísť!\n\n** Jeho noha.. vyzerá hrôzostrašne, pravdepodobne by sa mu zišiel obväz.");
            return sprava.toString();
        }

        // Sofia
        if (postava.getHadankaOtazka() != null) {
            sprava.append("\nLen blázon hľadá cestu ďalej bez skúšky, zašepká hlasom ostrým ako nožík.\n" +
                    "Odpovedz, alebo tu naveky zostaneš.\n" +
                    "Hádanka znie: ").append(postava.getHadankaOtazka());
            return sprava.toString();
        }

        // Markus
        java.util.List<String> poziadavky = postava.getZoznamPoziadaviek();
        if (!poziadavky.isEmpty()) {
            sprava.append("\nHľadám: ");
            for (String vec : poziadavky) {
                sprava.append(vec).append(", ");
            }
            sprava.setLength(sprava.length() - 2);
            return sprava.toString();
        }

        // Bežné správanie pre ostatné postavy
        sprava.append("(Mlčí...)");
        return sprava.toString();
    }

    /**
     * @return názov príkazu ako reťazec ("pokecajS")
     */
    @Override
    public String getNazev() {
        return NAZEV;
    }
}
