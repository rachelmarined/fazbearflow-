package levels;

public class Night4 extends BaseLevel {

    public Night4() {
        pair("bonbon", 1, 0, 1, 3, 0x3A7BFF);
        pair("baby", 1, 1, 7, 0, 0xE0242A);
        pair("ennard", 0, 3, 6, 6, 0xF0F0F0);
        pair("bonnet", 1, 5, 3, 2, 0xFF6FB0);
        pair("lolbit", 1, 6, 4, 2, 0xFFA020);
        pair("helpy", 3, 1, 7, 1, 0xB070FF);
        pair("ballora", 4, 5, 4, 7, 0x4848D8);
        pair("ffoxy", 4, 4, 7, 2, 0xB0304A);
        designedSolution = new int[][][]{
                {{1, 0}, {0, 0}, {0, 1}, {0, 2}, {1, 2}, {1, 3}},
                {{1, 1}, {2, 1}, {2, 0}, {3, 0}, {4, 0}, {5, 0}, {6, 0}, {7, 0}},
                {{0, 3}, {0, 4}, {0, 5}, {0, 6}, {0, 7}, {1, 7}, {2, 7}, {3, 7}, {3, 6}, {4, 6}, {5, 6}, {6, 6}},
                {{1, 5}, {1, 4}, {2, 4}, {2, 3}, {2, 2}, {3, 2}},
                {{1, 6}, {2, 6}, {2, 5}, {3, 5}, {3, 4}, {3, 3}, {4, 3}, {4, 2}},
                {{3, 1}, {4, 1}, {5, 1}, {6, 1}, {7, 1}},
                {{4, 5}, {5, 5}, {6, 5}, {6, 4}, {6, 3}, {7, 3}, {7, 4}, {7, 5}, {7, 6}, {7, 7}, {6, 7}, {5, 7}, {4, 7}},
                {{4, 4}, {5, 4}, {5, 3}, {5, 2}, {6, 2}, {7, 2}},
        };
        walls = new int[][]{
                {3, 2, 4, 2}, {4, 2, 5, 2}, {4, 3, 5, 3}, {3, 4, 4, 4}, {3, 5, 4, 5},
                {5, 3, 6, 3}, {5, 4, 6, 4}, {6, 4, 7, 4}, {6, 5, 7, 5}, {6, 6, 7, 6},
                {4, 1, 4, 2}, {4, 3, 4, 4}, {4, 5, 4, 6}, {5, 5, 5, 6}, {6, 5, 6, 6}, {5, 4, 5, 5}, {6, 6, 6, 7}};
        frame = new float[]{12, 186, 526, 522};
        boardGrid = new float[]{63, 64, 852, 846};
        timerPos = new float[]{288, 157};
        pauseBtn = new float[]{58, 55};
        restartBtn = new float[]{62, 145};
        gearBtn = new float[]{503, 53};
        puppetArea = new float[]{30, 680, 160, 280};
        puppetSprite = puppetArea;
        bubble = new float[]{186, 719, 304, 76};
        checkAngle = 15;
        checkUser = new float[]{165, 387};
        checkScore = new float[]{140, 408};
        checkDate = new float[]{426, 433};
    }

    @Override public int night() { return 4; }
    @Override public int size() { return 8; }
    @Override public int timeLimit() { return 60; }
    @Override public int hints() { return 1; }
    @Override public int allowedFails() { return 1; }
    @Override public boolean requireFullBoard() { return false; }
    @Override public String background() { return "bg/night" + night() + "_nobubble.png"; }

    @Override public PuppetMode puppetMode() { return PuppetMode.BOX; }
    @Override public HintStyle hintStyle() { return HintStyle.HIGHLIGHT; }
    @Override public String[] jumpscares() {
        return new String[]{"jumps/scary/n4_1"};
    }

    @Override public int[][] links() {
        return new int[][]{
                {1, 0, 1, 1}, {0, 3, 1, 3}, {3, 1, 3, 2},
                {7, 0, 7, 1}, {1, 5, 1, 6}, {4, 4, 4, 5}};
    }
}
