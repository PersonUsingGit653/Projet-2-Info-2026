package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import javax.swing.*;
import java.net.URL;
import java.time.LocalTime;
import java.util.Map;

/**
 * La classe qui est le controlleur dans l'architecture MVC. Celui-ci est le controlleur pour le jeu.
 * @author Samuel
 */
public class JeuControlleur {

    /** Le libellé minuteur qui compte le temps passé au jeu en secondes */
    @FXML
    private Label LblMinuteur;
    /** Le libellé compteur qui compte le nombre d'actions de mouvement effectuées. <p>
     * Par exemple, une touche du clavier ou une pesée de souris qui fait bouger un véhicule compte comme une action.
     * </p> */
    @FXML
    private Label LblCompteur;

    /** Le bouton de réinitialisation du jeu. Tous les véhicules et libellés retournent à leur état initial */
    @FXML
    private Button BoutRein;

    /** Le bouton de retour vers le menu principal */
    @FXML
    private Button BoutRetour;

    /** La grille qui contient toutes les voitures */
    @FXML
    private GridPane GrilleJeu;

    /**
     * L'action du bouton de réinitialisation. Arrête le fils de l'horloge, retourne les compteurs à zéro et recharge la confguration.
     * @param actionEvent Quand le bouton est pesé
     */
    @FXML
    public void ActionRein(ActionEvent actionEvent) {

        JeuRush.LancerJeu("MenuJeu","");
        LblCompteur.setText("0");
        class Horloge implements Runnable {
            SimpleIntegerProperty TempsDepuisOuverture;
            Horloge() {
                TempsDepuisOuverture = new SimpleIntegerProperty();
            }
            @Override
            public void run() {
                while (true) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {

                    }
                    Platform.runLater(() -> {
                        TempsDepuisOuverture.set(TempsDepuisOuverture.getValue()+1);
                    });
                }

            }

        }
        Thread.getAllStackTraces().clear();
        Horloge CetteInstanceHorloge = new Horloge();
        Thread th1 = new Thread(CetteInstanceHorloge);
        LblMinuteur.textProperty().bind(CetteInstanceHorloge.TempsDepuisOuverture.asString());
        th1.start();


    }

    /**
     * L'action du bouton de retour. Appelle simplement la méthode {@link JeuRush#RetourAuMenu()} du JeuRush.
     * @param actionEvent Quand le bouton est pesé
     */
    @FXML
    public void ActionRetour(ActionEvent actionEvent) {

        JeuRush.RetourAuMenu();

    }


    /** Le mouvement, la détection de collision et la résolution de collision d'un véhicule dans {@link JeuControlleur#GrilleJeu}
     * <p>
     * C'est exactement le même code contenu dans {@link JeuRush#CreerNouvelleConfigurationJeu(Scene, String)} dans le code d'un véhicule.
     * Mais cette fois-ci, c'est la position de la pesée de la souris au lieu d'une touche du clavier.
     * </p>
     * */
    @FXML
    public void GrillePesee(MouseEvent e) {
        int[] CoordonneesDeCellulePesee = new int[]{-1,-1};

        for (int x = 0; x < GrilleJeu.getColumnCount(); x++) {
            for (int y = 0; y < GrilleJeu.getRowCount(); y++) {
                if (CoordonneesDeCellulePesee[0] != -1 && CoordonneesDeCellulePesee[1] != -1) {
                    continue;
                }
                if (e.getX() > GrilleJeu.getCellBounds(x,y).getMinX() && e.getX() < GrilleJeu.getCellBounds(x,y).getMaxX() && e.getY() > GrilleJeu.getCellBounds(x,y).getMinY() && e.getY() < GrilleJeu.getCellBounds(x,y).getMaxY()) {
                    CoordonneesDeCellulePesee[0] = x;
                    CoordonneesDeCellulePesee[1] = y;
                }
            }
        }

        if (JeuRush.GetStageCourrant().getScene().getFocusOwner() instanceof ImageView) {
            ImageView CopieCeVehicule = (ImageView) JeuRush.GetStageCourrant().getScene().getFocusOwner();
            GridPane CeParent = GrilleJeu;
            int[] CoordonneesDeVehicule = new int[]{GridPane.getColumnIndex(CopieCeVehicule), GridPane.getRowIndex(CopieCeVehicule)};

            int LongueurCeVehicule = ((ImageView) CopieCeVehicule).getImage().getUrl().contains("auto_") ? 2 : 3;
            int[] IterateurCeVehicule = new int[]{((ImageView) CopieCeVehicule).getImage().getUrl().contains("_H_") ? 1 : 0, ((ImageView) CopieCeVehicule).getImage().getUrl().contains("_V_") ? 1 : 0};
            /**
             * Iterateur multiplie, car si horizontal, partie verticale = 0 et vice-versa. Donc le seul mouvement autorisé est celui dont est définit par son orientation
             */
            int[] CoordonneesFinalesSouhaiteesDeVehicule = new int[]{CoordonneesDeCellulePesee[0] != -1 ? CoordonneesDeCellulePesee[0] : CoordonneesDeVehicule[0] , CoordonneesDeCellulePesee[1] != -1 ? CoordonneesDeCellulePesee[1] : CoordonneesDeVehicule[1]};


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

        }
    }





}
