package screens;

import com.badlogic.gdx.Gdx;
import fazbearflow.FazbearFlowGame;
import structures.LinkedStack;

public class ScreenNavigator {

    private final FazbearFlowGame game;
    private final LinkedStack<BaseScreen> stack = new LinkedStack<>();

    public ScreenNavigator(FazbearFlowGame game) { this.game = game; }

    public void push(BaseScreen screen) {
        Gdx.app.postRunnable(() -> {
            stack.push(screen);
            game.setScreen(screen);
        });
    }

    public void pop() {
        Gdx.app.postRunnable(() -> {
            if (stack.size() <= 1) return;
            BaseScreen old = stack.pop();
            game.setScreen(stack.peek());
            old.dispose();
        });
    }

    public void replace(BaseScreen screen) {
        Gdx.app.postRunnable(() -> {
            BaseScreen old = stack.pop();
            stack.push(screen);
            game.setScreen(screen);
            if (old != null) old.dispose();
        });
    }

    public void reset(BaseScreen screen) {
        Gdx.app.postRunnable(() -> {
            game.setScreen(screen);
            while (!stack.isEmpty()) {
                BaseScreen s = stack.pop();
                s.dispose();
            }
            stack.push(screen);
        });
    }

    public void popTo(Class<? extends BaseScreen> type) {
        Gdx.app.postRunnable(() -> {
            java.util.List<BaseScreen> removed = new java.util.ArrayList<>();
            while (stack.size() > 1 && !type.isInstance(stack.peek())) removed.add(stack.pop());
            game.setScreen(stack.peek());
            for (BaseScreen s : removed) s.dispose();
        });
    }

    public int depth() { return stack.size(); }

    public void disposeAll() {
        while (!stack.isEmpty()) stack.pop().dispose();
    }
}
