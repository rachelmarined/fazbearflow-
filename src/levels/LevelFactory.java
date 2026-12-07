package levels;

public final class LevelFactory {
    public static final int COUNT = 5;

    private LevelFactory() { }

    public static BaseLevel create(int night) {
        switch (night) {
            case 1: return new Night1();
            case 2: return new Night2();
            case 3: return new Night3();
            case 4: return new Night4();
            default: return new Night5();
        }
    }
}
