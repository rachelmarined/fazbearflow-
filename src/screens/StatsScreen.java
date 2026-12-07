package screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.FileManager;
import data.HistoryEntry;
import data.Session;
import data.UserProfile;
import data.UserStats;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class StatsScreen extends BaseScreen {

    private enum Tab { MINE, HISTORY, RANKING }

    private static final float CW = 460;
    private static final float CH = 340;

    private Tab tab = Tab.MINE;
    private final TabletFrame frame;
    private final Table content = new Table();
    private final TextButton backBtn;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yy HH:mm");

    public StatsScreen(FazbearFlowGame game) {
        super(game);
        content.top();
        frame = new TabletFrame(this, content, "stats", this::changeTab);
        backBtn = frame.back;
    }

    private void changeTab(int dir) {
        tab = Tab.values()[(tab.ordinal() + dir + Tab.values().length) % Tab.values().length];
        build();
    }

    @Override protected String background() { return "bg/menu.png"; }

    @Override protected String music() { return game.session().prefs.menuTrack; }

    @Override protected void onShow() { build(); }

    private void build() {
        backBtn.setText("◀");
        String[] keys = {"tab.mine", "tab.history", "tab.ranking"};
        frame.setName(tr(keys[tab.ordinal()]), tab.ordinal() + 1, keys.length);
        frame.scroll.setScrollY(0);
        frame.scroll.setScrollingDisabled(true, tab == Tab.HISTORY);
        stage.setScrollFocus(frame.scroll);
        content.clear();
        switch (tab) {
            case MINE: buildMine(); break;
            case HISTORY: buildHistory(); break;
            default: buildRanking(); break;
        }
    }

    static String duration(long secs) {
        long h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
    }

    private void buildMine() {
        Session s = game.session();
        UserStats st = s.stats;
        int wins = 0, losses = 0;
        synchronized (s) {
            for (HistoryEntry h : st.history) {
                if (h.won) wins++;
                else if (!"RESTART".equals(h.result)) losses++;
            }
        }
        Table t = content;
        Table head = new Table();
        Stack av = new Stack();
        av.add(new Image(ui.circle(84, new Color(0, 0, 0, 0.6f), Ui.T_GREEN_DIM)));
        av.add(new Container<>(new Image(assets.avatar(s.profile.avatar))).size(70, 70));
        head.add(av).size(84, 84).padRight(16);
        Table nm = new Table();
        nm.add(ui.label(s.profile.displayName(), 0.7f, Ui.T_GREEN)).left().row();
        nm.add(ui.label(s.profile.fullName, 0.4f, new Color(0.49f, 0.95f, 0.35f, 0.65f))).left().row();
        head.add(nm).left();
        t.add(head).colspan(2).left().padTop(8).padBottom(18).row();

        String[][] rows = {
                {"st.games", String.valueOf(st.gamesPlayed)},
                {"st.attempts", String.valueOf(st.levelsPlayed)},
                {"st.completed", String.valueOf(st.levelsCompleted)},
                {"st.wins", wins + " / " + losses},
                {"st.avg", duration(Math.round(st.averageLevelSeconds()))},
                {"st.total", duration(st.totalSeconds)},
                {"st.score", String.valueOf(s.profile.generalScore)}};
        for (int i = 0; i < rows.length; i++) {
            boolean score = i == rows.length - 1;
            Table r = new Table();
            r.setBackground(ui.rowConsole);
            r.add(ui.label(tr(rows[i][0]), 0.45f, Ui.T_GREEN_DIM)).expandX().left().padLeft(14);
            r.add(ui.label(rows[i][1], score ? 0.65f : 0.55f, score ? Ui.T_GREEN_HI : Ui.T_GREEN)).right().padRight(14);
            t.add(r).width(CW - 20).height(score ? 62 : 52).pad(4).row();
        }
    }

    private void buildHistory() {
        Session s = game.session();
        List<HistoryEntry> list;
        synchronized (s) { list = new ArrayList<>(s.stats.history); }
        Table t = content;
        if (list.isEmpty()) {
            Label l = ui.label(tr("noHistory"), 0.5f, Ui.T_GREEN);
            l.setWrap(true);
            l.setAlignment(Align.center);
            t.add(l).width(CW - 40).padTop(60).row();
            return;
        }
        Table rows = new Table();
        rows.top();
        rows.add(hdr(tr("date"))).width(130);
        rows.add(hdr(tr("night"))).width(70);
        rows.add(hdr(tr("result"))).width(100);
        rows.add(hdr(tr("pts"))).width(70);
        rows.add(hdr(tr("time"))).width(70).row();
        for (int i = list.size() - 1; i >= 0; i--) {
            HistoryEntry h = list.get(i);
            Color c = h.won ? Ui.T_GREEN_HI : new Color(1f, 0.55f, 0.55f, 1f);
            rows.add(ui.label(fmt.format(new Date(h.date)), 0.36f, Ui.T_GREEN)).left().height(34);
            rows.add(ui.label(String.valueOf(h.night), 0.45f, Ui.T_GREEN)).center();
            rows.add(ui.label(I18n.t("res." + h.result), 0.4f, c)).center();
            rows.add(ui.label(String.valueOf(h.score), 0.42f, Ui.T_GREEN_HI)).center();
            rows.add(ui.label(duration(h.seconds), 0.4f, Ui.T_GREEN)).center().row();
        }
        ScrollPane pane = new ScrollPane(rows, new ScrollPane.ScrollPaneStyle());
        pane.setFadeScrollBars(false);
        pane.setScrollingDisabled(true, false);
        t.add(pane).width(CW).height(CH - 10).top();
        stage.setScrollFocus(pane);
    }

    private Label hdr(String s) {
        Label l = ui.label(s, 0.4f, Ui.T_GREEN_DIM);
        l.setAlignment(Align.center);
        return l;
    }

    private void buildRanking() {
        Session s = game.session();
        s.saveProfile();
        List<UserProfile> all = FileManager.allProfiles();
        sortByScore(all, 0, all.size() - 1);
        Table t = content;
        t.add(ui.label(tr("rankTitle"), 0.6f, Ui.T_GREEN_HI)).colspan(4).padTop(4).padBottom(10).row();
        if (all.isEmpty()) {
            t.add(ui.label(tr("noPlayers"), 0.5f, Ui.T_GREEN)).colspan(4).row();
            return;
        }
        int me = -1;
        for (int i = 0; i < all.size(); i++) if (all.get(i).username.equalsIgnoreCase(s.username())) me = i;
        for (int i = 0; i < Math.min(10, all.size()); i++) {
            UserProfile p = all.get(i);
            boolean mine = i == me;
            Table r = new Table();
            r.setBackground(mine ? ui.rowConsoleHi : ui.rowConsole);
            Color medal = i == 0 ? Ui.T_GREEN_HI : i == 1 ? new Color(0.8f, 0.85f, 0.9f, 1) : i == 2 ? new Color(0.85f, 0.55f, 0.3f, 1) : Ui.T_GREEN;
            r.add(ui.label("#" + (i + 1), 0.55f, medal)).width(60).padLeft(10);
            r.add(new Image(assets.avatar(p.avatar))).size(40, 40).padRight(10);
            r.add(ui.label(p.displayName(), 0.5f, mine ? Ui.T_GREEN : Ui.T_GREEN)).expandX().left();
            r.add(ui.label(String.valueOf(p.generalScore), 0.55f, Ui.T_GREEN_HI)).right().padRight(14);
            t.add(r).width(CW - 10).height(52).pad(3).row();
        }
        if (me >= 0) {
            t.add(ui.label(I18n.f("yourPos", me + 1, all.size()), 0.45f, Ui.T_GREEN)).padTop(12).row();
        }
    }

    static void sortByScore(List<UserProfile> list, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        sortByScore(list, lo, mid);
        sortByScore(list, mid + 1, hi);
        List<UserProfile> merged = new ArrayList<>(hi - lo + 1);
        int i = lo, j = mid + 1;
        while (i <= mid && j <= hi) merged.add(list.get(i).generalScore >= list.get(j).generalScore ? list.get(i++) : list.get(j++));
        while (i <= mid) merged.add(list.get(i++));
        while (j <= hi) merged.add(list.get(j++));
        for (int k = 0; k < merged.size(); k++) list.set(lo + k, merged.get(k));
    }

    public void debugTab(int i) { tab = Tab.values()[i]; build(); }

    @Override
    protected void drawBehind(float delta) { frame.drawBehind(); }

    @Override
    protected void drawFront(float delta) { frame.drawFront(); }
}
