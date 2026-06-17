package com.tigerhunting.view;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Optional lightweight particle burst on victory.
 */
public class ConfettiEffect {

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private Timer timer;
    private JPanel host;

    public void burst(JPanel panel) {
        this.host = panel;
        particles.clear();
        for (int i = 0; i < 80; i++) {
            particles.add(new Particle(
                    panel.getWidth() / 2.0,
                    panel.getHeight() / 3.0,
                    (random.nextDouble() - 0.5) * 8,
                    random.nextDouble() * -6 - 2,
                    new Color(random.nextInt(256), random.nextInt(128), random.nextInt(80))));
        }
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(16, e -> {
            for (Particle p : particles) {
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.15;
            }
            if (host != null) {
                host.repaint();
            }
        });
        timer.start();
        Timer stop = new Timer(2500, e -> {
            timer.stop();
            particles.clear();
            if (host != null) {
                host.repaint();
            }
        });
        stop.setRepeats(false);
        stop.start();
    }

    public void paint(Graphics g) {
        if (particles.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        for (Particle p : particles) {
            g2.setColor(p.color);
            g2.fillOval((int) p.x, (int) p.y, 6, 6);
        }
        g2.dispose();
    }

    private static final class Particle {
        double x;
        double y;
        double vx;
        double vy;
        Color color;

        Particle(double x, double y, double vx, double vy, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.color = color;
        }
    }
}
