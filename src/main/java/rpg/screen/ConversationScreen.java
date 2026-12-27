package rpg.screen;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import rpg.story.Conversation;
import rpg.view.Images;
import rpg.view.Text;
import rpg.world.World;

/** Shows what somebody says, letter by letter. The world stands still meanwhile. */
final class ConversationScreen extends Screen {
    private static final int LINES = 3;
    private static final double LETTERS_PER_STEP = 0.8;
    /** Things have no face of their own. */
    private static final Map<String, String> FACES = Map.of("ember-spirit", "ember");

    private final World world;
    private final Conversation conversation;
    private final BufferedImage face;
    private final List<List<String>> pages = new ArrayList<>();
    private int page;
    private double letters;

    ConversationScreen(Game game, World world, Conversation conversation) {
        super(game);
        this.world = world;
        this.conversation = conversation;
        String name = "faces/" + FACES.getOrDefault(conversation.person(), conversation.person());
        this.face = ConversationScreen.class.getResource("/" + name + ".png") == null ? null : Images.get(name);
        for (String text : conversation.pages()) {
            List<String> lines = Text.wrap(text, face == null ? 280 : 236);
            for (int i = 0; i < lines.size(); i += LINES) pages.add(lines.subList(i, Math.min(lines.size(), i + LINES)));
        }
    }

    private int length() {
        return pages.get(page).stream().mapToInt(String::length).sum();
    }

    @Override
    void update(Controls controls) {
        if (letters < length()) {
            letters += LETTERS_PER_STEP;
            if ((int) letters % 5 == 0 && (int) letters != (int) (letters - LETTERS_PER_STEP) && face != null) game.audio.play("voice");
            if (controls.confirms() || controls.cancels()) letters = length();
        } else if (controls.confirms() || controls.cancels()) {
            letters = 0;
            if (++page == pages.size()) {
                // Closed first, because the effects may open another screen.
                game.close();
                conversation.finish(world);
            }
        }
    }

    @Override
    void draw(Graphics2D g) {
        if (page >= pages.size()) return;
        int left = (Game.WIDTH - 300) / 2;
        int top = Game.HEIGHT - 66;
        g.drawImage(Images.get(face == null ? "ui/message" : "ui/dialogue"), left, top, null);
        Text.draw(g, conversation.speaker(), left + 8, top + 2, Text.LIGHT);
        if (face != null) g.drawImage(face, left + 5, top + 15, null);
        int x = left + (face == null ? 10 : 56);
        int shown = (int) letters;
        List<String> lines = pages.get(page);
        for (int i = 0; i < lines.size() && shown > 0; i++) {
            String line = lines.get(i);
            Text.draw(g, line.substring(0, Math.min(shown, line.length())), x, top + 18 + i * 12, Text.DARK);
            shown -= line.length();
        }
        if (letters >= length() && System.nanoTime() / 400_000_000 % 2 == 0) Text.draw(g, ">", left + 286, top + 46, 0x934F3C);
    }
}
