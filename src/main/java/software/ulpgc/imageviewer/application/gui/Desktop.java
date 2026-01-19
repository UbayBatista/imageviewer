package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.Command;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static java.awt.BorderLayout.SOUTH;
import static java.awt.FlowLayout.CENTER;

public class Desktop extends JFrame {
    private final Map<String, Command> commands;

    public static Desktop create(SwingImageDisplay imageDisplay) throws IOException {
        return new Desktop(imageDisplay);
    }

    private Desktop(SwingImageDisplay imageDisplay) throws HeadlessException {
        this.commands = new HashMap<>();

        this.setTitle("Image Viewer");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.setLocationRelativeTo(null);

        this.setLayout(new BorderLayout());
        this.getContentPane().add(imageDisplay);
        this.createToolbar();

        this.addKeyListener(createKeyListener());
        this.setFocusable(true);
        this.requestFocusInWindow();
    }

    private void createToolbar() {
        this.getContentPane().add(toolbar(), SOUTH);
    }

    private JPanel toolbar() {
        JPanel panel = new JPanel(new FlowLayout(CENTER));
        panel.add(button("< Prev", "prev"));
        panel.add(button("↺ Left", "rotate-left"));
        panel.add(button("Info", "info"));
        panel.add(button("Right ↻", "rotate-right"));
        panel.add(button("Next >", "next"));
        return panel;
    }

    private JButton button(String label, String commandId) {
        JButton button = new JButton(label);
        button.addActionListener(e -> {
            Command command = commands.get(commandId);
            if (command != null) {
                command.execute();
            }
        });
        return button;
    }

    public Desktop put(String name, Command command) {
        commands.put(name, command);
        return this;
    }

    private KeyAdapter createKeyListener() {
        return new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> commands.get("prev").execute();
                    case KeyEvent.VK_RIGHT -> commands.get("next").execute();
                    case KeyEvent.VK_I -> commands.get("info").execute();
                    case KeyEvent.VK_R -> commands.get("rotate-right").execute();
                    case KeyEvent.VK_L -> commands.get("rotate-left").execute();
                }
            }
        };
    }
}


