import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 1300; //largeur du jeu
    static final int SCREEN_HEIGHT = 700;// longueur du jeu
    static final int UNIT_SIZE = 20;
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNIT_SIZE;
    static final int DELAY = 100;
    int vitesse = DELAY;
     int niveau = 1;
    int scoreObjectif = 10;
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];
    int bodyParts = 2;  // grosseure du serpent avant le debut du jeu
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'R'; // R = droite
    boolean running = false;
    Timer timer;
    Random random;
    boolean paused = false;
    private JButton btnRejouer;
    private JButton btnQuitter;

    GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        btnRejouer = new JButton("Rejouer");
        btnQuitter = new JButton("Quitter");

    // Style des boutons
        btnRejouer.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 20));
        btnQuitter.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 20));

        btnRejouer.setFocusable(false);
        btnQuitter.setFocusable(false);

    // Positionner les boutons (tu peux ajuster)
        btnRejouer.setBounds(SCREEN_WIDTH/2 - 120, SCREEN_HEIGHT/2 + 80, 120, 40);
        btnQuitter.setBounds(SCREEN_WIDTH/2 + 10, SCREEN_HEIGHT/2 + 80, 120, 40);
        btnRejouer.setBackground(new Color(0, 200, 0));
        btnRejouer.setForeground(Color.white);
        btnRejouer.setBorderPainted(false);

        btnQuitter.setBackground(new Color(175, 55, 43));
        btnQuitter.setForeground(Color.white);
        btnQuitter.setBorderPainted(false);
    // Cacher au début
        btnRejouer.setVisible(false);
        btnQuitter.setVisible(false);

    // Ajouter à ton panel
        this.setLayout(null);
        this.add(btnRejouer);
        this.add(btnQuitter);

    // Gestion des clics
        btnRejouer.addActionListener(e -> resetGame());
        btnQuitter.addActionListener(e -> System.exit(0));

        startGame();
    }
    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(vitesse, this);
        timer.start();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    public void draw(Graphics g) {
        if (running) {
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    g.setColor(Color.green);
                } else {
                    g.setColor(new Color(45, 180, 0));
                }
                g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
            }
            g.setColor(Color.white);
            g.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 25));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score : " + applesEaten,
                    (SCREEN_WIDTH - metrics.stringWidth("Score : " + applesEaten)) / 2,
                    30);
             g.setColor(Color.cyan);
            g.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 25));
            g.drawString("Niveau : " + niveau, 30, 30);
        }else if (applesEaten >= scoreObjectif && niveau < 10) {
            afficherVictoire(g);
        }
        else if (niveau == 10 && !running && applesEaten >= scoreObjectif) {
            // 🏆 Fin du jeu complet
            g.setColor(Color.yellow);
            g.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 70));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("YOU WIN THE GAME!",
                    (SCREEN_WIDTH - metrics.stringWidth("YOU WIN THE GAME!")) / 2,
                    SCREEN_HEIGHT / 2 - 50);

            g.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 40));
            g.setColor(Color.orange);
            g.drawString("Score final : " + applesEaten,
                    (SCREEN_WIDTH - metrics.stringWidth("Score final : " + applesEaten)) / 2,
                    SCREEN_HEIGHT / 2 + 20);

            btnRejouer.setVisible(true);
            btnQuitter.setVisible(true);
        }else{
            gameOver(g);
        }
        if (paused) {
            g.setColor(Color.yellow);
            g.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 60));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("PAUSE", 
                (SCREEN_WIDTH - metrics.stringWidth("PAUSE")) / 2, 
                SCREEN_HEIGHT / 2);
        }

    }

    public void newApple() {
        appleX = random.nextInt((int)(SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        appleY = random.nextInt((int)(SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U' -> y[0] -= UNIT_SIZE;
            case 'D' -> y[0] += UNIT_SIZE;
            case 'L' -> x[0] -= UNIT_SIZE;
            case 'R' -> x[0] += UNIT_SIZE;
        }
    }

    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }
    public void checkCollisions() {
        // Collision avec soi-même
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
                break;
            }
        }

        // Mur gauche
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {

            timer.stop();
            return;
        }
        if (applesEaten >= scoreObjectif) {
            running = false;
            timer.stop();
            passerNiveauSuivant();
        }
    }
    private void passerNiveauSuivant() {
    if (niveau < 10) {
        niveau++;
        scoreObjectif += 10; // chaque niveau demande 10 pommes de plus
        vitesse -= 10; // augmente la vitesse (diminue le délai)
        if (vitesse < 30) vitesse = 30; // limite minimale

        // Petit message de transition
        JOptionPane.showMessageDialog(this,
                "Bravo ! Vous passez au niveau " + niveau + " 🎯\n" +
                "Le serpent va un peu plus vite !",
                "Niveau " + niveau,
                JOptionPane.INFORMATION_MESSAGE);

        resetGame(); // recommence avec la nouvelle vitesse
    } else {
        running = false;
        timer.stop();
        repaint(); // affiche "YOU WIN THE GAME"
    }
}

    private void afficherVictoire(Graphics g) {

        // --- 1️⃣ YOU WIN ---
        g.setColor(Color.green);
        g.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("YOU WIN!",
                (SCREEN_WIDTH - metrics1.stringWidth("YOU WIN!")) / 2,
                SCREEN_HEIGHT / 2 - 50);

        // --- 2️⃣ SCORE FINAL ---
        g.setColor(Color.orange);
        g.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 40));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score final : " + applesEaten,
                (SCREEN_WIDTH - metrics2.stringWidth("Score final : " + applesEaten)) / 2,
                SCREEN_HEIGHT / 2 + 20);

        // --- 3️⃣ Afficher les boutons ---
        btnRejouer.setVisible(true);
        btnQuitter.setVisible(true);
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.red);
        g.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 75));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("GAME OVER",
                (SCREEN_WIDTH - metrics1.stringWidth("GAME OVER")) / 2,
                SCREEN_HEIGHT / 2 - 50);

        // --- 2️⃣ SCORE FINAL ---
        g.setColor(Color.orange);
        g.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 40));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Score final : " + applesEaten,
                (SCREEN_WIDTH - metrics2.stringWidth("Score final : " + applesEaten)) / 2,
                SCREEN_HEIGHT / 2 + 20);
        //Afficher les bouttons
        btnRejouer.setVisible(true);
        btnQuitter.setVisible(true);


    }
    private void resetGame() {
    bodyParts = 2;
    applesEaten = 0;
    direction = 'R';

    // 🟩 Positionner le serpent bien au centre ET aligné sur la grille
    x[0] = (SCREEN_WIDTH / 2 / UNIT_SIZE) * UNIT_SIZE;
    y[0] = (SCREEN_HEIGHT / 2 / UNIT_SIZE) * UNIT_SIZE;

    // Réinitialiser le corps
    for (int i = 1; i < x.length; i++) {
        x[i] = 0;
        y[i] = 0;
    }

    // 🟦 Générer une nouvelle pomme
    newApple();

    // 🟥 Masquer les boutons
    btnRejouer.setVisible(false);
    btnQuitter.setVisible(false);

    // 🟨 Mettre à jour la couleur de fond pour indiquer le niveau (optionnel)
    this.setBackground(new Color(10 * niveau, 0, 25 * niveau));

    // 🟧 Relancer le jeu avec la nouvelle vitesse
    if (timer != null) timer.stop();
    timer = new Timer(vitesse, this);
    running = true;
    timer.start();

    repaint();
}

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint();
    }

    public void togglePause() {
        if (!running) return; // pas de pause si le jeu est fini
        paused = !paused;
        if (paused) {
            timer.stop();
        } else {
            timer.start();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT -> {
                    if (direction != 'R') direction = 'L';
                }
                case KeyEvent.VK_RIGHT -> {
                    if (direction != 'L') direction = 'R';
                }
                case KeyEvent.VK_UP -> {
                    if (direction != 'D') direction = 'U';
                }
                case KeyEvent.VK_DOWN -> {
                    if (direction != 'U') direction = 'D';
                }
                case KeyEvent.VK_SPACE, KeyEvent.VK_P -> {
                    togglePause();
                }
            }
        }
    }

}
