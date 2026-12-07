import java.util.function.IntConsumer;

/**
 * A decision one player has to make (from a Fortune Teller card, or a chip action).
 * Round keeps a queue of these; Game shows the first one as a popup and passes the
 * clicked option index to {@link #pick(int)}.
 */
public class Choice {
    private Player player;
    private String prompt;
    private String[] options;
    private IntConsumer onPick;

    public Choice(Player player, String prompt, String[] options, IntConsumer onPick) {
        this.player = player;
        this.prompt = prompt;
        this.options = options;
        this.onPick = onPick;
    }

    public void pick(int index) {
        if (index >= 0 && index < options.length) onPick.accept(index);
    }

    public Player getPlayer() { return player; }
    public String getPrompt() { return prompt; }
    public String[] getOptions() { return options; }
}
