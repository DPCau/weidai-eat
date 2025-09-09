import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class GamePanel extends JPanel {

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 600;
    private static final int SNAKE_BLOCK_SIZE = 20;
    private static final double IMAGE_SCALE_FACTOR = 1.5;
    private static final int RENDER_BLOCK_SIZE = (int) (SNAKE_BLOCK_SIZE * IMAGE_SCALE_FACTOR);
    private static final int SNAKE_SPEED = 10;

    private List<Point> snakeBody;
    private Point food;
    private int score;
    private String direction;
    private boolean gameOver;
    private boolean gameClose;

    private Image headImg, bodyImg, foodImg;
    private Clip eatSound, gameOverSound, startSound;

    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        loadImages();
        loadSounds();
        // 预初始化定时器参数
        final int speed = 1000 / SNAKE_SPEED;
        gameTimer = new Timer(speed, e -> {
            if (!gameOver) {
                updateSnake();
                repaint();
            }
        });
        gameTimer.setInitialDelay(0);
        gameTimer.setDelay(speed);
        initGame();
    }

    private void loadImages() {
        try {
            headImg = new ImageIcon("img/head.png").getImage().getScaledInstance(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Image.SCALE_SMOOTH);
            bodyImg = new ImageIcon("img/body.png").getImage().getScaledInstance(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Image.SCALE_SMOOTH);
            foodImg = new ImageIcon("img/food.png").getImage().getScaledInstance(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Image.SCALE_SMOOTH);
        } catch (Exception e) {
            System.err.println("加载图片错误: " + e.getMessage());
            headImg = createImage(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Color.GREEN);
            bodyImg = createImage(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Color.GREEN);
            foodImg = createImage(RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE, Color.RED);
        }
    }

    private Image createImage(int width, int height, Color color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return image;
    }

    private void loadSounds() {
        try {
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new File("audio/eat.wav"));
            eatSound = AudioSystem.getClip();
            eatSound.open(audioIn);
            
            audioIn = AudioSystem.getAudioInputStream(new File("audio/game_over.wav"));
            gameOverSound = AudioSystem.getClip();
            gameOverSound.open(audioIn);
            
            audioIn = AudioSystem.getAudioInputStream(new File("audio/start.wav"));
            startSound = AudioSystem.getClip();
            startSound.open(audioIn);
        } catch (Exception e) {
            System.err.println("加载音效错误: " + e.getMessage());
        }
    }
    
    private void playSound(Clip sound) {
        try {
            if (sound != null && !sound.isRunning()) {
                sound.setFramePosition(0);
                sound.start();
            }
        } catch (Exception e) {
            System.err.println("播放音效错误: " + e.getMessage());
        }
    }
    


    private void spawnFood() {
        Random random = new Random();
        int foodX = (random.nextInt(SCREEN_WIDTH - SNAKE_BLOCK_SIZE) / SNAKE_BLOCK_SIZE) * SNAKE_BLOCK_SIZE;
        int foodY = (random.nextInt(SCREEN_HEIGHT - SNAKE_BLOCK_SIZE) / SNAKE_BLOCK_SIZE) * SNAKE_BLOCK_SIZE;
        food = new Point(foodX, foodY);

        for (Point segment : snakeBody) {
            if (segment.equals(food)) {
                spawnFood();
                return;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SimHei", Font.PLAIN, 25));
        g2d.drawString("Score: " + score, 5, 25);

        g2d.drawImage(foodImg, food.x - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, food.y - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, this);

        for (int i = 0; i < snakeBody.size(); i++) {
            Point segment = snakeBody.get(i);
            if (i == snakeBody.size() - 1) { // Snake head
                Image currentHeadImg = headImg;
                switch (direction) {
                    case "right":
                        break;
                    case "left":
                        currentHeadImg = flipImageHorizontal(headImg);
                        break;
                    case "up":
                        currentHeadImg = rotateImage270(headImg);
                        break;
                    case "down":
                        currentHeadImg = rotateImage90(headImg);
                        break;
                }
                g2d.drawImage(currentHeadImg, segment.x - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, segment.y - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, this);
            } else { // Snake body
                g2d.drawImage(bodyImg, segment.x - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, segment.y - (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2, this);
            }
        }

        if (gameClose) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SimHei", Font.PLAIN, 40));
            String message = String.format("体重 %d 斤打开 按C重新开始 按Q关闭", score);
            FontMetrics metrics = getFontMetrics(g2d.getFont());
            int x = (SCREEN_WIDTH - metrics.stringWidth(message)) / 2;
            int y = (SCREEN_HEIGHT - metrics.getHeight()) / 2;
            g2d.drawString(message, x, y);
        }
    }

    // Inner class for Point (coordinates)
    private static class Point {
        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Point other = (Point) obj;
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return 31 * x + y;
        }
    }

    public void changeDirection(String newDirection) {
        if (!newDirection.equals(direction)) {
            this.direction = newDirection;
        }
    }

    public String getDirection() {
        return direction;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
        if (gameOver) {
            this.gameClose = true;
        }
    }
    
    private Timer gameTimer;

    private void initGame() {
        // 合并后的初始化逻辑
        snakeBody = new ArrayList<>();
        snakeBody.add(new Point(SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2));
        score = 0;
        direction = "right";
        gameOver = false;
        gameClose = false;
        playSound(startSound);
        spawnFood();
        
        gameTimer.setInitialDelay(0);
        gameTimer.setDelay(1000 / SNAKE_SPEED);
        gameTimer.start();
    }

    public void resetGame() {
        gameTimer.stop();
        snakeBody.clear();
        direction = "right";
        gameClose = false;
        gameOver = false;
        initGame();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isGameClose() {
        return gameClose;
    }

    public List<Point> getSnakeBody() {
        return snakeBody;
    }

    public Point getFood() {
        return food;
    }

    public int getScore() {
        return score;
    }

    public void increaseScore() {
        this.score += 10;
    }

    public void updateSnake() {
        Point head = snakeBody.get(snakeBody.size() - 1);
        int nextX = head.x;
        int nextY = head.y;

        switch (direction) {
            case "left":
                nextX -= SNAKE_BLOCK_SIZE;
                break;
            case "right":
                nextX += SNAKE_BLOCK_SIZE;
                break;
            case "up":
                nextY -= SNAKE_BLOCK_SIZE;
                break;
            case "down":
                nextY += SNAKE_BLOCK_SIZE;
                break;
        }

        Point newHead = new Point(nextX, nextY);
        snakeBody.add(newHead);

        if (newHead.equals(food)) {
            playSound(eatSound);
            increaseScore();
            spawnFood();
        } else {
            snakeBody.remove(0);
        }

        // Collision detection with walls
        if (nextX < 0 || nextX >= SCREEN_WIDTH || nextY < 0 || nextY >= SCREEN_HEIGHT) {
            setGameOver(true);
        }

        // Collision detection with self
        for (int i = 0; i < snakeBody.size() - 1; i++) {
            if (snakeBody.get(i).equals(newHead)) {
                playSound(gameOverSound);
                setGameOver(true);
                break;
            }
        }
    }

    // --- Image manipulation methods --- 
    private Image rotateImage90(Image img) {
        return rotateImage(img, 90);
    }

    private Image rotateImage270(Image img) {
        return rotateImage(img, 270);
    }

    private Image rotateImage(Image img, double degrees) {
        BufferedImage buffered = toBufferedImage(img);
        AffineTransform transform = new AffineTransform();
        transform.rotate(Math.toRadians(degrees), buffered.getWidth()/2, buffered.getHeight()/2);
        return applyTransform(buffered, transform);
    }

    private Image flipImageHorizontal(Image img) {
        BufferedImage buffered = toBufferedImage(img);
        AffineTransform transform = AffineTransform.getScaleInstance(-1, 1);
        transform.translate(-buffered.getWidth(), 0);
        return applyTransform(buffered, transform);
    }

    private BufferedImage toBufferedImage(Image img) {
        if (img instanceof BufferedImage) {
            return (BufferedImage) img;
        }
        BufferedImage buffered = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = buffered.createGraphics();
        g2d.drawImage(img, 0, 0, null);
        g2d.dispose();
        return buffered;
    }

    private Image applyTransform(BufferedImage src, AffineTransform transform) {
        BufferedImage dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = dest.createGraphics();
        g2d.setTransform(transform);
        g2d.drawImage(src, 0, 0, null);
        g2d.dispose();
        return dest;
    }
}