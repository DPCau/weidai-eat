public class Game {

    // Screen dimensions
    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;

    // Snake properties
    private static final int SNAKE_BLOCK_SIZE = 20;
    private static final double IMAGE_SCALE_FACTOR = 1.5;
    private static final int RENDER_BLOCK_SIZE = (int) (SNAKE_BLOCK_SIZE * IMAGE_SCALE_FACTOR);
    private static final int SNAKE_SPEED = 10;

    // Colors (RGB)
    private static final int WHITE = 0xFFFFFF;
    private static final int BLACK = 0x000000;
    private static final int GREEN = 0x00FF00;
    private static final int RED = 0xFF0000;

    // Game state
    private boolean gameOver = false;
    private boolean gameClose = false;

    // Game loop timer
    private javax.swing.Timer gameTimer;

    // Game panel instance
    private GamePanel gamePanel;

    public Game() {
        this.gamePanel = new GamePanel();
        initGame();
    }

    private void initGame() {
        // Using Swing for GUI
        javax.swing.JFrame frame = new javax.swing.JFrame();
        frame.setTitle("贪吃良之吃焖子");
        frame.setSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);

        // 设置窗口图标
        java.awt.Image icon = java.awt.Toolkit.getDefaultToolkit().getImage("img/food.png");
        frame.setIconImage(icon);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.add(this.gamePanel);
        frame.addKeyListener(new KeyInputHandler(gamePanel)); // Add key listener

        frame.setVisible(true);

        // Initialize game timer for game loop
        gameTimer = new javax.swing.Timer(1000 / SNAKE_SPEED, e -> gameLoop());
        gameTimer.start();
    }

    private void gameLoop() {
        if (!gamePanel.isGameClose()) {
            gamePanel.updateSnake();
            gamePanel.repaint();
        } else {
            gameTimer.stop();
        }
    }
    
    public static void main(String[] args) {
        new Game();
    }
}