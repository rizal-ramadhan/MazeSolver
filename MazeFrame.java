import javax.swing.*;
import java.awt.*;

public class MazeFrame extends JFrame {

    public MazeFrame() {
        setTitle("Maze Explorer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        MazePanel panel = new MazePanel();
        add(panel, BorderLayout.CENTER);
    }
}
