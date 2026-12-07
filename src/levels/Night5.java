package levels;

public class Night5 extends BaseLevel {

    public Night5() {
        pair("gfreddy", 0, 8, 8, 0, 0xFF9A2E);
        pair("chica", 3, 1, 3, 8, 0xFF3FB0);
        pair("hippo", 2, 7, 3, 2, 0x9A4DFF);
        pair("roxy", 4, 1, 8, 3, 0xC8C8D8);
        pair("gfoxy", 4, 5, 8, 1, 0xD02850);
        pair("moon", 4, 6, 6, 3, 0x7A86A0);
        pair("sun", 5, 5, 6, 4, 0xFFD030);
        pair("monty", 6, 2, 8, 2, 0x40E050);
        pair("bonnie", 4, 8, 8, 8, 0x3AA0FF);
        frame = new float[]{12, 186, 526, 522};
        boardGrid = new float[]{64.5f, 65, 852, 848};
        timerPos = new float[]{292, 171};
        pauseBtn = new float[]{57, 50};
        restartBtn = new float[]{57, 133};
        gearBtn = new float[]{485, 53};
        puppetArea = new float[]{36, 797, 166, 74};
        buttonPatch = new float[]{27, 772};
        puppetSprite = new float[]{120, 898, 250};
        bubble = new float[]{242, 726, 288, 66};
        retryBtn = new float[]{265, 858};
        checkAngle = 16;
        checkUser = new float[]{155, 380};
        checkScore = new float[]{129, 401};
        checkDate = new float[]{431, 438};
    }

    @Override public int night() { return 5; }
    @Override public int size() { return 9; }
    @Override public int timeLimit() { return 45; }
    @Override public int hints() { return 0; }
    @Override public int allowedFails() { return 0; }
    @Override public boolean requireFullBoard() { return true; }
    @Override public PuppetMode puppetMode() { return PuppetMode.BUTTON; }
    @Override public HintStyle hintStyle() { return HintStyle.GIVE; }
    @Override public JumpVideo[] jumpVideos() {
        return new JumpVideo[]{
            new JumpVideo("jumps/video/n5_gfreddy/", 44, "gfreddyvideo", 0.46f, 0.58f, false, 1.45f),
            new JumpVideo("jumps/video/n5_moon/", 57, "moonvideo", 0.5f, 0.74f, false, 1.75f)
        };
    }
    @Override public String[] jumpscares() { return new String[0]; }
}
