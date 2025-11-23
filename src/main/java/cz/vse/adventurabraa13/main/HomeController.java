package cz.vse.adventurabraa13.main;

import cz.vse.adventurabraa13.logika.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class HomeController {
    @FXML
    private ImageView hrac;
    @FXML
    private ListView<Vec> panelBatohu;
    @FXML
    private ListView<Vec> panelItemu;
    @FXML
    private ImageView obrazokMiestnosti;
    @FXML
    private ListView<Prostor> panelVychodu;
    @FXML
    private Button tlacitkoOdesli;
    @FXML
    private TextArea vystup;
    @FXML
    private TextField vstup;

    private MediaPlayer hudbaPlayer;

    private  IHra hra = new Hra();

    private final ObservableList<Vec> seznamBatohu = FXCollections.observableArrayList();
    private final ObservableList<Vec> seznamItemu = FXCollections.observableArrayList();
    private final ObservableList<Prostor> seznamVychodu = FXCollections.observableArrayList();

    private final Map<String, Point2D> souradniceProstoru = new HashMap<>();

    @FXML
    private void initialize() {
        vystup.appendText(hra.vratUvitani()+"\n\n");
        Platform.runLater(() -> vstup.requestFocus());
        panelVychodu.setItems(seznamVychodu);
        panelItemu.setItems(seznamItemu);
        panelBatohu.setItems(seznamBatohu);
        spustiHudbu();
        hra.getPlan().registruj(ZmenaHry.ZMENA_PREDMETOV, this::aktualizujSeznamItemu);
        Batoh.getInstance().registruj(ZmenaHry.ZMENA_BATOHU, this::aktualizujSeznamBatohu);

        panelItemu.setCellFactory(param -> new ListCell<Vec>() {
            @Override
            protected void updateItem(Vec vec, boolean empty) {
                super.updateItem(vec, empty);
                if (empty || vec == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(vec.getNazev());
                    ImageView icon = getItemIcon(vec.getNazev());
                    setGraphic(icon);
                }
            }
        });

        panelBatohu.setCellFactory(param -> new ListCell<Vec>() {
            @Override
            protected void updateItem(Vec vec, boolean empty) {
                super.updateItem(vec, empty);
                if (empty || vec == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(vec.getNazev());
                    ImageView icon = getItemIcon(vec.getNazev());
                    setGraphic(icon);
                }
            }
        });

        hra.getPlan().registruj(ZmenaHry.ZMENA_MISTNOSTI, () -> {
            aktualizujSeznamVychodu();
            aktualizujSeznamItemu();
            aktualizujObrazokMiestnosti();
            aktualizujPolohuHrace();
        });
        hra.registruj(ZmenaHry.KONEC_HRY, () -> aktualizujKonecHry());
        aktualizujSeznamVychodu();
        aktualizujSeznamItemu();
        aktualizujSeznamBatohu();
        aktualizujObrazokMiestnosti();
        souradniceProstoru.put("VstupnaJaskyna", new Point2D(435,244));
        souradniceProstoru.put("ZaplavenaSien", new Point2D(300,244));
        souradniceProstoru.put("HlavnaChodba", new Point2D(574,244));
        souradniceProstoru.put("BocnaUlicka", new Point2D(308,319));
        souradniceProstoru.put("PodvodnaPasaz", new Point2D(165,247));
        souradniceProstoru.put("ChramovaSien", new Point2D(163,179));
        souradniceProstoru.put("VelkaHala", new Point2D(166,100));
        souradniceProstoru.put("Zaval", new Point2D(292,100));
        souradniceProstoru.put("JaskynaPokladov", new Point2D(414,99));
        souradniceProstoru.put("PortalovaKomnata", new Point2D(33,97));
        souradniceProstoru.put("SkrzPortal", new Point2D(36,21));
    }

    private ImageView getItemIcon(String itemName) {
        ImageView imageView = new ImageView();
        String imagePath = "/cz/vse/adventurabraa13/main/obrazky/" + itemName + ".png";

        try {
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            imageView.setImage(image);
            imageView.setFitWidth(40);
            imageView.setFitHeight(40);
        } catch (Exception e) {
            // Ak obrázok neexistuje, použije sa predvolený
            System.err.println("Nenašiel sa obrázok: " + imagePath);
        }

        return imageView;
    }

    @FXML
    private void zobrazNapovedu() {
        Stage napovedaStage = new Stage();
        napovedaStage.setTitle("Nápověda");

        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();
        try {
            // Načíta HTML z resources
            URL url = getClass().getResource("/cz/vse/adventurabraa13/main/napoveda.html");
            if (url != null) {
                engine.load(url.toExternalForm());
            } else {
                engine.loadContent("<html><bodyA><h2>Soubor s nápovědou nebyl nalezen.</h2></body></html>");
            }
        } catch (Exception e) {
            engine.loadContent("<html><body><h2>Chyba při načítání nápovědy.</h2></body></html>");
        }

        Scene scene = new Scene(webView, 600, 400);
        napovedaStage.setScene(scene);
        napovedaStage.show();
    }

    private void spustiHudbu() {
        try {
            if (hudbaPlayer == null) {
                Media media = new Media(getClass().getResource("hudba.mp3").toExternalForm());
                hudbaPlayer = new MediaPlayer(media);
                hudbaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // slučka donekonečna
                hudbaPlayer.setVolume(0.1); // hlasitosť (0.0–1.0)
                hudbaPlayer.play();
            } else if (hudbaPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                hudbaPlayer.play();
            }
        } catch (Exception e) {
            System.out.println("Nepodarilo sa spustiť hudbu: " + e.getMessage());
        }
    }

    @FXML
    private void aktualizujSeznamVychodu() {
        seznamVychodu.clear();
        seznamVychodu.addAll(hra.getPlan().getAktualniProstor().getVychody());
    }

    private void aktualizujPolohuHrace(){
        String prostor = hra.getPlan().getAktualniProstor().getNazev();
        hrac.setLayoutX(souradniceProstoru.get(prostor).getX());
        hrac.setLayoutY(souradniceProstoru.get(prostor).getY());
    }

    @FXML
    private void aktualizujSeznamItemu() {
        seznamItemu.clear();
        seznamItemu.addAll(hra.getPlan().getAktualniProstor().getVeci());
    }

    @FXML
    private void aktualizujSeznamBatohu() {
        seznamBatohu.clear();
        seznamBatohu.addAll(hra.getBatoh().getObsah());
    }

    private void aktualizujObrazokMiestnosti() {
        Prostor aktualnyProstor = hra.getPlan().getAktualniProstor();
        String nazovObrazka = aktualnyProstor.getObrazokNazov();

        if (nazovObrazka.equalsIgnoreCase("PortalovaKomnata") && hra.getPlan().jePortalAktivovany()) {
            nazovObrazka = "PortalovaKomnata2";
        }

        if (nazovObrazka.equalsIgnoreCase("JaskynaPokladov") && hra.getPlan().jeMaskaZobrata()) {
            nazovObrazka = "JaskynaPokladov2";
        }

        if (nazovObrazka.equalsIgnoreCase("VelkaHala") && hra.getPlan().jeMarkusDorazeny()) {
            nazovObrazka = "VelkaHala3";
        }

        if (nazovObrazka.equalsIgnoreCase("VelkaHala") && hra.getPlan().jeVelkaHalaZmenena()) {
            nazovObrazka = "VelkaHala4";
        }

        if (zobrazovatFightObrazok && hra.getPlan().jeSubojAktivny()) {
            return;
        }

        if (nazovObrazka.equalsIgnoreCase("VelkaHala") && hra.getPlan().jeMarkusPorazeny()) {
            nazovObrazka = "VelkaHala2";
        }

        if (nazovObrazka.equalsIgnoreCase("Zaval") && hra.getPlan().jeZavalOdpaleny()) {
            nazovObrazka = "Zaval2";
        }

        try {
            Image image = new Image(HomeController.class.getResourceAsStream(nazovObrazka + ".png"));
            obrazokMiestnosti.setImage(image);
        } catch (Exception e) {
            // Ak obrázok neexistuje, ponechá sa predchádzajúci
        }
    }

    private void aktualizujKonecHry() {
        if (hra.konecHry() && hra instanceof Hra) {
            String poslednaSprava = ((Hra) hra).getPoslednaSprava();
            if (poslednaSprava != null && !poslednaSprava.isEmpty()) {
                vystup.appendText(poslednaSprava + "\n\n");
            }
        }

        vstup.setDisable(hra.konecHry());
        tlacitkoOdesli.setDisable(hra.konecHry());
        panelVychodu.setDisable(hra.konecHry());
        panelBatohu.setDisable(hra.konecHry());
        panelItemu.setDisable(hra.konecHry());
    }

    @FXML
    private void odesliVstup(ActionEvent actionEvent) {
        String prikaz = vstup.getText();
        vstup.clear();
        zpracujPrikaz(prikaz);
    }

    private void zpracujPrikaz(String prikaz) {
        vystup.appendText("> " + prikaz + "\n");
        String vysledek = hra.zpracujPrikaz(prikaz);
        vystup.appendText(vysledek+"\n\n");

        aktualizujObrazokMiestnosti();

        if (vysledek.contains("Použi príkaz 'utok'") || vysledek.contains("Použi príkaz 'uhni'")) {
            Platform.runLater(this::zobrazSoubojOkno);
        }
    }

    public void ukoncitHru(ActionEvent actionEvent) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Ste si istý že chcete hru ukončiť?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK){
            Platform.exit();
        }
    }

    public void klikPanelVychodu(MouseEvent mouseEvent) {
        Prostor cil = panelVychodu.getSelectionModel().getSelectedItem();
        if (cil == null) return;
        String prikaz = PrikazJdi.NAZEV+" "+cil;
        zpracujPrikaz(prikaz);
    }

    public void klikPanelItemu(MouseEvent mouseEvent) {
        Vec vec = panelItemu.getSelectionModel().getSelectedItem();
        if (vec == null) return;

        String nazovVeci = vec.getNazev();

        // Ak je to truhla, otvor ju
        if (nazovVeci.equals("truhla")) {
            zpracujPrikaz("otvor truhla");
            }
        else if (nazovVeci.equals("obraz")) {
            zpracujPrikaz("pozri obraz");
        }
        else if (nazovVeci.equals("dvere")) {
            zpracujPrikaz("jdi dvere");
        }
        else if (nazovVeci.equals("studna")) {
            zpracujPrikaz("pozri studna");
        }
        else if (nazovVeci.equals("portal")) {
            zpracujPrikaz("otvor portal");
        }
        else if (nazovVeci.equals("napis")) {
            zpracujPrikaz("pozri napis");
        }
        else {
            // Inak ju vezmi
            zpracujPrikaz("vezmi " + nazovVeci);
        }
    }

    public void klikPanelBatohu(MouseEvent mouseEvent) {
        Vec vec = panelBatohu.getSelectionModel().getSelectedItem();
        if (vec == null) return;

        String nazovVeci = vec.getNazev();

        if (nazovVeci.equalsIgnoreCase("obvaz") &&
            hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("VstupnaJaskyna")) {
            zpracujPrikaz("daj Rudolf obvaz");
        }

        if (nazovVeci.equalsIgnoreCase("zlaty_ingot") &&
                hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("HlavnaChodba")) {
            zpracujPrikaz("daj Markus zlaty_ingot");
        }

        if (nazovVeci.equalsIgnoreCase("potapacske_okuliare")) {
            zpracujPrikaz("nasadit potapacske_okuliare");
        }

        if (nazovVeci.equalsIgnoreCase("amulet")) {
            zpracujPrikaz("nasadit amulet");
        }

        if (nazovVeci.equalsIgnoreCase("kluc") &&
                hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("PodvodnaPasaz")) {
            zpracujPrikaz("otvor dvere");
        }

        if (nazovVeci.equalsIgnoreCase("koza_draka") &&
                hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("HlavnaChodba")){
            zpracujPrikaz("daj Markus koza_draka");
        }

        if (nazovVeci.equalsIgnoreCase("amulet")) {
            zpracujPrikaz("nasadit amulet");
        }

        if (nazovVeci.equalsIgnoreCase("mapa_pokladov") &&
                hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("HlavnaChodba")){
            zpracujPrikaz("daj Markus mapa_pokladov");
        }

        if (nazovVeci.equalsIgnoreCase("dynamit") &&
                hra.getPlan().getAktualniProstor().getNazev().equalsIgnoreCase("Zaval")){
            zpracujPrikaz("zapalit dynamit");
            zpracujPrikaz("vyhod dynamit");
        }

        if (nazovVeci.equalsIgnoreCase("zlata_maska")) {
            zpracujPrikaz("nasadit zlata_maska");
        }
    }

    @FXML
    public void novaHra(ActionEvent actionEvent) {
        // Vytvor novú hru
        hra = new Hra();

        Batoh.getInstance().reset();

        // Vyčisti výstupnú plochu
        vystup.clear();
        vystup.appendText(hra.vratUvitani() + "\n\n");

        // Zapni ovládacie prvky
        vstup.setDisable(false);
        tlacitkoOdesli.setDisable(false);
        panelVychodu.setDisable(false);
        panelBatohu.setDisable(false);
        panelItemu.setDisable(false);

        // Nastav focus na vstupné pole
        Platform.runLater(() -> vstup.requestFocus());

        // Nastav položky do zoznamov
        panelVychodu.setItems(seznamVychodu);
        panelItemu.setItems(seznamItemu);
        panelBatohu.setItems(seznamBatohu);

        // Registruj observerov
        hra.getPlan().registruj(ZmenaHry.ZMENA_MISTNOSTI, () -> {
            aktualizujSeznamVychodu();
            aktualizujSeznamItemu();
            aktualizujObrazokMiestnosti();
        });
        hra.registruj(ZmenaHry.KONEC_HRY, () -> aktualizujKonecHry());

        // Aktualizuj všetky zobrazenia
        aktualizujSeznamVychodu();
        aktualizujSeznamItemu();
        aktualizujSeznamBatohu();
        aktualizujObrazokMiestnosti();

        Point2D startPozice = souradniceProstoru.get("VstupnaJaskyna");
        if (startPozice != null) {
            hrac.setLayoutX(startPozice.getX());
            hrac.setLayoutY(startPozice.getY());
        }
    }

    private boolean zobrazovatFightObrazok = false;

    private void zobrazSoubojOkno() {
        zobrazovatFightObrazok = true;

        Image fightImg = new Image(getClass().getResource("Fight.png").toExternalForm());
        obrazokMiestnosti.setImage(fightImg);

        Stage stage = new Stage();
        stage.setTitle("Súboj s Markusom");
        stage.setResizable(false);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #0d1b2a;");

        Label nadpis = new Label("Markus ťa napadol!");
        nadpis.setTextFill(Color.GOLD);
        nadpis.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label priebeh = new Label("Začína sa súboj...");
        priebeh.setTextFill(Color.LIGHTGRAY);
        priebeh.setWrapText(true);

        Button utokBtn = new Button("Útok");
        Button uhniBtn = new Button("Uhni");
        utokBtn.setPrefWidth(100);
        uhniBtn.setPrefWidth(100);

        HBox tlacidla = new HBox(15, utokBtn, uhniBtn);
        tlacidla.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(nadpis, priebeh, tlacidla);

        Scene scene = new Scene(layout, 320, 200);
        stage.setScene(scene);
        stage.show();

        final int[] kola = {0};

        // reakcia na kliknutia
        utokBtn.setOnAction(e -> {
            zpracujPrikaz("utok");
            kola[0]++;
            priebeh.setText("Zaútočil si na Markusa! (" + kola[0] + "/3)");
            skontrolujKoniecSuboja(kola[0], stage, priebeh);
        });

        uhniBtn.setOnAction(e -> {
            zpracujPrikaz("uhni");
            kola[0]++;
            priebeh.setText("Uhýbaš pred útokom! (" + kola[0] + "/3)");
            skontrolujKoniecSuboja(kola[0], stage, priebeh);
        });
    }

    private void skontrolujKoniecSuboja(int kola, Stage stage, Label priebeh) {
        if (kola >= 3 || !hra.getPlan().jeSubojAktivny()) {
            priebeh.setText("Súboj sa skončil!");
            Platform.runLater(() -> {
                stage.close();
                zobrazovatFightObrazok = false;
                hra.getPlan().setMarkusPorazeny(true);
                aktualizujObrazokMiestnosti();
            });
        }
    }
}