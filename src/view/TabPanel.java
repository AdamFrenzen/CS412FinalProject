package view;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public abstract class TabPanel extends JPanel {
    protected TabPanel() {
        super(new BorderLayout());
    }

    public void addShownListener(Runnable listener) {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                listener.run();
            }
        });
    }
}
