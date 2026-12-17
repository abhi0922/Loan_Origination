
package com.lending.ui;

import javax.swing.*;
import java.awt.*;

public class SidebarPanel extends JPanel {

    public SidebarPanel(String[] menuItems) {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(220, 0));
        setBorder(
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );

        for (String item : menuItems) {

            JButton button = new JButton(item);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 40)
            );

            add(button);
            add(Box.createVerticalStrut(12));
        }
    }
}
