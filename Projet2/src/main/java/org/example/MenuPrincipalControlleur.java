package org.example;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

/**
 * La classe qui est le controlleur dans l'architecture MVC. Celui-ci est le controlleur pour le menu principal.
 * @author Samuel
 */
public class MenuPrincipalControlleur {



    /** Représente la configuration difficule */
    @FXML
    private ImageView ImageDifficile;

    /** Représente la configuration facile */
    @FXML
    private ImageView ImageFacile;

    /** Représente la configuration moyenne */
    @FXML
    private ImageView ImageMoyen;


    /**
     * L'action de {@link MenuPrincipalControlleur#ImageFacile} quand elle est pesée. Lance le jeu de configuration facile.
     * <p>
     *     Fait simplement appel à la fonction {@link JeuRush#LancerJeu(String, String)}
     * </p>
     * @param event
     */
    @FXML
    void SourisActionneFacile(MouseEvent event) {

        JeuRush.LancerJeu("MenuJeu", "facile");

    }

    /**
     * L'action de {@link MenuPrincipalControlleur#ImageMoyen} quand elle est pesée. Lance le jeu de configuration moyen.
     * <p>
     *     Fait simplement appel à la fonction {@link JeuRush#LancerJeu(String, String)}
     * </p>
     * @param event
     */
    @FXML
    void SourisActionneMoyen(MouseEvent event) {
        JeuRush.LancerJeu("MenuJeu", "moyen");
    }

    /**
     * L'action de {@link MenuPrincipalControlleur#ImageDifficile} quand elle est pesée. Lance le jeu de configuration difficile.
     * <p>
     *     Fait simplement appel à la fonction {@link JeuRush#LancerJeu(String, String)}
     * </p>
     * @param event
     */
    @FXML
    void SourisActionneDifficile(MouseEvent event) {

        JeuRush.LancerJeu("MenuJeu", "difficile");

    }

}
