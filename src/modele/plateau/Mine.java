package modele.plateau;

import modele.item.ItemShape;


public class Mine extends Machine {


    private int counter = 0;

    @Override
    public void work() {
        if (c.getGisement() != null && c.getGisement() instanceof ItemShape) {
            counter++;
            if (counter >= 2) {
                current.add(new ItemShape(((ItemShape)c.getGisement()).getPattern()));
                counter = 0;
            }
        }
    }

    @Override
    public void send() {
        super.send();
    }
}
