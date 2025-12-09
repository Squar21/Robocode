/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package uoc;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.*;
import java.io.IOException;
import robocode.HitRobotEvent;
import robocode.HitWallEvent;
import robocode.RobotDeathEvent;
import robocode.Rules;
import robocode.ScannedRobotEvent;
import robocode.TeamRobot;
import robocode.TurnCompleteCondition;
import robocode.WinEvent;
import static robocode.util.Utils.normalRelativeAngleDegrees;

/**
 * Classe que representa un robot d'equip en el joc Robocode. Implementa una estratègia de moviment
 * i un comportament de combate. Aquest robot forma part d'un equip i interactua amb altres membres
 * de l'equip.
 * 
 * @author Manel & Ernest
 */
public class Da_Vinci_Surgical_System extends TeamRobot {

    boolean movingForward;
    double radarTurnAmt;
    String trackName1;
    int count = 0;

    /**
     * Mètode que estableix la lògica principal de comportament del robot durant una partida.
     * Configura els colors del robot, la gestió del radar i implementa una estratègia de moviment.
     */
    @Override
    public void run() {
        // Configuració dels colors del robot
        this.setColors(Color.red, Color.yellow, Color.yellow, Color.red, Color.yellow);

        // Habilita l'ajust de ràdar pel moviment del robot i pel canó
        this.setAdjustGunForRobotTurn(true);
        this.setAdjustRadarForGunTurn(true);
        this.setAdjustRadarForRobotTurn(true);

        // Inicialització de variables
        trackName1 = null;
        radarTurnAmt = Double.POSITIVE_INFINITY;

        while (true) {
            // Gira el ràdar constantment
            setTurnRadarRight(radarTurnAmt);

            // Comprovació de la posició del robot dins l'arena
            if (getX() < getBattleFieldWidth() * 2 / 7 || getY() < getBattleFieldHeight() * 2 / 7
                    || getX() > getBattleFieldWidth() * 5 / 7 || getY() > getBattleFieldHeight() * 5 / 7) {
                double dx = getBattleFieldWidth() / 2 - this.getX();
                double dy = getBattleFieldHeight() / 2 - this.getY();

                // Càlcul de l'angle de l'enemic respecte a aquest robot
                double theta = Math.toDegrees(Math.atan2(dx, dy));

                // Gira el robot cap a l'objectiu
                turnRight(normalRelativeAngleDegrees(theta - getHeading()));

                // Mou el robot cap a l'enemic
                setAhead(getBattleFieldHeight() / 2);
            } else {
                // Estratègia de moviment quan el robot es troba a l'interior de l'arena
                setAhead(40000);
                movingForward = true;
                setTurnRight(90);
                setTurnLeft(180);
                waitFor(new TurnCompleteCondition(this));
                setTurnRight(180);
                waitFor(new TurnCompleteCondition(this));
            }

            // Execució dels moviments
            execute();
        }
    }

    /**
     * Mètode que inverteix la direcció de l'objecte. Si es troba en moviment cap endavant,
     * el posarà en moviment cap enrere i viceversa.
     */
    public void reverseDirection() {
        if (movingForward) {
            setBack(40000);
            movingForward = false;
        } else {
            setAhead(40000);
            movingForward = true;
        }
    }

    /**
     * Mètode que es crida quan l'escàner detecta un robot enemic. Realitza accions específiques
     * depenent de si l'enemic és un company de l'equip o no.
     *
     * @param e L'objecte ScannedRobotEvent que conté la informació de l'enemic detectat.
     */
    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        // Comprova si l'enemic no és un company de l'equip
        if (!isTeammate(e.getName())) {
            // Si no estem rastrejant cap enemic, comença a rastrejar aquest
            if (trackName1 == null && count != 4) {
                trackName1 = e.getName();
            }

            // Si l'enemic és l'enemic que estem rastrejant
            if (e.getName().equals(trackName1)) {
                // Calcula les coordenades de l'enemic
                double enemyBearing = this.getHeading() + e.getBearing();
                double enemyX = getX() + e.getDistance() * Math.sin(Math.toRadians(enemyBearing));
                double enemyY = getY() + e.getDistance() * Math.cos(Math.toRadians(enemyBearing));

                try {
                    // Envia la posició de l'enemic als seus companys
                    broadcastMessage(new Point(enemyX, enemyY));
                } catch (IOException ex) {
                    out.println("No es pot enviar l'ordre: ");
                    ex.printStackTrace(out);
                }
            } else {
                // Calcula l'angle absolut i l'angle relatiu al canó
                double absoluteBearing = getHeading() + e.getBearing();
                double bearingFromGun = normalRelativeAngleDegrees(absoluteBearing - getGunHeading());

                // Gira el canó cap a l'enemic
                setTurnGunRight(normalizeBearing(bearingFromGun));

                // Dispara si el canó està refredat
                if (getGunHeat() == 0) {
                    setFire(Math.min(400 / e.getDistance(), 3));
                }
            }
        }
    }

    /**
     * Mètode que normalitza un angle per assegurar que es trobi dins de l'interval [-180, 180] graus.
     *
     * @param angle L'angle a normalitzar.
     * @return L'angle normalitzat dins de l'interval [-180, 180] graus.
     */
    public double normalizeBearing(double angle) {
        while (angle > 180) {
            angle -= 360;
        }
        while (angle < -180) {
            angle += 360;
        }
        return angle;
    }

    /**
     * Mètode que es crida quan el robot actual ha estat impactat per un altre robot en una col·lisió.
     * Inverteix la direcció del moviment del robot després de la col·lisió.
     *
     * @param e L'objecte HitRobotEvent que conté la informació de la col·lisió amb l'altre robot.
     */
    public void onHitByRobot(HitRobotEvent e) {
        reverseDirection();
    }

    /**
     * Mètode que es crida quan un robot, ja sigui un enemic o un company, ha estat eliminat. Verifica
     * si el robot mort era l'enemic que estàvem rastrejant i ajusta el seguiment en conseqüència.
     * A més, incrementa el comptador de baixes d'aliats si el robot mort era un company de l'equip.
     *
     * @param e L'objecte RobotDeathEvent que conté la informació del robot eliminat.
     */
    @Override
    public void onRobotDeath(RobotDeathEvent e) {
        // Verifica si el robot mort era l'enemic que estàvem rastrejant
        if (e.getName().equals(trackName1)) {
            trackName1 = null; // Elimina el seguiment ja que l'enemic ha mort
        }

        // Incrementa el comptador de baixes d'aliats si el robot mort era un company de l'equip
        if (isTeammate(e.getName())) {
            count++;
        }
    }

    /**
     * Mètode que es crida quan el robot guanya una partida o una ronda. En aquest cas, el robot gira
     * a la dreta 36000 graus per celebrar la victòria.
     *
     * @param e L'objecte WinEvent que representa l'event de victòria.
     */
    @Override
    public void onWin(WinEvent e) {
        turnRight(36000);
    }
}
