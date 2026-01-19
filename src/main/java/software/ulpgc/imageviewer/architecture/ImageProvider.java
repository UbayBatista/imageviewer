package software.ulpgc.imageviewer.architecture;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public class ImageProvider {
    private final List<String> images;

    private ImageProvider(Stream<String> images) {
        this.images = images.toList();
    }

    public static ImageProvider with(Stream<String> images) {
        return new ImageProvider(images);
    }

    public Image first(Function<String, byte[]> loader, Function<String, Image.Info> infoLoader) {
        return load(0, loader, infoLoader);
    }

    private Image load(int index, Function<String, byte[]> loader, Function<String, Image.Info> infoLoader) {
        return new Image() {
            private final int size = images.size();
            private byte[] bitmap;
            private Info info;

            @Override
            public String id() {
                return images.get(index);
            }

            @Override
            public byte[] bitmap() {
                if (bitmap == null) bitmap = loader.apply(images.get(index));
                return bitmap;
            }

            @Override
            public Info info() {
                if (info == null) info = infoLoader.apply(id());
                return info;
            }

            @Override
            public Image next() {
                return index == size - 1 ? load(0, loader, infoLoader) : load(index + 1, loader, infoLoader);
            }

            @Override
            public Image previous() {
                return index == 0 ? load(size - 1, loader, infoLoader) : load(index - 1, loader, infoLoader);
            }
        };
    }
}
