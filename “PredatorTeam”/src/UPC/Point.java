/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uoc;

/**
 * Classe que representa un punt en un sistema de coordenades amb les coordenades x i y.
 * Aquesta classe és compatible amb la interfície java.io.Serializable per a la comunicació de missatges
 * entre robots en el joc Robocode.
 *
 * @author Manel & Ernest
 */
public class Point implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private double x = 0.0;
    private double y = 0.0;

    /**
     * Crea una instància de la classe Point amb les coordenades especificades.
     *
     * @param x La coordenada x del punt.
     * @param y La coordenada y del punt.
     */
    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Obté la coordenada x del punt.
     *
     * @return La coordenada x del punt.
     */
    public double getX() {
        return x;
    }

    /**
     * Obté la coordenada y del punt.
     *
     * @return La coordenada y del punt.
     */
    public double getY() {
        return y;
    }
}

