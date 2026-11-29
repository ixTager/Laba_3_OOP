package handler;

import command.Command;

public abstract class Handler {
    protected Handler next;

    public Handler setNext(Handler next) {
        if (next == null)
            throw new IllegalArgumentException("Next is null");

        this.next = next;
        return next;
    }

    public abstract Command handle(String input);
}
