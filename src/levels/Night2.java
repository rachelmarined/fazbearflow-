package levels;

public class Night2 extends BaseLevel {

    public Night2() {
        pair("toyfreddy", 0, 1, 5, 0, 0xFF8A1E);
        pair("toybonnie", 0, 2, 0, 5, 0x2E9BFF);
        pair("toychica", 1, 5, 5, 1, 0xFFD02E);
        pair("puppet", 2, 3, 2, 5, 0xC9A8FF);
        pair("mangle", 2, 2, 3, 4, 0xFF7FC8);
        pair("bb", 3, 3, 4, 4, 0xFF5533);
        frame = new float[]{14, 196, 522, 474};
        boardGrid = new float[]{51, 49, 660.6f, 617};
        boardPlace = new float[]{14, 197, 521, 493};
        timerPos = new float[]{270, 137};
        pauseBtn = new float[]{63, 63};
        restartBtn = new float[]{63, 138};
        gearBtn = new float[]{485, 62};
        puppetArea = new float[]{50, 715, 130, 245};
        puppetSprite = puppetArea;
        bubble = new float[]{176, 704, 300, 78};
        checkAngle = 13;
        checkUser = new float[]{157, 413};
        checkScore = new float[]{133, 433};
        checkDate = new float[]{412, 445};
    }

    @Override public int night() { return 2; }
    @Override public int size() { return 6; }
    @Override public int timeLimit() { return 150; }
    @Override public int hints() { return 3; }
    @Override public int allowedFails() { return 3; }
    @Override public boolean requireFullBoard() { return true; }
    @Override public String background() { return "bg/night" + night() + "_nobubble.png"; }

    @Override public PuppetMode puppetMode() { return PuppetMode.BOX; }
    @Override public HintStyle hintStyle() { return HintStyle.GIVE; }
    @Override public JumpVideo[] jumpVideos() {
        return new JumpVideo[]{
            new JumpVideo("jumps/video/n2_foxy/", 27, "foxyvideo", 0.39f, 0.74f, false, 1.2f),
            new JumpVideo("jumps/video/n2_toychica/", 11, "toychicavideo", 0.5f, 0.74f, false, 0.75f)
        };
    }
    @Override public String[] jumpscares() {
        return new String[0];
    }
}
