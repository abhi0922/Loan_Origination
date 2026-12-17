package com.lending.ui;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;

public class SwingTheme {

    public static void applyTheme() {

        FlatDarkLaf.setup();

        UIManager.put("defaultFont",
                new Font("Segoe UI", Font.PLAIN, 14));

        UIManager.put("Component.focusColor",
                new Color(25, 80, 160));

        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
    }
}