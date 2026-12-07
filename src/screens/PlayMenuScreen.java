package screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.FileManager;
import data.SaveSlot;
import data.Session;
import levels.BaseLevel;
import ui.Modal;

import java.text.SimpleDateFormat;
import java.util.Date;

public class PlayMenuScreen extends BaseScreen {

    private enum Mode { CONTINUE, DELETE, NEW }

    private Mode mode = Mode.CONTINUE;
    private SaveSlot[] slots;
    private final TextButton newBtn, contBtn, delBtn;
    private final Button[] cards = new Button[FileManager.MAX_SLOTS];
    private final com.badlogic.gdx.graphics.Texture avatarRing;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yy HH:mm");

    public PlayMenuScreen(FazbearFlowGame game) {
        super(game);
        avatarRing = ui.circle(128, new Color(0x2A0C17ff), new Color(0xD86A8Fff));
        place(ui.button("◀", ui.wine, () -> { click(); game.nav.pop(); }), 10, 30, 54, 44);
        newBtn = place(ui.button("", ui.wineBig, this::newGame), 40, 180, 460, 54);
        contBtn = place(ui.button("", ui.wine, () -> { click(); mode = Mode.CONTINUE; refreshModes(); }), 40, 244, 226, 48);
        delBtn = place(ui.button("", ui.wine, () -> { click(); mode = Mode.DELETE; refreshModes(); }), 274, 244, 226, 48);
        for (int i = 0; i < cards.length; i++) {
            final int idx = i + 1;
            cards[i] = place(ui.hotspot(() -> pick(idx)), CARD_X, cardY(i), CARD_W, CARD_H);
        }
        reload();
    }

    private static final float CARD_X = 40, CARD_W = 460, CARD_H = 160;

    private float cardY(int i) { return 334 + i * 176; }

    private void refreshModes() {
        contBtn.setStyle(mode == Mode.CONTINUE ? ui.wineOn : ui.wine);
        delBtn.setStyle(mode == Mode.DELETE ? ui.wineOn : ui.wine);
    }

    private void reload() {
        slots = game.session().loadSlots();
        newBtn.setText(tr("newGame"));
        contBtn.setText(tr("continue"));
        delBtn.setText(tr("deleteGame"));
        refreshModes();
    }

    @Override protected void onShow() { reload(); }

    @Override protected String background() { return "bg/play.png"; }

    @Override protected String music() { return game.session().prefs.menuTrack; }

    private void newGame() {
        click();
        Session s = game.session();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) {
                SaveSlot slot = s.createSlot(i + 1);
                s.setSlot(slot);
                game.nav.push(new MapScreen(game));
                return;
            }
        }
        game.audio.play("fail");
        new Modal(ui, tr("slotsFull"), tr("yes"), () -> { mode = Mode.DELETE; refreshModes(); }, tr("no"), null).show(stage);
    }

    private void pick(int index) {
        SaveSlot slot = slots[index - 1];
        if (slot == null) {
            if (mode == Mode.CONTINUE) { game.messages.push(tr("empty")); }
            return;
        }
        click();
        if (mode == Mode.DELETE) {
            new Modal(ui, I18n.f("confirmDelete", index), tr("yes"), () -> {
                game.session().deleteSlot(index);
                game.messages.push(tr("deleted"));
                game.audio.play("undo");
                reload();
            }, tr("no"), null).show(stage);
        } else {
            game.session().setSlot(slot);
            game.nav.push(new MapScreen(game));
        }
    }

    @Override
    protected void drawBehind(float delta) {
        bigTitle(tr("play"), 1.6f, 33, 400);
        ui.panelPink.draw(batch, 24, H - 163 - 742, 492, 742);
        String head = mode == Mode.DELETE ? tr("pickSlotDelete") : tr("pickSlotContinue");
        text(head, 0.5f, 0, 306, W, CENTER, mode == Mode.DELETE ? new Color(1f, 0.45f, 0.45f, 1f) : Ui.ROSE);
        boolean any = false;
        for (int i = 0; i < slots.length; i++) {
            SaveSlot s = slots[i];
            float y = cardY(i);
            ui.rowWine.draw(batch, CARD_X, H - y - CARD_H, CARD_W, CARD_H);
            if (s == null) {
                text(tr("slot") + " " + (i + 1), 0.6f, CARD_X + 22, y + 20, 380, LEFT, new Color(1, 1, 1, 0.5f));
                text(tr("empty"), 0.55f, CARD_X, y + 82, CARD_W, CENTER, new Color(1, 1, 1, 0.4f));
                continue;
            }
            any = true;
            int lvl = s.levelReached();
            drawTex(avatarRing, CARD_X + CARD_W - 120, y + 26, 104, 104);
            drawTex(assets.avatar(game.session().profile.avatar), CARD_X + CARD_W - 112, y + 34, 88, 88);
            text(tr("slot") + " " + (i + 1), 0.7f, CARD_X + 22, y + 18, 300, LEFT, Ui.SKETCH_GOLD);
            text(tr("created") + ": " + fmt.format(new Date(s.createdAt)), 0.42f, CARD_X + 22, y + 56, 300, LEFT, Color.WHITE);
            text(tr("night") + " " + lvl + (s.gameCompleted ? " *" : "") + "   " + tr("pts") + " " + s.totalScore(),
                    0.5f, CARD_X + 22, y + 84, 300, LEFT, Ui.ROSE);
            text(tr("time") + " " + BaseLevel.clock((int) s.secondsPlayed), 0.42f, CARD_X + 22, y + 116, 300, LEFT, new Color(1, 1, 1, 0.75f));
            if (mode == Mode.DELETE) {
                float a = 0.25f + 0.2f * (float) Math.sin(time * 6);
                plate(CARD_X + 12, y, CARD_W - 24, 4, new Color(1, 0.3f, 0.3f, a + 0.4f));
            }
        }
        if (!any) text(tr("noSaves"), 0.45f, 0, 862, W, CENTER, new Color(1, 1, 1, 0.7f));
    }
}
