package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.application.FileImageStore;
import software.ulpgc.imageviewer.architecture.*;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

public class Main {
    private static File root;

    public static void main(String[] args) throws IOException {
        root = new File("images");
        ImageStore store = new FileImageStore(root);
        ImageProvider imageProvider = ImageProvider.with(store.images());
        SwingImageDisplay imageDisplay = new SwingImageDisplay();
        ImagePresenter imagePresenter = new ImagePresenter(imageDisplay);
        imagePresenter.show(imageProvider.first(Main::readImage, Main::readInfo));
        Desktop.create(imageDisplay)
                .put("next", new NextCommand(imagePresenter))
                .put("prev", new PrevCommand(imagePresenter))
                .put("rotate-left", new RotateCommand(imagePresenter, RotateCommand.Direction.Left))
                .put("rotate-right", new RotateCommand(imagePresenter, RotateCommand.Direction.Right))
                .put("info", new InfoCommand(imagePresenter))
                .setVisible(true);
    }

    private static byte[] readImage(String id) {
        try {
            return Files.readAllBytes(new File(root, id).toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Image.Info readInfo(String id) {
        try {
            File file = new File(root, id);
            Path path = file.toPath();
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);

            return new Image.Info(
                    file.getName(),
                    attrs.lastModifiedTime().toString().substring(0, 10),
                    file.length()
            );
        } catch (Exception e) {
            return new Image.Info(id, "unknown", 0);
        }
    }


}
