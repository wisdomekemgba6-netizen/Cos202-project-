import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SimpleSnake extends JPanel implements ActionListener, KeyListener, MouseListener {

    // Snake Position Trackers
    int[] snake_x = new int[500];
    int[] snake_y = new int[500];
    int snake_length = 3;
    
    // Fruit Position
    int fruit_x;
    int fruit_y;
    
    // Game States
    boolean game_over = false;
    String direction = "RIGHT"; 
    
    // Scores
    int fruits_eaten = 0;
    int high_score = 0;
    boolean showed_new_record_alert = false;
    
    // On-Screen Button Rectangles (For Mouse Clicks)
    Rectangle btn_up = new Rectangle(220, 520, 50, 40);
    Rectangle btn_down = new Rectangle(220, 570, 50, 40);
    Rectangle btn_left = new Rectangle(160, 545, 50, 40);
    Rectangle btn_right = new Rectangle(280, 545, 50, 40);
    Rectangle btn_retry = new Rectangle(175, 260, 150, 40);

    Timer game_loop_timer; 
    Random random_generator = new Random();

    public SimpleSnake() {
        this.setBackground(new Color(30, 30, 30)); // Nice dark gray background
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this); // Listen for cursor clicks
        
        reset_game_data();
        
        game_loop_timer = new Timer(110, this);
        game_loop_timer.start();
    }

    // Helper method to reset everything when starting/restarting
    public void reset_game_data() {
        snake_length = 3;
        fruits_eaten = 0;
        direction = "RIGHT";
        game_over = false;
        showed_new_record_alert = false;
        
        // Center the snake
        snake_x[0] = 240; snake_y[0] = 240;
        snake_x[1] = 220; snake_y[1] = 240;
        snake_x[2] = 200; snake_y[2] = 240;
        
        spawn_fruit();
    }

    public void spawn_fruit() {
        // Grid is 20x20 pixels now to look nicer
        fruit_x = random_generator.nextInt(23) * 20 + 20; 
        fruit_y = random_generator.nextInt(21) * 20 + 40;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // This makes the rectangles look smooth instead of pixelated
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        //  DRAW THE TOP BAR UI 
        g2d.setColor(new Color(45, 45, 45));
        g2d.fillRect(0, 0, 500, 40);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(Color.WHITE);
        g2d.drawString("Fruits: " + fruits_eaten, 20, 25);
        g2d.drawString("Best Record: " + high_score, 350, 25);
        
        // Quick high score break notification
        if (fruits_eaten > high_score && high_score > 0) {
            g2d.setColor(Color.YELLOW);
            g2d.drawString("✨ NEW RECORD! ✨", 170, 25);
            showed_new_record_alert = true;
        }

        //  DRAW THE PLAYING FIELD BORDER 
        g2d.setColor(new Color(60, 60, 60));
        g2d.drawRect(18, 38, 464, 444);

        //  DRAW GAME OBJECTS 
        if (game_over == false) {
            // Draw Fruit (Bright Coral Red)
            g2d.setColor(new Color(255, 75, 75));
            g2d.fillRoundRect(fruit_x, fruit_y, 18, 18, 8, 8);
            
            // Draw Snake
            for (int i = 0; i < snake_length; i = i + 1) {
                if (i == 0) {
                    g2d.setColor(new Color(46, 204, 113)); // Mint Green Head
                } else {
                    g2d.setColor(new Color(192, 250, 210)); // Soft Mint Body
                }
                g2d.fillRoundRect(snake_x[i], snake_y[i], 18, 18, 6, 6);
            }
        } else {
            // GAME OVER OVERLAY
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(20, 40, 460, 440);
            
            g2d.setFont(new Font("Arial", Font.BOLD, 26));
            g2d.setColor(Color.RED);
            g2d.drawString("GAME OVER", 170, 200);
            
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.setColor(Color.WHITE);
            if (showed_new_record_alert) {
                g2d.drawString("Awesome! You broke your previous record!", 110, 230);
            } else {
                g2d.drawString("Final Score: " + fruits_eaten, 195, 230);
            }
            
            // Draw Play Again Button
            g2d.setColor(new Color(46, 204, 113));
            g2d.fillRoundRect(btn_retry.x, btn_retry.y, btn_retry.width, btn_retry.height, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            g2d.drawString("PLAY AGAIN", 210, 285);
        }

        //  DRAW ON-SCREEN CONTROLLER BUTTONS (Bottom UI) 
        g2d.setColor(new Color(45, 45, 45));
        g2d.fillRect(0, 490, 500, 180);
        
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRoundRect(btn_up.x, btn_up.y, btn_up.width, btn_up.height, 5, 5);
        g2d.fillRoundRect(btn_down.x, btn_down.y, btn_down.width, btn_down.height, 5, 5);
        g2d.fillRoundRect(btn_left.x, btn_left.y, btn_left.width, btn_left.height, 5, 5);
        g2d.fillRoundRect(btn_right.x, btn_right.y, btn_right.width, btn_right.height, 5, 5);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("▲ PGUP", btn_up.x + 4, btn_up.y + 24);
        g2d.drawString("▼ PGDN", btn_down.x + 3, btn_down.y + 24);
        g2d.drawString("◀ LEFT", btn_left.x + 4, btn_left.y + 24);
        g2d.drawString("RIGHT ▶", btn_right.x + 2, btn_right.y + 24);
    }

    public void actionPerformed(ActionEvent e) {
        if (game_over == false) {
            
            // Move body
            for (int i = snake_length; i > 0; i = i - 1) {
                snake_x[i] = snake_x[i - 1];
                snake_y[i] = snake_y[i - 1];
            }
            
            // Move head
            if (direction.equals("UP"))    { snake_y[0] = snake_y[0] - 20; }
            if (direction.equals("DOWN"))  { snake_y[0] = snake_y[0] + 20; }
            if (direction.equals("LEFT"))  { snake_x[0] = snake_x[0] - 20; }
            if (direction.equals("RIGHT")) { snake_x[0] = snake_x[0] + 20; }
            
            // Check Fruit Collision
            if (snake_x[0] == fruit_x && snake_y[0] == fruit_y) {
                snake_length = snake_length + 1;
                fruits_eaten = fruits_eaten + 1;
                spawn_fruit();
            }
            
            // Check Wall Collisions
            if (snake_x[0] < 20 || snake_x[0] > 460 || snake_y[0] < 40 || snake_y[0] > 460) {
                trigger_game_over();
            }
            
            // Check Self Collision
            for (int i = 1; i < snake_length; i = i + 1) {
                if (snake_x[0] == snake_x[i] && snake_y[0] == snake_y[i]) {
                    trigger_game_over();
                }
            }
            
            repaint();
        }
    }

    public void trigger_game_over() {
        game_over = true;
        // Temporarily save record if it beat the old high score
        if (fruits_eaten > high_score) {
            high_score = fruits_eaten;
        }
    }

    // --- CURSOR / MOUSE CONTROLLER LOGIC ---
    public void mousePressed(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();
        
        if (game_over == false) {
            // Check if cursor clicked any of the directional controller buttons
            if (btn_up.contains(mx, my) && direction.equals("DOWN") == false)    { direction = "UP"; }
            if (btn_down.contains(mx, my) && direction.equals("UP") == false)    { direction = "DOWN"; }
            if (btn_left.contains(mx, my) && direction.equals("RIGHT") == false)  { direction = "LEFT"; }
            if (btn_right.contains(mx, my) && direction.equals("LEFT") == false) { direction = "RIGHT"; }
        } else {
            // Check if cursor clicked the Play Again Button
            if (btn_retry.contains(mx, my)) {
                reset_game_data();
                repaint();
            }
        }
    }

    //  KEYBOARD CONTROLLER LOGIC 
    public void keyPressed(KeyEvent e) {
        int key_pressed = e.getKeyCode();
        
        // Page Up or regular Up Arrow
        if ((key_pressed == KeyEvent.VK_PAGE_UP || key_pressed == KeyEvent.VK_UP) && direction.equals("DOWN") == false) {
            direction = "UP";
        }
        // Page Down or regular Down Arrow
        if ((key_pressed == KeyEvent.VK_PAGE_DOWN || key_pressed == KeyEvent.VK_DOWN) && direction.equals("UP") == false) {
            direction = "DOWN";
        }
        if (key_pressed == KeyEvent.VK_LEFT && direction.equals("RIGHT") == false) {
            direction = "LEFT";
        }
        if (key_pressed == KeyEvent.VK_RIGHT && direction.equals("LEFT") == false) {
            direction = "RIGHT";
        }
    }

    // Required unused implementations
    public void keyTyped(KeyEvent e) {}
    public void keyReleased(KeyEvent e) {}
    public void mouseClicked(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    
    public static void main(String[] args) {
        JFrame window = new JFrame(); 
        SimpleSnake game_panel = new SimpleSnake();
        
        window.setTitle("Snake Game (With Controller)");
        window.setSize(515, 660); // Made it taller to hold the bottom controller UI
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        window.add(game_panel); 
        window.setVisible(true); 
    }
}