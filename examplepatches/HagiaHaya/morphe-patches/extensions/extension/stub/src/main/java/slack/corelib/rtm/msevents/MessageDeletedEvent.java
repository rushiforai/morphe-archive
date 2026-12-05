package slack.corelib.rtm.msevents;

/**
 * The event of a deleted message, which Slack parses from the socket.
 */
public final class MessageDeletedEvent {
    public String getChannel() {
        throw new UnsupportedOperationException("Stub");
    }

    public String getDeletedTs() {
        throw new UnsupportedOperationException("Stub");
    }
}
