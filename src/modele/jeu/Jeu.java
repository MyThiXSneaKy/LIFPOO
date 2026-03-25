package modele.jeu;

import modele.plateau.Mine;
import modele.plateau.Plateau;
import modele.plateau.Poubelle;
import modele.plateau.Tapis;
import modele.plateau.Machine;
import modele.plateau.Direction;
import modele.plateau.ZoneLivraison;
import modele.item.ItemShape;

public class Jeu extends Thread{
    public enum ToolType { MINE, TAPIS, POUBELLE, DELIVERY, DELETE }
    
    private Plateau plateau;
    private ToolType selectedTool = ToolType.TAPIS;
    private int lastX = -1;
    private int lastY = -1;

    public void setSelectedTool(ToolType tool) {
        selectedTool = tool;
    }




    public Jeu() {
        plateau = new Plateau();

        plateau.setMachine(5, 10, new Mine());
        plateau.setMachine(5, 5, new Poubelle());

        start();

    }

    public Plateau getPlateau() {
        return plateau;
    }


    public void press(int x, int y) {
        lastX = x;
        lastY = y;
        placeMachine(x, y, Direction.North);
    }

    public void slide(int x, int y) {
        if (x == lastX && y == lastY) return;

        Direction travelDir = null;
        if (x > lastX) travelDir = Direction.East;
        if (x < lastX) travelDir = Direction.West;
        if (y > lastY) travelDir = Direction.South;
        if (y < lastY) travelDir = Direction.North;

        if (travelDir != null) {
            modele.plateau.Case prev = plateau.getCases()[lastX][lastY];
            if (prev != null && prev.getMachine() instanceof Tapis) {
                prev.getMachine().setDirection(travelDir);
            }
            placeMachine(x, y, travelDir);
            lastX = x;
            lastY = y;
        }
    }

    private void placeMachine(int x, int y, Direction d) {
        Machine m = null;
        switch (selectedTool) {
            case MINE: m = new Mine(); break;
            case TAPIS: m = new Tapis(); break;
            case POUBELLE: m = new Poubelle(); break;
            case DELIVERY: m = new ZoneLivraison(); break;
            case DELETE: m = null; break;
        }
        if (m != null) m.setDirection(d);
        if (selectedTool == ToolType.DELETE) {
            plateau.setMachine(x, y, null);
        } else {
            plateau.setMachine(x, y, m);
        }
    }


    public void run() {
        jouerPartie();
    }

    public void jouerPartie() {

        while(true) {
            try {
                plateau.run();
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }

        }

    }


}
