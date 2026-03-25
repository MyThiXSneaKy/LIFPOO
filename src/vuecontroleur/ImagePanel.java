package vuecontroleur;

import modele.item.ItemShape;
import modele.item.SubShape;

import javax.swing.*;
import java.awt.*;

public class ImagePanel extends JPanel {
    private Image imgBackground;
    private double rotationAngle = 0;
    private Image imgFront;
    private ItemShape shape;

    public void setShape(ItemShape _shape) {
        shape = _shape;
    }

    public void setBackground(Image _imgBackground) {
        imgBackground = _imgBackground;
        rotationAngle = 0;
    }

    public void setBackground(Image _imgBackground, double angle) {
        imgBackground = _imgBackground;
        rotationAngle = angle;
    }

    public void setFront(Image _imgFront) {
        imgFront = _imgFront;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        final int bordure = 1;
        final int xBack = bordure;
        final int yBack = bordure;
        final int widthBack = getWidth() - bordure * 2;
        final int heigthBack = getHeight() - bordure * 2;

        final int subPartWidth = widthBack / 4;
        final int subPartHeigth = heigthBack / 4;

        final int xFront = bordure + subPartWidth;
        final int yFront = bordure + subPartHeigth;
        final int widthFront = subPartWidth * 2;
        final int heigthFront = subPartHeigth * 2;

        // cadre
        g.drawRoundRect(bordure, bordure, widthBack, heigthBack, bordure, bordure);

        if (imgBackground != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.translate(xBack + widthBack / 2.0, yBack + heigthBack / 2.0);
            g2d.rotate(rotationAngle);
            g2d.drawImage(imgBackground, -widthBack / 2, -heigthBack / 2, widthBack, heigthBack, this);
            g2d.dispose();
        }

        if (imgFront != null) {
            g.drawImage(imgFront, xFront, yFront, widthFront, heigthFront, this);
        }

        if (shape != null) {

            // TODO autres layers
            SubShape[] tabS = shape.getSubShapes(ItemShape.Layer.one);
            modele.item.Color[] tabC = shape.getColors(ItemShape.Layer.one);

            for (int i = 0; i < 4; i++) {

                SubShape ss = tabS[i];

                if (ss != SubShape.None) {

                    if (tabC[i] != null) {
                        switch (tabC[i]) {
                            case modele.item.Color.Red:
                                g.setColor(Color.RED);
                                break;
                            case modele.item.Color.White:
                                g.setColor(Color.WHITE);
                                break;
                            // TODO autres couleurs
                        }
                    } else {
                        g.setColor(Color.GRAY);
                    }

                    switch (ss) {
                        case SubShape.Carre:
                            g.fillRect(xFront + (widthFront / 2) * ((i >> 1) ^ 1),
                                    yFront + (heigthFront / 2) * ((i & 1) ^ ((i >> 1) & 1)), widthFront / 2,
                                    heigthFront / 2);
                            break;
                        // TODO autres formes
                    }
                }
            }
        }

    }

}
