package rpg.screen;

import java.awt.Graphics2D;
import java.util.List;

import rpg.screen.Menu.Entry;
import rpg.view.Text;

/** Asks before something that cannot be undone. "No" is selected first. */
final class QuestionScreen extends Screen {
    private final String question;
    private final Menu menu;

    QuestionScreen(Game game, String question, Runnable yes) {
        super(game);
        this.question = question;
        this.menu = new Menu(game, List.of(Entry.of("No", game::close), Entry.of("Yes", () -> {
            game.close();
            yes.run();
        })));
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels()) game.close();
        else menu.update(controls);
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 140);
        List<String> lines = Text.wrap(question, 190);
        int height = 40 + lines.size() * Text.LINE + menu.height();
        int top = (Game.HEIGHT - height) / 2;
        Panel.draw(g, 80, top, Game.WIDTH - 160, height);
        for (int i = 0; i < lines.size(); i++) Text.centred(g, lines.get(i), Game.WIDTH / 2, top + 14 + i * Text.LINE, Text.LIGHT);
        menu.draw(g, Game.WIDTH / 2, top + 26 + lines.size() * Text.LINE);
    }
}
