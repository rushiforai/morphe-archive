package me.toidicakhia.extension.locket.reactions;

/** A side-effect-free recommendation for the one reaction the user already explicitly requested. */
public final class ScopedReactionDecision {
    public enum Source { DISABLED, STOCK, MOMENT, FRIEND, GLOBAL, OWN_MOMENT }

    public final String reaction;
    public final Source source;
    public final ScopedReactionTarget target;

    private ScopedReactionDecision(String reaction, Source source, ScopedReactionTarget target) {
        this.reaction = reaction;
        this.source = source;
        this.target = target;
    }

    static ScopedReactionDecision of(ScopedReactionSelection rules,
                                     ScopedReactionTarget target,
                                     String stockReaction) {
        if (!rules.isEnabled()) {
            return new ScopedReactionDecision(stockReaction, Source.DISABLED, target);
        }
        if (target == null) {
            return new ScopedReactionDecision(stockReaction, Source.STOCK, null);
        }
        if (target.isOwn) {
            return new ScopedReactionDecision(stockReaction, Source.OWN_MOMENT, target);
        }
        String reaction = rules.getMomentReaction(target);
        if (reaction != null && !reaction.isEmpty()) {
            return new ScopedReactionDecision(reaction, Source.MOMENT, target);
        }
        if (reaction != null) {
            return new ScopedReactionDecision(stockReaction, Source.STOCK, target);
        }
        reaction = rules.getFriendReaction(target.authorUid);
        if (reaction != null && !reaction.isEmpty()) {
            return new ScopedReactionDecision(reaction, Source.FRIEND, target);
        }
        if (reaction != null) {
            return new ScopedReactionDecision(stockReaction, Source.STOCK, target);
        }
        reaction = rules.getGlobalReaction();
        return ScopedReactionPalette.isValidOption(reaction)
                ? new ScopedReactionDecision(reaction, Source.GLOBAL, target)
                : new ScopedReactionDecision(stockReaction, Source.STOCK, target);
    }
}
