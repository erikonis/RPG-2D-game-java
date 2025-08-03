package gui.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Iterator;

import javax.swing.JPanel;

import game.constants.GameConstants;
import game.constants.MapConstants;
import game.entities.Entity;
import game.entities.Playable;
import game.entities.player.Player;
import game.logic.CollisionChecker;
import game.map.MapManager;
import game.objects.objects.OBJ_Door;
import game.objects.objects.OBJ_Key;
import game.objects.ObjectManager;
import gui.control.KeyHandler;

public class GamePanel extends JPanel implements Runnable {

    //PER INSTANCE
    final int maxScreenCol = GameConstants.MAX_SCREEN_COLS; //16 optimal
    final int maxScreenRow = GameConstants.MAX_SCREEN_ROWS; //12 optimal
    public final int screenWidth = GameConstants.TILE_SIZE * maxScreenCol;
    public final int screenHeight = GameConstants.TILE_SIZE * maxScreenRow;

    //WORLD
    public int maxWorldCol = 50; //50 tiles wide
    public int maxWorldRow = 50; //50 tiles high

    //OBJECTS
    Thread gameThread; //For timing in the game
    KeyHandler keyHandler = new KeyHandler();

    //Managers
    public MapManager mapM = new MapManager(this, MapConstants.MAP_0);
    public ObjectManager objectM = new ObjectManager(this, mapM);

    //Checkers
    CollisionChecker collisionChecker = new CollisionChecker(this, mapM, objectM);


    //Entities
    public Playable player;
    ArrayList<Entity> entities = new ArrayList<>();

    private void initializeGame() {
        String[] spritePaths = {"/resources/textures/characters/adam/Adam_idle_16x16.png", "/resources/textures/characters/adam/Adam_run_16x16.png"};
        int playerX = 2150, playerY = 2050;

        Entity player = new Player(this, keyHandler, playerX, playerY, spritePaths);

        //ENTITIES INITIALIZATION
        entities.add(player);
        this.player = (Playable) player; //Casting to Playable interface

        //OBJECTS INITIALIZATION
        objectM.loadObjectsFromMap();
    }

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true); //This mainly for rendering performance
        this.addKeyListener(keyHandler);
        this.setFocusable(true); //This enables panel to receive focus
        this.initializeGame();
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }


    @Override
    public void run() { //Game loop

        //Setting when we update the screen.
        double drawInterval = 1000000000 / GameConstants.FPS; // 1 s/ 60 fps = 0.01666 seconds
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval; //specific methods it works.

            lastTime = currentTime;


            if (delta >= 1) {
                update();
                repaint(); //update graphics
                delta--;
            }
        }
    }

    public void update() {

        //Update objects
        objectM.update();

        //Update player
        for (Entity entity : entities) {
            collisionChecker.checkTile(entity);
            collisionChecker.checkObject(entity);
            entity.update();
        }

    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g); //for custom drawing
        Graphics2D g2 = (Graphics2D) g;

        mapM.draw(g2);
        objectM.draw(g2);

        for (Entity entity : entities) {
            entity.draw(g2);
        }

        g2.dispose(); //saving memory immediately
    }
}
