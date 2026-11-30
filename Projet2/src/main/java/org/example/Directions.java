package org.example;

/**
 * Les directions qu'un véhicule peut utiliser
 */
public enum Directions {

    /** La touche du clavier qui vas vers le bas */
    S(0, 1),
    /** La touche du clavier qui vas vers la droite */
    D(1, 0),
    /** La touche du clavier qui vas vers le haut */
    W(0, -1),
    /** La touche du clavier qui vas vers la gauche */
    A(-1, 0);

    /** La coordonnée x du mouvement */
    private final int x;
    /** La coordonnée y du mouvement */
    private final int y;

    /**
     * @param x La coordonnée x
     * @param y La coordonnée y
     */
    Directions(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** Retourne la coordonnée x de cette direction */
    public int GetX() {
        return this.x;
    }

    /** Retourne la coordonnée y de cette direction */
    public int GetY() {
        return this.y;
    }

    /** Retourne le x et le y de chacune des 4 touches disponibles soit: {@link Directions#W}, {@link Directions#A}, {@link Directions#S} et {@link Directions#D} */
    public static int[] GetDir(String DirectionSpecifiee) {
       return switch (DirectionSpecifiee) {
           case "W" -> new int[]{Directions.W.GetX(), Directions.W.GetY()};
           case "A" -> new int[]{Directions.A.GetX(), Directions.A.GetY()};
           case "S" -> new int[]{Directions.S.GetX(), Directions.S.GetY()};
           case "D" -> new int[]{Directions.D.GetX(), Directions.D.GetY()};
           default -> new int[]{0, 0};
       };
    }




}
