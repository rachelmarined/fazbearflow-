package levels;

public class Night1 extends BaseLevel {

    public Night1() {
        pair("freddy", 0, 0, 4, 1, 0xC8742A);
        pair("chica", 0, 2, 3, 1, 0xE8C233);
        pair("bonnie", 1, 2, 4, 2, 0x8A4DFF);
        pair("cupcake", 0, 4, 3, 3, 0xFF4FA3);
        pair("foxy", 1, 4, 4, 3, 0xE0303A);
        designedSolution = new int[][][]{
                {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {4, 1}},
                {{0, 2}, {0, 1}, {1, 1}, {2, 1}, {3, 1}},
                {{1, 2}, {2, 2}, {3, 2}, {4, 2}},
                {{0, 4}, {0, 3}, {1, 3}, {2, 3}, {3, 3}},
                {{1, 4}, {2, 4}, {3, 4}, {4, 4}, {4, 3}},
        };
        frame = new float[]{4, 186, 532, 510};
        boardGrid = new float[]{96, 81, 854, 787};
        boardPlace = new float[]{-7, 188, 548, 502};
        timerPos = null;
        pauseBtn = new float[]{55, 55};
        restartBtn = new float[]{55, 130};
        gearBtn = new float[]{478, 52};
        puppetArea = new float[]{28, 788, 166, 74};
        buttonPatch = new float[]{16, 760};
        puppetSprite = new float[]{108, 884, 250};
        bubble = new float[]{238, 722, 292, 66};
        checkAngle = 15;
        checkUser = new float[]{165, 423};
        checkScore = new float[]{140, 444};
        checkDate = new float[]{420, 466};
    }

    @Override public int night() { return 1; }
    @Override public int size() { return 5; }
    @Override public int timeLimit() { return 0; }
    @Override public int hints() { return -1; }
    @Override public int allowedFails() { return -1; }
    @Override public boolean requireFullBoard() { return true; }
    @Override public PuppetMode puppetMode() { return PuppetMode.BUTTON; }
    @Override public HintStyle hintStyle() { return HintStyle.GIVE; }
    @Override public JumpVideo[] jumpVideos() {
        return new JumpVideo[]{
            new JumpVideo("jumps/video/n1_freddy/", 17, "freddyvideo", 0.5f, 0.62f, true, 1.0f),
            new JumpVideo("jumps/video/n1_bonnie/", 20, "bonnievideo", 0.5f, 0.62f, true, 1.0f)
        };
    }
    @Override public String[] jumpscares() { return new String[0]; }
}
