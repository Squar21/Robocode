/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package uoc;

import java.awt.Color;
import robocode.Droid;
import robocode.HitRobotEvent;
import robocode.MessageEvent;
import robocode.RobotDeathEvent;
import robocode.Rules;
import robocode.TeamRobot;
import robocode.WinEvent;
import static robocode.util.Utils.normalRelativeAngleDegrees;

/**
 * Classe que representa el robot Da Vinci Surgical System Droid, que forma part d'un equip en el joc Robocode.
 * Aquest robot és un droid i implementa les funcions de moviment, comunicació i comportament en una partida.
 *
 * @author Manel & Ernest
 */
public class Da_Vinci_Surgical_System_Droid extends TeamRobot implements Droid {
    boolean pegaAmic = false; // Variable per gestionar col·lisions amb companys d'equip
    boolean ataca = false; // Variable per activar l'acció d'atac
    double theta; // Variable per emmagatzemar l'angle cap a l'objectiu
    
    /**
     * Mètode principal d'execució del robot Da Vinci Surgical System Droid durant una partida.
     * Configura els colors del robot i implementa una estratègia de moviment i atac.
     */
    @Override
    public void run() {
        this.setColors(Color.red, Color.yellow, Color.yellow, Color.red, Color.yellow);
        out.println("MyFirstDroid ready."); // Imprimeix un missatge per indicar que el robot està llest.
        while(true) {
            if (pegaAmic) {
                back(20);
                turnRight(90);
                ahead(100);
                pegaAmic = false;
            }
            if (ataca) {
                turnRight(normalRelativeAngleDegrees(theta - getHeading()));
                setAhead(1000);
                ataca = false;
            }
            execute(); // Executa els moviments i les accions del robot.
        }
    }

    /**
     * Mètode que es crida quan es rep un missatge de comunicació entre robots. Processa el missatge i
     * realitza accions específiques en funció del contingut del missatge.
     *
     * @param e L'objecte MessageEvent que conté el missatge rebut.
     */
    @Override
    public void onMessageReceived(MessageEvent e) {
        if (e.getMessage() instanceof Point) {
            // Verifica si el missatge conté un objecte de tipus Point
            Point p = (Point) e.getMessage();

            // Calcula les coordenades x i y fins a l'objectiu
            double dx = p.getX() - this.getX();
            double dy = p.getY() - this.getY();

            // Calcula l'angle cap a l'objectiu
            theta = Math.toDegrees(Math.atan2(dx, dy));

            // Activa l'acció d'atac envers l'objectiu
            ataca = true;
        }
    }

    /**
     * Mètode que es crida quan el robot col·lisiona amb un altre robot en una col·lisió.
     * Realitza accions específiques en funció de si el robot col·lisionat és un company de l'equip o un enemic.
     *
     * @param e L'objecte HitRobotEvent que conté la informació de la col·lisió amb l'altre robot.
     */
    @Override
    public void onHitRobot(HitRobotEvent e) {
        if (!isTeammate(e.getName())) {
            // Comprova si el robot col·lisionat no és un company de l'equip
            // i dispara la màxima potència de bala i avança 10 píxels
            setFire(Rules.MAX_BULLET_POWER);
            setAhead(10);
        } else {
            // Si la col·lisió amb un company de l'equip és culpa del robot actual,
            // activa la variable pegaAmic per gestionar la situació de col·lisió amb un amic
            if (e.isMyFault()) {
                pegaAmic = true;
            }
        }
    }

    /**
     * Mètode que es crida quan el robot guanya una partida o una ronda. En aquest cas, el robot
     * realitza una acció específica per celebrar la victòria, que consisteix en girar el robot a la dreta
     * 36000 graus (una volta completa).
     *
     * @param e L'objecte WinEvent que representa l'event de victòria.
     */
    @Override
    public void onWin(WinEvent e) {
        turnRight(36000);
    }
}
