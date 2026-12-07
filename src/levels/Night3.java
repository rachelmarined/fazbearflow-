package levels;

public class Night3 extends BaseLevel {

    public Night3() {
        pair("plushtrap", 0, 0, 3, 0, 0x9C9A2E);
        pair("nbonnie", 0, 2, 3, 3, 0x6F98B8);
        pair("nfoxy", 0, 4, 4, 2, 0xC0603A);
        pair("nchica", 1, 4, 2, 3, 0xFFB020);
        pair("nbb", 0, 5, 5, 5, 0xFF4A1A);
        pair("ncupcake", 0, 6, 6, 5, 0xE040E0);
        pair("nfreddy", 4, 3, 5, 1, 0xE8E8E8);
        frame = new float[]{16, 186, 510, 476};
        boardGrid = new float[]{76.5f, 60.5f, 863, 799.5f};
        boardPlace = new float[]{10, 190, 518, 487};
        timerPos = new float[]{281, 150};
        pauseBtn = new float[]{72, 70};
        restartBtn = new float[]{70, 145};
        gearBtn = new float[]{495, 72};
        puppetArea = new float[]{33, 797, 166, 74};
        buttonPatch = new float[]{26, 772};
        puppetSprite = new float[]{115, 888, 250};
        bubble = new float[]{240, 722, 290, 66};
        checkAngle = 17;
        checkUser = new float[]{178, 417};
        checkScore = new float[]{152, 435};
        checkDate = new float[]{432, 475};
    }

    @Override public int night() { return 3; }
    @Override public int size() { return 7; }
    @Override public int timeLimit() { return 90; }
    @Override public int hints() { return 1; }
    @Override public int allowedFails() { return 2; }
    @Override public boolean requireFullBoard() { return true; }
    @Override public PuppetMode puppetMode() { return PuppetMode.BUTTON; }
    @Override public HintStyle hintStyle() { return HintStyle.HIGHLIGHT; }
    @Override public JumpVideo[] jumpVideos() {
        return new JumpVideo[]{
            new JumpVideo("jumps/video/n3_nchica/", 30, "nchicavideo", 0.42f, 0.6f, true, 1.05f),
            new JumpVideo("jumps/video/n3_nbonnie/", 28, "nbonnievideo", 0.52f, 0.58f, true, 1.0f)
        };
    }
    @Override public String[] jumpscares() { return new String[0]; }
}
