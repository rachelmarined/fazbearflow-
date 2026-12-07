package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.utils.Align;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.Session;
import data.UserManager;

public class LoginScreen extends BaseScreen {

    private static final float[] BAR_USER = {124, 305, 283, 34};
    private static final float[] BAR_PASS = {124, 410, 283, 36};
    private static final float[] BAR_SHOW = {159, 464, 213, 27};
    private static final float[] BTN_LOGIN = {107, 697, 314, 51};
    private static final float[] BTN_REGISTER = {108, 802, 315, 51};

    private final TextField user, pass;
    private final Label error;
    private boolean showPass;

    public LoginScreen(FazbearFlowGame game, String prefillUser) {
        super(game);
        TextField.TextFieldStyle st = new TextField.TextFieldStyle(ui.field);
        BaseDrawable pad = new BaseDrawable();
        pad.setLeftWidth(16); pad.setRightWidth(16);
        st.background = pad;
        st.focusedBackground = pad;
        user = place(new TextField(prefillUser == null ? "" : prefillUser, st), BAR_USER[0], BAR_USER[1], BAR_USER[2], BAR_USER[3]);
        pass = place(new TextField("", st), BAR_PASS[0], BAR_PASS[1], BAR_PASS[2], BAR_PASS[3]);
        pass.setPasswordMode(true);
        pass.setPasswordCharacter('*');
        pass.setTextFieldListener((f, c) -> { if (c == '\r' || c == '\n') doLogin(); });
        user.setTextFieldListener((f, c) -> { if (c == '\r' || c == '\n') stage.setKeyboardFocus(pass); });

        hot(BAR_SHOW, () -> {
            click();
            showPass = !showPass;
            pass.setPasswordMode(!showPass);
        });

        error = place(ui.label("", 0.48f, Ui.RED), 112, 510, 316, 120);
        error.setAlignment(Align.top);
        error.setWrap(true);

        hot(BTN_LOGIN, this::doLogin);
        hot(BTN_REGISTER, () -> { click(); game.nav.replace(new RegisterScreen(game)); });
        place(ui.button("◀", ui.sketch, () -> { click(); game.nav.pop(); }), 14, 14, 64, 44);
        place(ui.button(tr("exit"), ui.sketch, () -> Gdx.app.exit()), 416, 14, 110, 44);
    }

    private void hot(float[] r, Runnable action) { place(ui.hotspot(action), r[0] - 6, r[1] - 6, r[2] + 12, r[3] + 12); }

    @Override protected String background() { return "bg/login_clean.png"; }

    @Override protected String music() { return "menu"; }

    @Override protected void onShow() {
        stage.setKeyboardFocus(user.getText().isEmpty() ? user : pass);
    }

    private void doLogin() {
        click();
        String u = user.getText().trim();
        String p = pass.getText();
        switch (UserManager.checkLogin(u, p)) {
            case EMPTY_FIELDS: fail("err.empty"); return;
            case USER_NOT_FOUND: fail("err.noUser"); return;
            case WRONG_PASSWORD: fail("err.wrongPass"); return;
            case CORRUPT: fail("err.corrupt"); return;
            default: break;
        }
        Session s = UserManager.openSession(u);
        if (s == null) { fail("err.corrupt"); return; }
        game.login(s);
        game.nav.reset(new MainMenuScreen(game));
    }

    private void fail(String key) {
        game.audio.play("fail");
        error.setText(I18n.t(key));
    }

    @Override
    protected void drawFront(float delta) {
        neonTitle(tr("login"), 1.25f, 108, W - 40);
        textShadow(tr("user"), 0.6f, BAR_USER[0] + 4, BAR_USER[1] - 30, 290, LEFT, Color.WHITE);
        textShadow(tr("password"), 0.6f, BAR_PASS[0] + 4, BAR_PASS[1] - 30, 290, LEFT, Color.WHITE);
        pillText(showPass ? tr("hidePass") : tr("showPass"), BAR_SHOW, 0.45f, Color.WHITE);
        pillText(tr("login"), BTN_LOGIN, PILL_TEXT_SCALE, Color.WHITE);
        pillText(tr("register"), BTN_REGISTER, PILL_TEXT_SCALE, Color.WHITE);
    }
}
