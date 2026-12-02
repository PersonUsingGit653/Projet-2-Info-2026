package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


import javax.xml.stream.events.Comment;
import java.awt.*;
import java.beans.EventHandler;
import java.io.*;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * La classe qui est la vue dans l'architechture MVC
 * @author Samuel
 */
public class JeuRush extends Application {

    /** La liste qui contient toutes les scènes qui sont à lire comme un HashMap. La clé est le nom de la scène et la valeur est la scène*/
    private static HashMap<String,Scene> ListeScenes = new HashMap<String,Scene>();
    /** Le stage qui est courrament utilisé*/
    private static Stage StageCourrant = new Stage();
    /** Le HashMap qui contient toutes les configurations de véhicules qui sont à lire. La clé est le nom de la configuration et la valeur est le contenu de la configuration comme texte*/
    private static HashMap<String, ArrayList<String>> ConfigurationsDisponibles = new HashMap<String, ArrayList<String>>();
    /** Le nom de la configuration qui est courrament utilisée*/
    private static String ConfigurationCourrante = "";

    /**
     * Utilisée pour rechercher des images à partir de seulement une partie de leur nom.
     */
    private static class HashImagesReherchable extends HashMap<String, ImageView> {

        /**
         * Recherche les images qui contiennent le texte spécifié dans leur nom
         * @param PartiesARechercher la partie du texte que le nom de l'image doit contenir
         * @return La liste des images qui contiennent la partie du texte qui est à rechercher
         */
        private ArrayList<ImageView> GetListeImagesDeParties(final String[] PartiesARechercher) {

            ArrayList<ImageView> ListeImages = new ArrayList<ImageView>();

            for (String NomCetteImage : this.keySet()) {
                boolean Valide = true;
                for (String CettePartie : PartiesARechercher) {
                    if (!NomCetteImage.contains(CettePartie)) {
                        Valide = false;
                    }
                }
                if (Valide) {
                    ListeImages.add(this.get(NomCetteImage));
                }

            }
            return ListeImages;
        }

    }

    /** Le conteneur des images chargées sous forme de HashMap avec la disponibilité de rechercher par parties. La clé est le nom de l'image et la valeur est l'image elle-même */
    private static HashImagesReherchable ImagesDisponibles = new HashImagesReherchable();

    /**
     *
     * @param primaryStage the primary stage for this application, onto which
     * the application scene can be set.
     * Applications may create other stages, if needed, but they will not be
     * primary stages.
     * @throws Exception
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        ListeScenes = ChargerFXML();
        ConfigurationsDisponibles = ChargerConfigurations();
        ImagesDisponibles = ChargerImages();

        Scene CetteScene = ListeScenes.get("MenuDepart");
        StageCourrant.setScene(CetteScene);
        StageCourrant.setTitle("Heure de pointe");
        StageCourrant.getIcons().add(new Image("/images/icone.png"));
        StageCourrant.show();




    };

    /**
     * Charge tous les fichiers FXML trouvés dans le dossier resources. Ne parcours pas les sous-dossiers
     * @return HashMap<String,Scene> Le String est le nom du fichier FXML sans son extension
     * @throws IOException
     */
    public HashMap<String,Scene> ChargerFXML() throws IOException {

        File Fichier = new File("src\\main\\resources");

        File[] ListeDeFichiers = Fichier.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.getName().endsWith(".fxml");
            }
        });

        HashMap<String,Scene> FichiersCharges = new HashMap<String,Scene>();
        for (int i = 0; i < ListeDeFichiers.length; i++) {
            Scene CetteScene = new Scene(FXMLLoader.load(getClass().getResource("/" + ListeDeFichiers[i].getName())));
            FichiersCharges.put(ListeDeFichiers[i].getName().replace(".fxml", ""), CetteScene);

        }

        return FichiersCharges;
    }

    /**
     * Charge toutes les configurations dans un HashMap
     * @return HashMap<String, ArrayList<String>> Les configurations chargées dans un HashMap
     */
    public HashMap<String, ArrayList<String>> ChargerConfigurations() {
        File Fichier = new File("src\\main\\resources\\donnees");

        File[] ListeDeFichiers = Fichier.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.getName().endsWith(".txt");
            }
        });

        HashMap<String, ArrayList<String>> FichiersCharges = new HashMap<String,ArrayList<String>>();
        for (int i = 0; i < ListeDeFichiers.length; i++) {
            ArrayList<String> ContenuCeFichier = new ArrayList<String>();
            try {
                BufferedReader br = new BufferedReader(new FileReader(ListeDeFichiers[i].getAbsolutePath()));
                String ligne;
                while ((ligne = br.readLine()) != null) {
                    ContenuCeFichier.add(ligne);
                }
                FichiersCharges.put(ListeDeFichiers[i].getName().replace(".txt", ""), ContenuCeFichier);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }


        return FichiersCharges;
    }

    /**
     * Charge toutes les images dans un HashMap
     * @return HashMap<String, ImageView> Le String est le nom sans extension du fichier lui-même
     */
    public HashImagesReherchable ChargerImages() throws MalformedURLException {
        File Fichier = new File("src\\main\\resources\\images");

        File[] ListeDeFichiers = Fichier.listFiles(new FileFilter() {
            @Override
            public boolean accept(File pathname) {
                return pathname.getName().endsWith(".gif");
            }
        });

        HashImagesReherchable FichiersCharges = new HashImagesReherchable();

        for (int i = 0; i < ListeDeFichiers.length; i++) {
            ImageView CeImageView = new ImageView(new Image(ListeDeFichiers[i].toURI().toURL().toExternalForm()));
            CeImageView.setFocusTraversable(true);
            if (ListeDeFichiers[i].getName().contains("auto")) {
                if (ListeDeFichiers[i].getName().contains("H")) {
                    CeImageView.setFitWidth(80);
                    CeImageView.setFitHeight(40);
                } else if (ListeDeFichiers[i].getName().contains("V")) {
                    CeImageView.setFitWidth(40);
                    CeImageView.setFitHeight(80);
                    CeImageView.setTranslateY(20);
                }

            } else if (ListeDeFichiers[i].getName().contains("camion")) {
                if (ListeDeFichiers[i].getName().contains("H")) {
                    CeImageView.setFitWidth(120);
                    CeImageView.setFitHeight(40);
                } else if (ListeDeFichiers[i].getName().contains("V")) {
                    CeImageView.setFitWidth(40);
                    CeImageView.setFitHeight(120);
                    CeImageView.setTranslateY(40);
                }
            }





            FichiersCharges.put(ListeDeFichiers[i].getName().replace(".gif",""),CeImageView);

        }

        return FichiersCharges;
    }



    /**
     * Crée une nouvelle configuration selon le fichier texte donné. Suis un ensemble de régles intégrées dans la fonction
     * <p>
     *  Contient aussi le code de détection et résolution de collisions, comme dans {@link JeuControlleur#GrillePesee(MouseEvent)}.
     *  Mais cette fois-ci, c'est avec une touche du clavier que le véhicule bouge au lieu de la position de la pesée de la souris.
     * </p>
     *
     * @param SceneDeConfiguration La scene de la configuration sur laquelle vas être ajouté les spéficiations du fichier texte
     * @param NomDeConfiguration Le fichier texte doit être conforme au code requis.
     * @return Parent La configuration chargée
     */
    public static Scene CreerNouvelleConfigurationJeu(Scene SceneDeConfiguration, String NomDeConfiguration) {

        HBox NouvelleSceneConfiguree = (HBox) SceneDeConfiguration.getRoot();

        StackPane ParentDeGrille = (StackPane) NouvelleSceneConfiguree.getChildren().get(1);

        GridPane GrilleDePlaces = (GridPane) ParentDeGrille.getChildren().get(1);
        GrilleDePlaces.getChildren().clear();

        ArrayList<String> InfoDeConfiguration = ConfigurationsDisponibles.get(NomDeConfiguration);

        VBox ParentDeCompteurVBox = (VBox) NouvelleSceneConfiguree.getChildren().get(0);
        VBox ParentDeCompteur= (VBox) ParentDeCompteurVBox.getChildren().get(1);
        Label LblCompteur = (Label) ParentDeCompteur.getChildren().get(0);
        LblCompteur.setText("0");
        Label LblMinuteur = (Label) ParentDeCompteurVBox.getChildren().get(0);



        //Exemple de ligne vert,2,0,0,V
        for (String CetteLigne : InfoDeConfiguration) {
            String[] InfoDivisee = CetteLigne.replaceAll("\\s", "").split(",");
            //ImageView CeVehicule = ImagesDisponibles.GetListeImagesDeParties(new String[]{InfoDivisee[0],InfoDivisee[4], (Integer.valueOf(InfoDivisee[1]) == 2) ? "auto" : "camion"}).get(0);
            ImageView CeVehicule = ImagesDisponibles.get(((Integer.valueOf(InfoDivisee[1]) == 2) ? "auto" : "camion") + "_" + InfoDivisee[4] + "_" + InfoDivisee[0]);
            ImageView CopieCeVehicule = new ImageView(CeVehicule.getImage());
            CopieCeVehicule.setFitWidth(CeVehicule.getFitWidth());
            CopieCeVehicule.setFitHeight(CeVehicule.getFitHeight());
            CopieCeVehicule.setTranslateY(CeVehicule.getTranslateY());
            CopieCeVehicule.setTranslateX(CeVehicule.getTranslateX());
            CopieCeVehicule.setFocusTraversable(true);

            GrilleDePlaces.add(CopieCeVehicule, Integer.valueOf(InfoDivisee[2]), Integer.valueOf(InfoDivisee[3]));

            CopieCeVehicule.focusedProperty().addListener((observable, VieilleValeur, NouvelleValeur) -> {
                if (NouvelleValeur) {
                    CopieCeVehicule.setStyle("-fx-effect: dropshadow(gaussian, red, 15, 0.5, 0, 0);");
                } else {
                    CopieCeVehicule.setStyle(null);
                }
            });

            CopieCeVehicule.setOnMouseClicked(e -> {
                CopieCeVehicule.requestFocus();
            });



                CopieCeVehicule.setOnKeyPressed(e -> {
                    GridPane CeParent=  (GridPane) CopieCeVehicule.getParent();
                    int[] CoordonneesDeVehicule = new int[]{GridPane.getColumnIndex(CopieCeVehicule), GridPane.getRowIndex(CopieCeVehicule)};
                    CeParent.getOnMousePressed();
                    int LongueurCeVehicule = ((ImageView) CopieCeVehicule).getImage().getUrl().contains("auto_") ? 2 : 3;
                    int[] IterateurCeVehicule = new int[]{((ImageView) CopieCeVehicule).getImage().getUrl().contains("_H_") ? 1 : 0, ((ImageView) CopieCeVehicule).getImage().getUrl().contains("_V_") ? 1 : 0};
                    /**
                     * Iterateur multiplie, car si horizontal, partie verticale = 0 et vice-versa. Donc le seul mouvement autorisé est celui dont est définit par son orientation
                     */
                    int[] CoordonneesFinalesSouhaiteesDeVehicule = new int[]{CoordonneesDeVehicule[0] + Directions.GetDir(e.getCode().toString().replaceAll(" ", "").toUpperCase())[0]*IterateurCeVehicule[0], CoordonneesDeVehicule[1] + Directions.GetDir(e.getCode().toString().replaceAll(" ", "").toUpperCase())[1]*IterateurCeVehicule[1]};


                    int[] CoordonneesFinalesDeVehicule = new int[]{Integer.MAX_VALUE,Integer.MAX_VALUE};

                    /**Vérifie quelle direction le véhicule a bougé, il y a 4 options:
                     *Horizontalement, donc 2 options:
                     * Vers la gauche, qui est négatif. Comme les véhicules horizontaux sont définis par leur côté gauche, Aucun ajout de leur longeur -1. -1, car inclus case de départ
                     * Vers la droite, qui est positif. À cause de leur définition, il faut y ajouter la longueur comme trajet effectué.
                     *Verticalement, donc 2 options:
                     * Vers le haut, qui est négatif. Comme les véhicules verticaux sont définis par leur côté haut, Aucun ajout de leur longeur.
                     * Vers le bas, qui est positif. À cause de leur définition, il faut y ajouter la longueur comme trajet effectué.
                     *
                     * */
                    //int LongueurEtDirectionTrajectoireDeCeVehicule = (Math.abs(CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0]) > Math.abs(CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1]) ? CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] < 0 ? CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] : CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] + LongueurCeVehicule - 1 : CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] < 0 ? CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] : CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] + LongueurCeVehicule - 1);
                    /**
                     * La Longueur et direction du mouvement du véhicule souhaitée. Mesure seulement la longueur dans l'axe possible (soit en X, soit en Y)
                     */
                    int LongueurEtDirectionTrajectoireDeCeVehicule = (IterateurCeVehicule[0] > 0 ? CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] > 0 ? CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] + LongueurCeVehicule : CoordonneesFinalesSouhaiteesDeVehicule[0]-CoordonneesDeVehicule[0] : CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] > 0 ? CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] + LongueurCeVehicule : CoordonneesFinalesSouhaiteesDeVehicule[1]-CoordonneesDeVehicule[1] );

                    /**
                     * Donne signe à itérateur
                     */
                    IterateurCeVehicule[0] = IterateurCeVehicule[0]*LongueurEtDirectionTrajectoireDeCeVehicule/Math.abs(LongueurEtDirectionTrajectoireDeCeVehicule);
                    IterateurCeVehicule[1] = IterateurCeVehicule[1]*LongueurEtDirectionTrajectoireDeCeVehicule/Math.abs(LongueurEtDirectionTrajectoireDeCeVehicule);
                    System.out.println("Nom du véhicule: " + CopieCeVehicule.getImage().getUrl().split("/")[CopieCeVehicule.getImage().getUrl().split("/").length-1] + " IterateurX: " + IterateurCeVehicule[0] + " ITERATEUR Y: " + IterateurCeVehicule[1] + " LONGUEUR DU TRAJET : " + LongueurEtDirectionTrajectoireDeCeVehicule + " SOUHAITE X: " + CoordonneesFinalesSouhaiteesDeVehicule[0] + " SOUHAITE Y: " + CoordonneesFinalesSouhaiteesDeVehicule[1]);

                    int j = 1;
                    boolean Collision = false;
                    while (j <= Math.abs(LongueurEtDirectionTrajectoireDeCeVehicule) && !Collision) {
                        Integer AutreVehiculeIterateur = 0;

                        while (AutreVehiculeIterateur < CeParent.getChildren().size() && !Collision ) {

                            if (!CeParent.getChildren().get(AutreVehiculeIterateur).equals(CopieCeVehicule)) {
                                int[] CoordonneesAutreVehicule = new int[]{GridPane.getColumnIndex(CeParent.getChildren().get(AutreVehiculeIterateur)), GridPane.getRowIndex(CeParent.getChildren().get(AutreVehiculeIterateur))};
                                int LongueurAutreVehicule = ((ImageView) CeParent.getChildren().get(AutreVehiculeIterateur)).getImage().getUrl().contains("auto_") ? 2 : 3;
                                int[] IterateurLongueurAutreVehicule = new int[]{((ImageView) CeParent.getChildren().get(AutreVehiculeIterateur)).getImage().getUrl().contains("_H_") ? 1 : 0, ((ImageView) CeParent.getChildren().get(AutreVehiculeIterateur)).getImage().getUrl().contains("_V_") ? 1 : 0};

                                int i = 0;
                                while (!Collision && i < LongueurAutreVehicule) {

                                    if (((ImageView) CeParent.getChildren().get(AutreVehiculeIterateur)).getImage().getUrl().split("/")[((ImageView) CeParent.getChildren().get(AutreVehiculeIterateur)).getImage().getUrl().split("/").length-1].contains("auto_H_bleu")) {
                                        System.out.println("X CHECK : " + (CoordonneesAutreVehicule[0] + i*IterateurLongueurAutreVehicule[0] == CoordonneesDeVehicule[0] + j*IterateurCeVehicule[0]) + " Y CHECK : " + (CoordonneesAutreVehicule[1] + i*IterateurLongueurAutreVehicule[1] == CoordonneesDeVehicule[1] + j*IterateurCeVehicule[1]));
                                        System.out.println("FULL CHECK: " + ((CoordonneesAutreVehicule[0] + i*IterateurLongueurAutreVehicule[0] == CoordonneesDeVehicule[0] + j*IterateurCeVehicule[0]) && (CoordonneesAutreVehicule[1] + i*IterateurLongueurAutreVehicule[1] == CoordonneesDeVehicule[1] + j*IterateurCeVehicule[1])));
                                    }
                                    if (CoordonneesAutreVehicule[0] + i*IterateurLongueurAutreVehicule[0] == CoordonneesDeVehicule[0] + j*IterateurCeVehicule[0] && CoordonneesAutreVehicule[1] + i*IterateurLongueurAutreVehicule[1] == CoordonneesDeVehicule[1] + j*IterateurCeVehicule[1]) {
                                        Collision = true;
                                        CoordonneesFinalesDeVehicule[0] = CoordonneesDeVehicule[0] + (j-(LongueurEtDirectionTrajectoireDeCeVehicule<0 ? 1:LongueurCeVehicule)) * IterateurCeVehicule[0];
                                        CoordonneesFinalesDeVehicule[1] = CoordonneesDeVehicule[1] + (j-(LongueurEtDirectionTrajectoireDeCeVehicule<0 ? 1:LongueurCeVehicule)) * IterateurCeVehicule[1];
                                    }
                                    i = i + 1;
                                }
                            }

                            AutreVehiculeIterateur = AutreVehiculeIterateur + 1;

                        }

                        j = j + 1;
                    }


                    j = 1;
                    while (j <= Math.abs(LongueurEtDirectionTrajectoireDeCeVehicule) && CoordonneesFinalesDeVehicule[0] == Integer.MAX_VALUE && CoordonneesFinalesDeVehicule[1] == Integer.MAX_VALUE) {

                        if (CoordonneesDeVehicule[0] + j * IterateurCeVehicule[0] < 0 || CoordonneesDeVehicule[0] + j * IterateurCeVehicule[0] > CeParent.getColumnCount()-1) {
                            CoordonneesFinalesDeVehicule[0] = CoordonneesDeVehicule[0] + (j-(LongueurEtDirectionTrajectoireDeCeVehicule<0 ? 0:LongueurCeVehicule-1)) * IterateurCeVehicule[0] - IterateurCeVehicule[0];
                            CoordonneesFinalesDeVehicule[1] = CoordonneesDeVehicule[1];
                            System.out.println("EN X : COORDONEES COURRATNES " + CoordonneesDeVehicule[0] + " ITERARTEUR " + IterateurCeVehicule[0] + " COORD FINALES " + CoordonneesFinalesDeVehicule[0]);
                        }

                        if (CoordonneesDeVehicule[1] + j * IterateurCeVehicule[1] < 0 || CoordonneesDeVehicule[1] + j * IterateurCeVehicule[1] > CeParent.getRowCount()-1) {
                            CoordonneesFinalesDeVehicule[1] = CoordonneesDeVehicule[1] + (j-(LongueurEtDirectionTrajectoireDeCeVehicule<0 ? 0:LongueurCeVehicule-1)) * IterateurCeVehicule[1] - IterateurCeVehicule[1];
                            CoordonneesFinalesDeVehicule[0] = CoordonneesDeVehicule[0];
                            System.out.println("EN Y : COORDONEES COURRATNES " + CoordonneesDeVehicule[1] + " ITERARTEUR " + IterateurCeVehicule[1] + " COORD FINALES " + CoordonneesFinalesDeVehicule[1]);
                        }

                        j++;
                    }
                    System.out.println("COORDFINX : " + CoordonneesFinalesDeVehicule[0] + " COORDFINY : " + CoordonneesFinalesDeVehicule[1]);
                    boolean UtiliserCoordSouhaitees = false;
                    if (CoordonneesFinalesDeVehicule[0] == Integer.MAX_VALUE || CoordonneesFinalesDeVehicule[1] == Integer.MAX_VALUE) {
                        System.out.println("COORD SOUHAITTEES" + CoordonneesFinalesSouhaiteesDeVehicule[0] + " " + CoordonneesFinalesSouhaiteesDeVehicule[1]);
                        CeParent.getChildren().remove(CopieCeVehicule);
                        CeParent.add(CopieCeVehicule, IterateurCeVehicule[0] != 0 ? CoordonneesFinalesSouhaiteesDeVehicule[0] : CoordonneesDeVehicule[0], IterateurCeVehicule[1] != 0 ? CoordonneesFinalesSouhaiteesDeVehicule[1] : CoordonneesDeVehicule[1]);
                        UtiliserCoordSouhaitees =  true;

                    } else {
                        System.out.println("COORD FIN" + CoordonneesFinalesDeVehicule[0] + " " + CoordonneesFinalesDeVehicule[1]);
                        CeParent.getChildren().remove(CopieCeVehicule);
                        CeParent.add(CopieCeVehicule, CoordonneesFinalesDeVehicule[0], CoordonneesFinalesDeVehicule[1]);

                    }

                    if (CoordonneesDeVehicule[0] - GridPane.getColumnIndex(CopieCeVehicule) != 0 || CoordonneesDeVehicule[1] - GridPane.getRowIndex(CopieCeVehicule) != 0) {
                        LblCompteur.setText(String.valueOf(Integer.parseInt(LblCompteur.getText()) + 1));
                    }



                    if (CopieCeVehicule.getImage().getUrl().contains("auto_H_rouge")) {
                        if (UtiliserCoordSouhaitees) {
                            CoordonneesFinalesDeVehicule = CoordonneesFinalesSouhaiteesDeVehicule;
                        }
                        System.out.println("ROUGEX: " + CoordonneesFinalesDeVehicule[0] + " ROUGEY: " + CoordonneesFinalesDeVehicule[1] + " CASE GAGNATNE: " + "X:" + (CeParent.getColumnCount()-1) + " Y : " +(int) Math.ceil((double) CeParent.getRowCount()-1)/2);
                        if (CoordonneesFinalesDeVehicule[0] == CeParent.getColumnCount()-2 && CoordonneesFinalesDeVehicule[1] == (int) Math.ceil((double) CeParent.getRowCount()-1)/2) {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setHeaderText("Message de félicitations");
                            alert.setContentText("Vous avez gagné!");
                            alert.setTitle("Bravo!");

                            alert.showAndWait();

                        }
                    }



                });


        }


        class Horloge implements Runnable {
            private SimpleIntegerProperty TempsDepuisOuverture;

            Horloge() {
                TempsDepuisOuverture = new SimpleIntegerProperty();
            }
            @Override
            public void run() {
                boolean Arreter = false;
                while (!Arreter) {

                    Iterator<Thread> Iterateur = Thread.getAllStackTraces().keySet().iterator();
                    while (Iterateur.hasNext()) {
                        Thread CeThread = Iterateur.next();
                        System.out.println(CeThread.getName());

                        Matcher match1 = Pattern.compile("\\d+").matcher(CeThread.getName().replaceAll("-",""));
                        try {
                            match1.find();
                        } catch (IllegalStateException ISE) {
                            continue;
                        }

                        Matcher match0 = Pattern.compile("\\d+").matcher(Thread.currentThread().getName().replaceAll("-",""));
                        try {
                            match0.find();
                            if (Integer.valueOf(match0.group()) < Integer.valueOf(match1.group()) && CeThread.getName().contains("Thread-")) {
                                Arreter = true;
                            }
                        } catch (IllegalStateException ISE) {

                        }

                    }

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {

                    }
                    Platform.runLater(() -> {
                        TempsDepuisOuverture.set(TempsDepuisOuverture.getValue()+1);
                        System.out.println(TempsDepuisOuverture);
                    });
                }

            }


        }

        Horloge CetteInstanceHorloge = new Horloge();
        Thread th1 = new Thread(CetteInstanceHorloge);
        LblMinuteur.textProperty().bind(CetteInstanceHorloge.TempsDepuisOuverture.asString());
        th1.start();


        return SceneDeConfiguration;

    }


    /**
     * Lance un des jeux selon la case pesée
     * @param NomDeScene Le nom de la scène qui vas remplacer la scène courrante
     * @param NomDeConfiguration Le nom de la configuration qui est la courrante
     */
    public static void LancerJeu (String NomDeScene, String NomDeConfiguration) {
        if (!NomDeConfiguration.equals("")) {
            ConfigurationCourrante = NomDeConfiguration;
        }
        JeuRush.StageCourrant.setScene(CreerNouvelleConfigurationJeu(JeuRush.ListeScenes.get(NomDeScene), ConfigurationCourrante));
        StageCourrant.setResizable(false);

    }

    /**
     * Change la scène courrante à la scène du menu principal
     */
    public static void RetourAuMenu() {
        JeuRush.StageCourrant.setScene(JeuRush.ListeScenes.get("MenuDepart"));
        StageCourrant.setResizable(true);
    }

    /**
     * Retourne le stage courrant qui est utilisé
     * @return Le stage qui est courrament utilisé
     */
    public static Stage GetStageCourrant() {
        return StageCourrant;
    }



}
