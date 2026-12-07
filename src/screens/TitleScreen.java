package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import fazbearflow.FazbearFlowGame;
import core.I18n;

public class TitleScreen extends BaseScreen {

    private static final float[] BTN_LOGIN = {129, 475, 304, 52};
    private static final float[] BTN_REGISTER = {132, 561, 299, 54};
    private final TextButton langBtn, exitBtn;

    public TitleScreen(FazbearFlowGame game) {
        super(game);
        hot(BTN_LOGIN, () -> { click(); game.nav.push(new LoginScreen(game, null)); });
        hot(BTN_REGISTER, () -> { click(); game.nav.push(new RegisterScreen(game)); });
        exitBtn = place(ui.button(tr("exit"), ui.sketch, () -> Gdx.app.exit()), 14, 14, 110, 44);
        langBtn = place(ui.button("ES", ui.sketch, () -> {
            click();
            I18n.setLanguage(I18n.isEnglish() ? "es" : "en");
            refresh();
        }), 430, 14, 96, 44);
        refresh();
    }

    private void hot(float[] r, Runnable action) { place(ui.hotspot(action), r[0] - 8, r[1] - 6, r[2] + 16, r[3] + 12); }

    private void refresh() {
        langBtn.setText(I18n.isEnglish() ? "EN" : "ES");
        exitBtn.setText(tr("exit"));
    }

    @Override protected String background() { return "bg/title_clean.png"; }

    @Override protected String music() { return "menu"; }

    @Override protected void onShow() { refresh(); }

    @Override protected void onBack() { Gdx.app.exit(); }

    @Override
    protected void drawFront(float delta) {
        pillText(tr("login"), BTN_LOGIN, PILL_TEXT_SCALE, Color.WHITE);
        pillText(tr("register"), BTN_REGISTER, PILL_TEXT_SCALE, Color.WHITE);
        text("v1.0", 0.4f, 0, 935, 528, Align.right, new Color(1, 1, 1, 0.4f));
    }
}
