package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.Canvas;
import software.ulpgc.imageviewer.architecture.ImageDisplay;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SwingImageDisplay extends JPanel implements ImageDisplay {
    private Shift shift;
    private Released released;
    private Paint[] paints;

    public SwingImageDisplay() {
        MouseAdapter mouseAdapter = new MouseAdapter();
        this.addMouseListener(mouseAdapter);
        this.addMouseMotionListener(mouseAdapter);
    }

    @Override
    public void paint(Paint... paints) {
        this.paints = paints;
        this.repaint();
    }

    @Override
    public int width() {
        return this.getWidth();
    }

    private final Map<Integer, BufferedImage> images = new HashMap<>();
    private BufferedImage toBufferedImage(byte[] bitmap) {
        return images.computeIfAbsent(Arrays.hashCode(bitmap), _ -> read(bitmap));
    }

    private BufferedImage read(byte[] bitmap) {
        try (InputStream is = new ByteArrayInputStream(bitmap)) {
            return ImageIO.read(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void paint(Graphics g) {
        clearBackground(g);
        for (Paint paint : paints) {
            drawImage(g, paint);
        }
    }

    private void clearBackground(Graphics g) {
        g.setColor(Color.GRAY);
        g.fillRect(0,0,this.getWidth(), this.getHeight());
    }

    private void drawImage(Graphics g, Paint paint) {
        BufferedImage bitmap = toBufferedImage(paint.bitmap());
        ViewPort viewPort = ViewPort.calculate(this.getWidth(),
                this.getHeight(),
                bitmap,
                paint.rotation(),
                paint.offset());

        drawRotated(g, bitmap, viewPort, paint.rotation());
    }

    private void drawRotated(Graphics g, BufferedImage bitmap, ViewPort viewPort, int rotation) {
        Graphics2D g2d = (Graphics2D) g;
        AffineTransform original = g2d.getTransform();

        g2d.translate(viewPort.xCenter(), viewPort.yCenter());
        g2d.rotate(Math.toRadians(rotation));

        g2d.drawImage(bitmap, -viewPort.width() / 2, -viewPort.height() / 2, viewPort.width(), viewPort.height(), null);
        g2d.setTransform(original);
    }

    private record ViewPort(int xCenter, int yCenter, int width, int height) {
        static ViewPort calculate(int componentWidth, int componentHeight, BufferedImage bitmap, int rotation, int offset) {
            boolean isVertical = Math.abs(rotation) % 180 != 0;

            int targetWidth = isVertical ? bitmap.getHeight() : bitmap.getWidth();
            int targetHeight = isVertical ? bitmap.getWidth() : bitmap.getHeight();

            Canvas canvas = Canvas.ofSize(componentWidth, componentHeight)
                    .fit(targetWidth, targetHeight);

            int finalWidth = isVertical ? canvas.height() : canvas.width();
            int finalHeight = isVertical ? canvas.width() : canvas.height();

            return new ViewPort(
                    (componentWidth / 2) + offset,
                    componentHeight / 2,
                    finalWidth,
                    finalHeight
            );
        }
    }

    private class MouseAdapter implements MouseListener, MouseMotionListener {
        private int x;

        @Override
        public void mouseClicked(MouseEvent e) {

        }

        @Override
        public void mousePressed(MouseEvent e) {
            x =  e.getX();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            SwingImageDisplay.this.released.offset(e.getX() - x);
        }

        @Override
        public void mouseEntered(MouseEvent e) {

        }

        @Override
        public void mouseExited(MouseEvent e) {

        }

        @Override
        public void mouseDragged(MouseEvent e) {
            SwingImageDisplay.this.shift.offset(e.getX() - x);
        }

        @Override
        public void mouseMoved(MouseEvent e) {

        }
    }

    @Override
    public void on(Shift shift) {
        this.shift = shift;
    }

    @Override
    public void on(Released released) {
        this.released = released;
    }

    @Override
    public void notify(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
