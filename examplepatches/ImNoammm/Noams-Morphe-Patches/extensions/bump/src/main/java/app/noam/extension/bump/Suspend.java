package app.noam.extension.bump;

/**
 * The continuation handed to one of Bump's suspend functions. The patch makes this a subclass of Bump's
 * renamed ContinuationImpl (its suspend functions only accept that type), and its constructor calls that
 * class's (completion) constructor instead of Object's. When the function finishes after suspending, Bump's
 * own resume loop runs invokeSuspend and hands what it returns to the completion.
 */
public class Suspend {
    public Suspend(Object completion) {
        super();
    }

    public Object invokeSuspend(Object result) {
        return result;
    }
}
