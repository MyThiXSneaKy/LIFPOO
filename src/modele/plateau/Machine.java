package modele.plateau;

import modele.item.Item;
import modele.item.ItemShape;

import java.util.LinkedList;
import java.util.Queue;

public abstract class Machine implements Runnable {
    LinkedList<Item> current;
    LinkedList<Item> nextTickItems;

    Case c;
    Direction d = Direction.North; // par défaut, pour commencer, tout est orienté au north

    public Machine()
    {
        current = new LinkedList<Item>();
        nextTickItems = new LinkedList<Item>();
    }

    public Machine(Item _item) {
        this();
        current.add(_item);
    }

    public void setCase(Case _c) {
        c= _c;
    }

    public Direction getDirection() {
        return d;
    }

    public void setDirection(Direction _d) {
        d = _d;
    }

    public Item getCurrent() {
        if (current.size() > 0) {
            return current.get(0);
        } else {
            return null;
        }
    }

    public void send() // la machine dépose un item sur sa ou ses sorties
    {
        Case up = c.plateau.getCase(c, d);
        if (up != null) {
            Machine m = up.getMachine();
            if (m != null && !current.isEmpty()) {
                Item item = current.getFirst();
                m.nextTickItems.add(item);
                current.remove(item);
            }
        }
    }

    public void work() {
        if (current.size() > 0) {
            ((ItemShape) current.get(0)).rotate();

        }
    }; // action de la machine, aucune par défaut

    @Override
    public void run() {
        work();
        send();
    }

    public void endTick() {
        current.addAll(nextTickItems);
        nextTickItems.clear();
    }



}
