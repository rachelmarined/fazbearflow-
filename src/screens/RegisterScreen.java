package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.PasswordUtil;
import data.UserManager;

public class RegisterScreen extends BaseScreen {

    private final TextField user, name, pass, confirm;
    private final Label error;
    private final Label[] checks = new Label[6];
    private final Image[] boxes = new Image[6];
    private static final float[] BTN_CREATE = {112, 704, 308, 52};
    private static final float[] BTN_LOGIN = {113, 812, 308, 52};
    private final TextButton showBtn;
    private boolean showPass;

    public RegisterScreen(FazbearFlowGame game) {
        super(game);
        float x = 82, w = 376;
        float y = 162;
        y = labelAt("user", x, y);
        user = place(new TextField("", ui.field), x, y, w, 40); y += 48;
        y = labelAt("fullName", x, y);
        name = place(new TextField("", ui.field), x, y, w, 40); y += 48;
        y = labelAt("password", x, y);
        pass = place(new TextField("", ui.field), x, y, w, 40); y += 48;
        y = labelAt("confirm", x, y);
        confirm = place(new TextField("", ui.field), x, y, w, 40); y += 50;
        pass.setPasswordMode(true); pass.setPasswordCharacter('*');
        confirm.setPasswordMode(true); confirm.setPasswordCharacter('*');

        showBtn = place(ui.button(tr("showPass"), ui.ghost, () -> {
            click();
            showPass = !showPass;
            pass.setPasswordMode(!showPass);
            confirm.setPasswordMode(!showPass);
            refreshTexts();
        }), 130, y, 280, 38);
        y += 46;

        checksTop = y - 6;
        for (int i = 0; i < checks.length; i++) {
            boxes[i] = place(new Image(ui.checkOff), x + 14, y + i * 25, 20, 20);
            checks[i] = place(ui.label("", 0.55f), x + 42, y + i * 25, w - 50, 22);
        }
        y += 6 * 25 + 4;
        error = place(ui.label("", 0.45f, Ui.RED), x, y, w, 40);
        error.setWrap(true);
        error.setAlignment(Align.center);

        TextField.TextFieldListener next = (f, c) -> {
            if (c == '\r' || c == '\n') {
                if (f == user) stage.setKeyboardFocus(name);
                else if (f == name) stage.setKeyboardFocus(pass);
                else if (f == pass) stage.setKeyboardFocus(confirm);
                else doRegister();
            }
            updateChecks();
        };
        user.setTextFieldListener(next);
        name.setTextFieldListener(next);
        pass.setTextFieldListener(next);
        confirm.setTextFieldListener(next);

        place(ui.hotspot(this::doRegister), BTN_CREATE[0] - 6, BTN_CREATE[1] - 6, BTN_CREATE[2] + 12, BTN_CREATE[3] + 12);
        place(ui.hotspot(() -> { click(); game.nav.replace(new LoginScreen(game, null)); }),
                BTN_LOGIN[0] - 6, BTN_LOGIN[1] - 6, BTN_LOGIN[2] + 12, BTN_LOGIN[3] + 12);
        place(ui.button("◀", ui.sketch, () -> { click(); game.nav.pop(); }), 14, 14, 64, 44);
        place(ui.button(tr("exit"), ui.sketch, () -> Gdx.app.exit()), 416, 14, 110, 44);
        updateChecks();
    }

    private float labelAt(String key, float x, float y) {
        Label l = place(ui.label(tr(key), 0.45f), x + 4, y, 360, 18);
        l.setName(key);
        return y + 20;
    }

    @Override protected String background() { return "bg/register_clean.png"; }

    private float checksTop;

    @Override protected String music() { return "menu"; }

    @Override protected void onShow() { stage.setKeyboardFocus(user); }

    private void refreshTexts() {
        showBtn.setText(showPass ? tr("hidePass") : tr("showPass"));
    }

    private void updateChecks() {
        String p = pass.getText();
        boolean[] ok = {PasswordUtil.hasLength(p), PasswordUtil.hasUpper(p), PasswordUtil.hasLower(p),
                PasswordUtil.hasDigit(p), PasswordUtil.hasSymbol(p), !p.isEmpty() && p.equals(confirm.getText())};
        String[] keys = {"req.len", "req.upper", "req.lower", "req.digit", "req.symbol", "req.match"};
        for (int i = 0; i < checks.length; i++) {
            checks[i].setText(I18n.t(keys[i]));
            checks[i].setColor(ok[i] ? Ui.GREEN : new Color(1f, 0.5f, 0.5f, 1f));
            boxes[i].setDrawable(ok[i] ? ui.checkOn : ui.checkOff);
            boxes[i].setColor(ok[i] ? Ui.GREEN : new Color(1f, 0.5f, 0.5f, 1f));
        }
    }

    private void doRegister() {
        click();
        updateChecks();
        String u = user.getText().trim();
        UserManager.RegisterResult r = UserManager.register(u, name.getText(), pass.getText(), confirm.getText());
        String key;
        switch (r) {
            case OK:
                game.messages.push(tr("ok.registered"));
                game.audio.play("unlock");
                game.nav.replace(new LoginScreen(game, u));
                return;
            case EMPTY_FIELDS: key = "err.empty"; break;
            case INVALID_USERNAME: key = "err.badUser"; break;
            case USER_EXISTS: key = "err.userExists"; break;
            case WEAK_PASSWORD: key = "err.weak"; break;
            case PASSWORD_MISMATCH: key = "err.mismatch"; break;
            default: key = "err.io"; break;
        }
        game.audio.play("fail");
        error.setText(tr(key));
    }

    @Override
    protected void drawBehind(float delta) {
        ui.panel.draw(batch, 62, H - 150 - 528, 416, 528);
        ui.panel.draw(batch, 62, H - 150 - 528, 416, 528);
        ui.rowDark.draw(batch, 76, H - checksTop - 162, 388, 162);
        neonTitle(tr("createPlayer"), 1.2f, 92, W - 40);
        pillText(tr("createPlayer"), BTN_CREATE, PILL_TEXT_SCALE, Color.WHITE);
        pillText(tr("login"), BTN_LOGIN, PILL_TEXT_SCALE, Color.WHITE);
    }
}
