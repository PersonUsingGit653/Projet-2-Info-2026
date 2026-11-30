package org.example;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import org.opencv.core.Mat;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Le controlleur dans l'architecture MVC
 * @author S.Georgiev
 *
 */
public class MainControlleur implements Initializable {

    /** La largeur de chaque champ de texte dans chaque matrice. */
    private Integer LargeurChampTexteMatrice = 50;
    /** L'hauteur de chaque champ de texte dans chaque matrice. */
    private Integer HauteurChampTexteMatrice = 30;

    /** La première matrice (celle de gauche). */
    @FXML
    private GridPane Matrice1;

    /** La deuxième matrice (celle du milieu). */
    @FXML
    private GridPane Matrice2;

    /** Le Champ de texte qui détermine le nombre de colonnes dans la matrice 1. Doit peser sur entrée pour effectuer le changement.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#NouvelleValeurColonneMat1(ActionEvent)}
     * <p/>
     * */
    @FXML
    private TextField NombreDeColonnesMat1;

    /** Le Champ de texte qui détermine le nombre de colonnes dans la matrice 2. Doit peser sur entrée pour effectuer le changement.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#NouvelleValeurColonneMat2(ActionEvent)}
     * <p/>
     * */
    @FXML
    private TextField NombreDeColonnesMat2;

    /** Le Champ de texte qui détermine le nombre de rangées dans la matrice 1. Doit peser sur entrée pour effectuer le changement.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#NouvelleValeurRangeeMat1(ActionEvent)}
     * <p/>
     * */
    @FXML
    private TextField NombreDeRangeesMat1;

    /** Le Champ de texte qui détermine le nombre de rangées dans la matrice 2. Doit peser sur entrée pour effectuer le changement.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#NouvelleValeurRangeeMat2(ActionEvent)}
     * <p/>
     * */
    @FXML
    private TextField NombreDeRangeesMat2;

    /** Les choix des opérations. Sois: multiplication, addition ou soustraction. Ces opérations adhères aux règles des matrices. */
    @FXML
    private ChoiceBox<String> OptionsOperations;

    /** Le bouton qui permet de calculer la matrice qui résulte de l'opération sélectionnée.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#ActionCalculer(ActionEvent)}
     * <p/>
     * */
    @FXML
    private Button BoutonCalculer;

    /** Le bouton qui remet tous les champs de textes dans les grilles à zéro. En d'autre mots, efface. Aussi recommence tout.
     * <p>
     * Fait appel à la fonction {@link MainControlleur#ActionEffacer(ActionEvent)}    
     * <p/>
     * */
    @FXML
    private Button BoutonEffacer;

    /** La matrice résultante de l'opération choisis des dexu autres matrices. C'est la matrice la plus à droite.*/
    @FXML
    private GridPane MatriceResultat;

    /**
     * Recherche un enfant de la grille selon son index.
     * @param Grille La grille dans laquelle rechercher l'enfant.
     * @param ColonneSpecifiee La colonne où est recherché l'enfant.
     * @param RangeeSpecifiee La rangée où est recherché l'enfant.
     * @return Si l'enfant est trouvé, le retourne, si il n'est pas trouvé, retourne null.
     */
    private Node GetNodeEnfantDeGrille(GridPane Grille, int ColonneSpecifiee, int RangeeSpecifiee) {
        for (Node CetEnfant: Grille.getChildren()) {
            if ((GridPane.getColumnIndex(CetEnfant) == null ? 0 : GridPane.getColumnIndex(CetEnfant)) == ColonneSpecifiee && (GridPane.getRowIndex(CetEnfant) == null ? 0 : GridPane.getRowIndex(CetEnfant)) == RangeeSpecifiee) {
                return CetEnfant;
            }
        }
        return null;
    }

    /**
     * Fais la multiplication entre deux matrices
     */
    private synchronized void FaireMultiplication() {
        Platform.runLater(() -> {
            MatriceResultat.getChildren().clear();

            for (int IterateurColonnesMat2 = 0; IterateurColonnesMat2 < Matrice2.getColumnCount(); IterateurColonnesMat2++) {
                for (int IterateurRangeesMat1 = 0; IterateurRangeesMat1 < Matrice1.getColumnCount(); IterateurRangeesMat1++) {
                    Integer SommeDeCetteRangee = 0;
                    for (int IterateurColonnesMat1 = 0; IterateurColonnesMat1 < Matrice1.getRowCount(); IterateurColonnesMat1++) {
                        String TextePremiereMatrice = ((TextField) GetNodeEnfantDeGrille(Matrice1, IterateurColonnesMat1, IterateurRangeesMat1)).getText();
                        String TexteDeuxiemeMatrice = ((TextField) GetNodeEnfantDeGrille(Matrice2, IterateurColonnesMat2, IterateurColonnesMat1)).getText();
                        SommeDeCetteRangee = SommeDeCetteRangee + Integer.valueOf(TextePremiereMatrice)*Integer.valueOf(TexteDeuxiemeMatrice);

                    }

                    TextField CeTxt = new TextField(String.valueOf(SommeDeCetteRangee));
                    CeTxt.setPrefWidth(LargeurChampTexteMatrice);
                    CeTxt.setMinWidth(LargeurChampTexteMatrice);
                    CeTxt.setPrefHeight(HauteurChampTexteMatrice);
                    CeTxt.setMinHeight(HauteurChampTexteMatrice);
                    MatriceResultat.add(CeTxt, IterateurColonnesMat2, IterateurRangeesMat1);

                }

            }

            RowConstraints ContraintesDesRangees = new RowConstraints();
            ContraintesDesRangees.setMaxHeight(HauteurChampTexteMatrice);
            ColumnConstraints ContraintesDesColonnes = new ColumnConstraints();
            ContraintesDesColonnes.setMinWidth(LargeurChampTexteMatrice);
            MatriceResultat.getRowConstraints().setAll(ContraintesDesRangees);
            MatriceResultat.getColumnConstraints().setAll(ContraintesDesColonnes);

        });

    }

    /**
     * Fais l'addition entre deux matrices.
     * @param Multiplicateur Une valeur entre -1 et 1. Si elle est -1, c'est une soustraction. Si c'est +1, c'est une addition.
     */
    private synchronized void FaireAddition(Integer Multiplicateur) {
        Platform.runLater(() -> {
            MatriceResultat.getChildren().clear();
            for (int x = 0; x < Matrice1.getColumnCount(); x++) {
                for (int y = 0; y < Matrice1.getRowCount(); y++) {
                    String TextePremiereMatrice = ((TextField) GetNodeEnfantDeGrille(Matrice1, x, y)).getText();
                    String TexteDeuxiemeMatrice = ((TextField) GetNodeEnfantDeGrille(Matrice2, x, y)).getText();

                    TextField CeTxt = new TextField(String.valueOf(Integer.valueOf(TextePremiereMatrice)+Multiplicateur*Integer.valueOf(TexteDeuxiemeMatrice)));
                    CeTxt.setPrefWidth(LargeurChampTexteMatrice);
                    CeTxt.setMinWidth(LargeurChampTexteMatrice);
                    CeTxt.setPrefHeight(HauteurChampTexteMatrice);
                    CeTxt.setMinHeight(HauteurChampTexteMatrice);
                    MatriceResultat.add(CeTxt,x,y);
                }
            }

            RowConstraints ContraintesDesRangees = new RowConstraints();
            ContraintesDesRangees.setMaxHeight(HauteurChampTexteMatrice);
            ColumnConstraints ContraintesDesColonnes = new ColumnConstraints();
            ContraintesDesColonnes.setMinWidth(LargeurChampTexteMatrice);
            MatriceResultat.getRowConstraints().setAll(ContraintesDesRangees);
            MatriceResultat.getColumnConstraints().setAll(ContraintesDesColonnes);

        });

    }

    /**
     * La classe qui appelle les fonctions de calcul selon l'opération choisie par l'utilisateur. Toutes les opérations sont faites
     * dans des fils.
     */
    private class OperationsDansFil implements Runnable {

        private String Operation = "";
        OperationsDansFil (String Operation) {
            this.Operation = Operation;
            new Thread(this).start();
        }
        @Override
        public void run() {
            if (this.Operation.equals("*")) {
                FaireMultiplication();
            }
            if (this.Operation.equals("+")) {
                FaireAddition(1);
            }
            if (this.Operation.equals("-")) {
                FaireAddition(-1);
            }
        }

    }

    /**
     * Change la dimension de la matrice.
     * @param Grille La matrice à changer de dimensions.
     * @param NbrColonnes Le nombre de colonnes souhaitées.
     * @param NbrRangees Le nombre de rangées souhaitées.
     */
    private void ChangerDimensionsGrille(GridPane Grille, int NbrColonnes, int NbrRangees) {

        String[][] ValeurDesCasesAvant = new String[Grille.getColumnCount()][Grille.getRowCount()];
        for (int x = 0; x < Grille.getColumnCount(); x++) {
            for (int y = 0; y < Grille.getRowCount(); y++) {

                ValeurDesCasesAvant[x][y] = ((TextField) GetNodeEnfantDeGrille(Grille, x, y)).getText();


            }
        }

        Grille.getChildren().clear();

        for (int x = 0; x < NbrColonnes; x++) {
            for (int y = 0; y < NbrRangees; y++) {
                try {
                    TextField CeTxt = new TextField(ValeurDesCasesAvant[x][y] );
                    CeTxt.setPrefWidth(LargeurChampTexteMatrice);
                    CeTxt.setMinWidth(LargeurChampTexteMatrice);
                    CeTxt.setPrefHeight(HauteurChampTexteMatrice);
                    CeTxt.setMinHeight(HauteurChampTexteMatrice);
                    Grille.add(CeTxt,x,y);
                } catch (Exception e){
                    TextField CeTxt = new TextField("0");
                    CeTxt.setPrefWidth(LargeurChampTexteMatrice);
                    CeTxt.setMinWidth(LargeurChampTexteMatrice);
                    CeTxt.setPrefHeight(HauteurChampTexteMatrice);
                    CeTxt.setMinHeight(HauteurChampTexteMatrice);
                    Grille.add(CeTxt,x,y);
                }

            }
        }

        RowConstraints ContraintesDesRangees = new RowConstraints();
        ContraintesDesRangees.setMaxHeight(HauteurChampTexteMatrice);
        ColumnConstraints ContraintesDesColonnes = new ColumnConstraints();
        ContraintesDesColonnes.setMinWidth(LargeurChampTexteMatrice);
        Grille.getRowConstraints().setAll(ContraintesDesRangees);
        Grille.getColumnConstraints().setAll(ContraintesDesColonnes);
    }

    /**
     * Initialize toutes les composantes
     * @param location
     * The location used to resolve relative paths for the root object, or
     * {@code null} if the location is not known.
     *
     * @param resources
     * The resources used to localize the root object, or {@code null} if
     * the root object was not localized.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ObservableList<String> ListeOperations = FXCollections.observableArrayList("+", "-", "*");
        OptionsOperations.setItems(ListeOperations);
        System.out.println(Matrice1.getChildren().get(0));
        ChangerDimensionsGrille(Matrice1,2, 2);
        ChangerDimensionsGrille(Matrice2, 2, 2);
        OperationsDansFil CetteOperation = new OperationsDansFil("*");
        OptionsOperations.setValue("*");
    }

    /**
     * Donne une nouvelle dimension de colonne à la matrice 1 quand le Champ de texte {@link MainControlleur#NombreDeColonnesMat1} reçoit une nouvelle valeur.
     * Accepte seulement les nombres entre 1 et MAX_INT.
     * @param e Cette action contient la nouvelle valeur de la colonne souhaitée
     */
    @FXML
    void NouvelleValeurColonneMat1(ActionEvent e) {

        try {
            Integer NouveauNombreColonnes = Integer.parseInt(((TextField) e.getTarget()).getText());
            ChangerDimensionsGrille(Matrice1, NouveauNombreColonnes > 0 ? NouveauNombreColonnes : 1, Matrice1.getRowCount());
        } catch (Exception except) {
        }
    }

    /**
     * Donne une nouvelle dimension de rangée à la matrice 1 quand le Champ de texte {@link MainControlleur#NombreDeRangeesMat1} reçoit une nouvelle valeur.
     * Accepte seulement les nombres entre 1 et MAX_INT.
     * @param e Cette action contient la nouvelle valeur de la rangée souhaitée
     */
    @FXML
    void NouvelleValeurRangeeMat1(ActionEvent e) {

        try {
            Integer NouveauNombreRangees = Integer.parseInt(((TextField) e.getTarget()).getText());
            ChangerDimensionsGrille(Matrice1, Matrice1.getColumnCount(), NouveauNombreRangees > 0 ? NouveauNombreRangees : 1);
        } catch (Exception except) {
        }
    }

    /**
     * Donne une nouvelle dimension de colonne à la matrice 2 quand le Champ de texte {@link MainControlleur#NombreDeColonnesMat2} reçoit une nouvelle valeur.
     * Accepte seulement les nombres entre 1 et MAX_INT.
     * @param e Cette action contient la nouvelle valeur de la colonne souhaitée
     */
    @FXML
    void NouvelleValeurColonneMat2(ActionEvent e) {
        try {
            Integer NouveauNombreColonnes = Integer.parseInt(((TextField) e.getTarget()).getText());
            ChangerDimensionsGrille(Matrice2, NouveauNombreColonnes > 0 ? NouveauNombreColonnes : 1, Matrice2.getRowCount());
        } catch (Exception except) {
        }
    }

    /**
     * Donne une nouvelle dimension de rangée à la matrice 2 quand le Champ de texte {@link MainControlleur#NombreDeRangeesMat2} reçoit une nouvelle valeur.
     * Accepte seulement les nombres entre 1 et MAX_INT.
     * @param e Cette action contient la nouvelle valeur de la rangée souhaitée
     */
    @FXML
    void NouvelleValeurRangeeMat2(ActionEvent e) {

        try {
            Integer NouveauNombreRangees = Integer.parseInt(((TextField) e.getTarget()).getText());
            ChangerDimensionsGrille(Matrice2, Matrice2.getColumnCount(), NouveauNombreRangees > 0 ? NouveauNombreRangees : 1);
        } catch (Exception except) {
        }
    }

    /**
     * Calcul l'opération entre les deux matrices quand {@link MainControlleur#BoutonCalculer} est pesé
     * @param e L'information sur l'action du bouton
     */
    @FXML
    void ActionCalculer(ActionEvent e) {


        boolean CalculValide = false;
        System.out.println(OptionsOperations.getValue());

        if (Matrice1.getColumnCount() == Matrice2.getRowCount()) {
            if (OptionsOperations.getValue().equals("*")) {
                OperationsDansFil CetteOperation = new OperationsDansFil("*");
                CalculValide = true;
            }
        }

        if (Matrice2.getRowCount() == Matrice1.getRowCount() && Matrice2.getColumnCount() == Matrice1.getColumnCount()) {

            if (OptionsOperations.getValue().equals("+")) {
                OperationsDansFil CetteOperation = new OperationsDansFil("+");
                CalculValide = true;
            } else if (OptionsOperations.getValue().equals("-")) {
                OperationsDansFil CetteOperation = new OperationsDansFil("-");
                CalculValide = true;
            }
        }

        if (!CalculValide && OptionsOperations.getValue().equals("*")) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Opération impossible!");
            alert.setContentText("Les colonnes de la matrice 1 et les rangées de la matrice 2 ne sont pas égales pour la multiplication");
            alert.setTitle("Uh oh!");
            alert.showAndWait();
        }
        if (!CalculValide && (OptionsOperations.getValue().equals("-") || OptionsOperations.getValue().equals("+"))) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Opération impossible!");
            alert.setContentText("Les deux matrices ne sont pas de la même dimension pour l" + (OptionsOperations.getValue().equals("-") ? "a soustraction" : OptionsOperations.getValue().equals("+") ? "' addition" : ""));
            alert.setTitle("Uh oh!");
            alert.showAndWait();
        }
    }

    /**
     * Efface tous les champs de texte contenus dans les grilles et recommence les matrices quand {@link MainControlleur#BoutonEffacer} est pesé.
     * @param e L'information sur l'action du bouton
     */
    @FXML
    void ActionEffacer(ActionEvent e) {

        ChangerDimensionsGrille(Matrice1,2,2);
        for (int x = 0; x < Matrice1.getColumnCount(); x++) {
            for (int y = 0; y < Matrice1.getRowCount(); y++) {
                ((TextField) GetNodeEnfantDeGrille(Matrice1, x, y)).setText("0");
            }
        }

        ChangerDimensionsGrille(Matrice2,2,2);
        for (int x = 0; x < Matrice2.getColumnCount(); x++) {
            for (int y = 0; y < Matrice2.getRowCount(); y++) {
                ((TextField) GetNodeEnfantDeGrille(Matrice2, x, y)).setText("0");
            }
        }

        ChangerDimensionsGrille(MatriceResultat,2,2);
        for (int x = 0; x < MatriceResultat.getColumnCount(); x++) {
            for (int y = 0; y < MatriceResultat.getRowCount(); y++) {
                ((TextField) GetNodeEnfantDeGrille(MatriceResultat, x, y)).setText("0");
            }
        }

    }


}

