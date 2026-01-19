package software.ulpgc.imageviewer.architecture;

import software.ulpgc.imageviewer.architecture.ImageDisplay.Paint;

public class ImagePresenter {
    private final ImageDisplay display;
    private Image image;
    private int rotation = 0;

    public ImagePresenter(ImageDisplay display) {
        this.display = display;
        this.display.on((ImageDisplay.Shift) offset -> {
            display.paint(
                    new Paint(image.bitmap(), offset, rotation),
                    new Paint(
                            offset < 0 ? image.next().bitmap() : image.previous().bitmap(),
                            offset < 0 ? display.width() + offset : offset - display.width(),
                            0)
            );
        });
        this.display.on((ImageDisplay.Released) offset -> {
            if (Math.abs(offset) * 2 > display.width()) {
                image = offset < 0 ? image.next() : image.previous();
                rotation = 0;
            }
            display.paint(new Paint(image.bitmap(), 0, rotation));
        });
    }

    private void released(int offset) {

    }

    public void show(Image image) {
        this.image = image;
        this.rotation = 0;
        this.display.paint(new Paint(image.bitmap(), 0, rotation));
    }

    public Image image() {
        return image;
    }

    public void showInfo() {
        Image.Info info = image.info();
        String content = "Name: " + info.name() + "\n" +
                         "Date: " + info.date() + "\n" +
                         "Size: " + (info.size() / 1024) + " KB";
        display.notify(content);
    }

    public void rotateLeft() {
        this.rotation = (this.rotation - 90) % 360;
        repaint();
    }

    public void rotateRight() {
        this.rotation = (this.rotation + 90) % 360;
        repaint();
    }

    private void repaint() {
        this.display.paint(new Paint(image.bitmap(), 0, rotation));
    }

}
