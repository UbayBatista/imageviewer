package software.ulpgc.imageviewer.architecture;

public interface ImageDisplay {

    void paint(Paint... paints);

    int width();

    void on(Shift shift);
    void on(Released released);

    void notify(String message);

    public record Paint(byte[] bitmap, int offset, int rotation) {}

    interface Shift {
        void offset(int value);
    }

    interface Released {
        void offset(int value);
    }



}
