package software.ulpgc.imageviewer.architecture;

public class InfoCommand implements Command {

    private final ImagePresenter imagePresenter;

    public InfoCommand(ImagePresenter imagePresenter) {
        this.imagePresenter = imagePresenter;
    }

    @Override
    public void execute() {
        imagePresenter.showInfo();
    }
}
