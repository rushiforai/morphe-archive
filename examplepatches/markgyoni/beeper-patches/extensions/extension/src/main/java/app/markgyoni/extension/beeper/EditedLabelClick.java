package app.markgyoni.extension.beeper;

/**
 * The onClick action of the "Edited" label of a message.
 * The patch adds the obfuscated Kotlin Function0 interface to this class.
 */
@SuppressWarnings("unused")
public final class EditedLabelClick {
    private final Object message;

    EditedLabelClick(Object message) {
        this.message = message;
    }

    public Object invoke() {
        SavedMessages.showEditHistory(message);
        return null;
    }
}
