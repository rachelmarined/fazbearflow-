package ui;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import core.Ui;

public class Modal extends Table {

    public Modal(Ui ui, String message, String yesText, Runnable onYes, String noText, Runnable onNo) {
        setFillParent(true);
        Image dim = new Image(ui.dim);
        dim.setFillParent(true);
        addActor(dim);
        Table panel = new Table();
        panel.setBackground(ui.panelDark);
        panel.pad(28);
        Label l = ui.label(message, 0.5f);
        l.setWrap(true);
        l.setAlignment(Align.center);
        panel.add(l).width(360).padBottom(22).colspan(2).row();
        TextButton yes = ui.button(yesText, ui.buttonPink, () -> { remove(); if (onYes != null) onYes.run(); });
        panel.add(yes).width(noText == null ? 220 : 170).height(54).colspan(noText == null ? 2 : 1).pad(4);
        if (noText != null) {
            TextButton no = ui.button(noText, ui.button, () -> { remove(); if (onNo != null) onNo.run(); });
            panel.add(no).width(170).height(54).pad(4);
        }
        add(panel).center();
    }

    public Modal show(Stage stage) {
        stage.addActor(this);
        return this;
    }
}
