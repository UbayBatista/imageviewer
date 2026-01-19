package software.ulpgc.imageviewer.architecture;

public class RotateCommand implements Command {

    private final ImagePresenter imagePresenter;
    private final Direction direction;

    public RotateCommand(ImagePresenter imagePresenter, Direction direction) {
        this.imagePresenter = imagePresenter;
        this.direction = direction;
    }

    @Override
    public void execute() {
        if (direction == Direction.Left) imagePresenter.rotateLeft();
        else imagePresenter.rotateRight();
    }

    public enum Direction {
        Left,
        Right
    }
}
