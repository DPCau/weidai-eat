import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class KeyInputHandler extends KeyAdapter {
    private GamePanel gamePanel;

    public KeyInputHandler(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // Map keys to directions
        switch (key) {
            case KeyEvent.VK_LEFT:
                if (!gamePanel.getDirection().equals("right")) {
                    gamePanel.changeDirection("left");
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (!gamePanel.getDirection().equals("left")) {
                    gamePanel.changeDirection("right");
                }
                break;
            case KeyEvent.VK_UP:
                if (!gamePanel.getDirection().equals("down")) {
                    gamePanel.changeDirection("up");
                }
                break;
            case KeyEvent.VK_DOWN:
                if (!gamePanel.getDirection().equals("up")) {
                    gamePanel.changeDirection("down");
                }
                break;
            case KeyEvent.VK_Q:
                System.exit(0);
                break;
            case KeyEvent.VK_C:
                if (gamePanel.isGameClose()) {
                    gamePanel.resetGame();
                    gamePanel.repaint();
                }
                break;
        }
    }
}