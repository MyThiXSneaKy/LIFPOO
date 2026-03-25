package vuecontroleur;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Observable;
import java.util.Observer;
import javax.swing.*;

import modele.item.Item;
import modele.item.ItemColor;
import modele.item.ItemShape;
import modele.jeu.Jeu;
import modele.plateau.*;

/**
 * Cette classe a deux fonctions :
 * (1) Vue : proposer une représentation graphique de l'application (cases
 * graphiques, etc.)
 * (2) Controleur : écouter les évènements clavier et déclencher le traitement
 * adapté sur le modèle
 *
 */
public class VueControleur extends JFrame implements Observer {
    private Plateau plateau; // référence sur une classe de modèle : permet d'accéder aux données du modèle
                             // pour le rafraichissement, permet de communiquer les actions clavier (ou
                             // souris)
    private Jeu jeu;
    private final int sizeX; // taille de la grille affichée
    private final int sizeY;
    private static final int pxCase = 82; // nombre de pixel par case
    // icones affichées dans la grille
    private Image icoRouge;
    private Image icoTapisDroite;
    private Image icoPoubelle;
    private Image icoMine;
    private Image icoDelivery;
    private Image icoTapisLeft;
    private Image icoTapisRight;

    private JComponent grilleIP;

    private boolean mousePressed = false; // permet de mémoriser l'état de la souris

    private ImagePanel[][] tabIP; // cases graphique

    private Direction getOpposite(Direction d) {
        if (d == Direction.North)
            return Direction.South;
        if (d == Direction.South)
            return Direction.North;
        if (d == Direction.East)
            return Direction.West;
        return Direction.East;
    }

    private Direction getRight(Direction d) {
        if (d == Direction.North)
            return Direction.East;
        if (d == Direction.East)
            return Direction.South;
        if (d == Direction.South)
            return Direction.West;
        return Direction.North;
    }

    private Direction getLeft(Direction d) {
        if (d == Direction.North)
            return Direction.West;
        if (d == Direction.West)
            return Direction.South;
        if (d == Direction.South)
            return Direction.East;
        return Direction.North;
    }

    public VueControleur(Jeu _jeu) {
        jeu = _jeu;
        plateau = jeu.getPlateau();
        sizeX = plateau.SIZE_X;
        sizeY = plateau.SIZE_Y;

        chargerLesIcones();
        placerLesComposantsGraphiques();

        plateau.addObserver(this);

        mettreAJourAffichage();

    }

    private void chargerLesIcones() {

        icoRouge = new ImageIcon("./data/sprites/colors/blue.png").getImage();
        icoTapisDroite = new ImageIcon("./data/sprites/buildings/belt_top.png").getImage();
        icoTapisLeft = new ImageIcon("./data/sprites/buildings/belt_left.png").getImage();
        icoTapisRight = new ImageIcon("./data/sprites/buildings/belt_right.png").getImage();
        icoPoubelle = new ImageIcon("./data/sprites/buildings/trash.png").getImage();
        icoMine = new ImageIcon("./data/sprites/buildings/miner.png").getImage();
        icoDelivery = new ImageIcon("./data/sprites/buildings/hub.png").getImage();

    }

    private void placerLesComposantsGraphiques() {
        setTitle("ShapeCraft");
        setResizable(true);
        setSize(sizeX * pxCase, sizeX * pxCase);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // permet de terminer l'application à la fermeture de la fenêtre

        grilleIP = new JPanel(new GridLayout(sizeY, sizeX)); // grilleJLabels va contenir les cases graphiques et les
                                                             // positionner sous la forme d'une grille

        tabIP = new ImagePanel[sizeX][sizeY];

        for (int y = 0; y < sizeY; y++) {
            for (int x = 0; x < sizeX; x++) {
                ImagePanel iP = new ImagePanel();

                tabIP[x][y] = iP; // on conserve les cases graphiques dans tabJLabel pour avoir un accès pratique
                                  // à celles-ci (voir mettreAJourAffichage() )

                final int xx = x; // permet de compiler la classe anonyme ci-dessous
                final int yy = y;
                // écouteur de clics
                iP.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        mousePressed = false;
                        jeu.press(xx, yy);
                        System.out.println(xx + "-" + yy);
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (mousePressed) {
                            jeu.slide(xx, yy);
                        }
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        mousePressed = true;
                        jeu.press(xx, yy);
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        mousePressed = false;

                    }
                });

                grilleIP.add(iP);
            }
        }
        add(grilleIP, BorderLayout.CENTER);

        JPanel jTools = new JPanel();
        JButton bMine = new JButton("Mine");
        JButton bTapis = new JButton("Tapis");
        JButton bPoubelle = new JButton("Poubelle");
        JButton bDelivery = new JButton("Delivery");
        JButton bDelete = new JButton("Delete");

        bMine.addActionListener(e -> jeu.setSelectedTool(Jeu.ToolType.MINE));
        bTapis.addActionListener(e -> jeu.setSelectedTool(Jeu.ToolType.TAPIS));
        bPoubelle.addActionListener(e -> jeu.setSelectedTool(Jeu.ToolType.POUBELLE));
        bDelivery.addActionListener(e -> jeu.setSelectedTool(Jeu.ToolType.DELIVERY));
        bDelete.addActionListener(e -> jeu.setSelectedTool(Jeu.ToolType.DELETE));

        jTools.add(bMine);
        jTools.add(bTapis);
        jTools.add(bPoubelle);
        jTools.add(bDelivery);
        jTools.add(bDelete);

        add(jTools, BorderLayout.NORTH);
    }

    /**
     * Il y a une grille du côté du modèle ( jeu.getGrille() ) et une grille du côté
     * de la vue (tabIP)
     */
    private void mettreAJourAffichage() {

        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {

                tabIP[x][y].setBackground((Image) null);
                tabIP[x][y].setFront(null);
                tabIP[x][y].setShape(null);

                Case c = plateau.getCases()[x][y];
                Machine m = c.getMachine();

                if (c.getGisement() != null && c.getGisement() instanceof ItemShape && m == null) {
                    tabIP[x][y].setShape((ItemShape) c.getGisement());
                }

                if (m != null) {

                    if (m instanceof Tapis) {
                        Direction out = m.getDirection();
                        Direction in = null;
                        for (Direction dir : Direction.values()) {
                            Case neighbor = plateau.getCase(c, dir);
                            if (neighbor != null && neighbor.getMachine() != null) {
                                if (neighbor.getMachine().getDirection() == getOpposite(dir)) {
                                    in = dir;
                                    break;
                                }
                            }
                        }
                        if (in == null)
                            in = getOpposite(out);

                        Image spr = icoTapisDroite;
                        if (in == getRight(out))
                            spr = icoTapisRight;
                        else if (in == getLeft(out))
                            spr = icoTapisLeft;

                        double angleOfOut = 0;
                        if (out == Direction.East)
                            angleOfOut = Math.PI / 2;
                        if (out == Direction.South)
                            angleOfOut = Math.PI;
                        if (out == Direction.West)
                            angleOfOut = -Math.PI / 2;

                        double angleOfNative = 0;
                        if (spr == icoTapisRight)
                            angleOfNative = Math.PI / 2;
                        if (spr == icoTapisLeft)
                            angleOfNative = -Math.PI / 2;

                        double angle = angleOfOut - angleOfNative;

                        tabIP[x][y].setBackground(spr, angle);
                    } else if (m instanceof Poubelle) {
                        tabIP[x][y].setBackground(icoPoubelle);
                    } else if (m instanceof Mine) {
                        tabIP[x][y].setBackground(icoMine);
                    } else if (m instanceof modele.plateau.ZoneLivraison) {
                        tabIP[x][y].setBackground(icoDelivery);
                    }

                    Item current = m.getCurrent();

                    if (current instanceof ItemShape) {
                        tabIP[x][y].setShape((ItemShape) current);
                    }
                    if (current instanceof ItemColor) {
                        // tabIP[x][y].setFront(); TODO : placer l'icone des couleurs approprié
                    }

                }

            }
        }
        grilleIP.repaint();

    }

    @Override
    public void update(Observable o, Object arg) {

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                mettreAJourAffichage();
            }
        });

    }
}
