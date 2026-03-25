package modele.plateau;

public class ZoneLivraison extends Machine {
    private int itemsReceived = 0;

    @Override
    public void work() {
        if (!current.isEmpty()) {
            current.clear();
            itemsReceived++;
            System.out.println("Items received: " + itemsReceived);
        }
    }

    @Override
    public void send() {
        // delivery zone does not output
    }
    
    public int getItemsReceived() {
        return itemsReceived;
    }
}
