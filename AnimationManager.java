import javax.swing.*;
import java.util.List;

public class AnimationManager {

    public interface NodeStepListener {
        void onStep(Node node, int index);
    }

    /**
     * Animasi sequence node (visit order atau path).
     */
    public void animateNodeSequence(List<Node> sequence,
                                    int delayMillis,
                                    NodeStepListener listener,
                                    Runnable onComplete) {
        if (sequence == null || sequence.isEmpty()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        final int[] idx = {0};

        Timer timer = new Timer(delayMillis, e -> {
            if (idx[0] >= sequence.size()) {
                ((Timer) e.getSource()).stop();
                if (onComplete != null) {
                    onComplete.run();
                }
                return;
            }

            Node node = sequence.get(idx[0]);
            listener.onStep(node, idx[0]);
            idx[0]++;
        });
        timer.start();
    }
}
