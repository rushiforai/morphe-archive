package app.ayufa.extension.twitch;

import android.os.Handler;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Auto-claim Drops in Twitch's native player.
 * When a channel's Drops notification shows a claimable drop, triggers Twitch's own Claim button handler
 * once per drop instance. Drops whose campaign does not have a linked account are skipped because Twitch
 * reports them as claimable but the claim never completes.
 */
@SuppressWarnings("unused")
public final class TwitchDrops {
    private static final int MAX_TRACKED = 256;
    private static final long LINKED_TTL_MS = 10L * 60L * 1000L;
    private static final long UNLINKED_TTL_MS = 2L * 60L * 1000L;
    private static final String FUNCTION1 = "kotlin.jvm.functions.Function1";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Set<String> CLAIMED = Collections.newSetFromMap(
            Collections.synchronizedMap(new LinkedHashMap<String, Boolean>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_TRACKED;
                }
            })
    );

    private static final Map<String, LinkState> LINK = Collections.synchronizedMap(
            new LinkedHashMap<String, LinkState>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, LinkState> eldest) {
                    return size() > MAX_TRACKED;
                }
            }
    );

    private static final Map<String, PendingClaim> PENDING = new ConcurrentHashMap<>();

    private TwitchDrops() {
    }

    /**
     * Injection point: called when the drops notification presenter displays a drop presentation.
     */
    public static void presented(Object presenter, Object presentation) {
        if (presenter == null || presentation == null || !TwitchSettings.isAutoClaimDropsEnabled()) return;
        Object claimable;
        String id;
        String campaignId;
        try {
            claimable = claimableOf(presentation);
            if (claimable == null) return;
            id = dropInstanceId(claimable);
            campaignId = campaignIdOf(claimable);
        } catch (Throwable ignored) {
            return;
        }
        if (id == null || id.isEmpty() || campaignId == null || campaignId.isEmpty()) return;
        if (CLAIMED.contains(id)) return;

        Boolean linked = cachedLinkState(campaignId);
        if (linked != null) {
            if (linked.booleanValue()) claim(presenter, claimable, id);
            return;
        }

        PendingClaim pending = new PendingClaim(presenter, claimable, id, campaignId);
        if (PENDING.putIfAbsent(id, pending) != null) return;
        try {
            Object graphql = graphqlOf(presenter);
            Object query = campaignQuery(campaignId);
            Object flow = campaignLinkFlow(graphql, query, function(0, null));
            subscribeCampaignLink(flow, function(1, pending), function(2, pending));
        } catch (Throwable ignored) {
            PENDING.remove(id);
        }
    }

    private static void onCampaignLink(PendingClaim pending, Object result) {
        PENDING.remove(pending.id);
        if (!(result instanceof Boolean)) return;
        boolean linked = ((Boolean) result).booleanValue();
        putLinkState(pending.campaignId, linked);
        if (linked) claim(pending.presenter, pending.claimable, pending.id);
    }

    private static void onCampaignLinkFailure(PendingClaim pending) {
        PENDING.remove(pending.id);
    }

    private static void claim(final Object presenter, Object claimable, String id) {
        if (id == null || id.isEmpty() || !TwitchSettings.isAutoClaimDropsEnabled()) return;
        if (!CLAIMED.add(id)) return;
        final Object target = claimable;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!TwitchSettings.isAutoClaimDropsEnabled()) return;
                try {
                    tapClaim(presenter, target);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static Boolean cachedLinkState(String campaignId) {
        long now = System.currentTimeMillis();
        synchronized (LINK) {
            LinkState state = LINK.get(campaignId);
            if (state == null) return null;
            if (state.expiresAt <= now) {
                LINK.remove(campaignId);
                return null;
            }
            return state.linked ? Boolean.TRUE : Boolean.FALSE;
        }
    }

    private static void putLinkState(String campaignId, boolean linked) {
        long expiresAt = System.currentTimeMillis() + (linked ? LINKED_TTL_MS : UNLINKED_TTL_MS);
        LINK.put(campaignId, new LinkState(linked, expiresAt));
    }

    private static Object function(final int kind, final Object pending) throws ClassNotFoundException {
        return Proxy.newProxyInstance(
                TwitchDrops.class.getClassLoader(),
                new Class<?>[]{Class.forName(FUNCTION1)},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("toString".equals(name)) return "TwitchDrops$Function";
                        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                        if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
                        if (!"invoke".equals(name) || args == null || args.length == 0) return null;
                        Object value = args[0];
                        if (kind == 0) return mapCampaignResponse(value);
                        PendingClaim claim = (PendingClaim) pending;
                        if (kind == 1) {
                            onCampaignLink(claim, value);
                        } else {
                            onCampaignLinkFailure(claim);
                        }
                        return null;
                    }
                });
    }

    private static final class LinkState {
        final boolean linked;
        final long expiresAt;

        LinkState(boolean linked, long expiresAt) {
            this.linked = linked;
            this.expiresAt = expiresAt;
        }
    }

    private static final class PendingClaim {
        final Object presenter;
        final Object claimable;
        final String id;
        final String campaignId;

        PendingClaim(Object presenter, Object claimable, String id, String campaignId) {
            this.presenter = presenter;
            this.claimable = claimable;
            this.id = id;
            this.campaignId = campaignId;
        }
    }

    /** Replaced at patch time: returns the claimable drop from the presentation, or null. */
    private static Object claimableOf(Object presentation) {
        return null;
    }

    /** Replaced at patch time: returns the claimable drop's instance ID. */
    private static String dropInstanceId(Object claimable) {
        return null;
    }

    /** Replaced at patch time: returns the claimable drop's campaign ID. */
    private static String campaignIdOf(Object claimable) {
        return null;
    }

    /** Replaced at patch time: returns Twitch's GraphQL client from the presenter. */
    private static Object graphqlOf(Object presenter) {
        return null;
    }

    /** Replaced at patch time: creates the UserDropCampaignQuery for a campaign ID. */
    private static Object campaignQuery(String campaignId) {
        return null;
    }

    /** Replaced at patch time: maps the campaign query response to its account-linked boolean. */
    private static Object mapCampaignResponse(Object response) {
        return null;
    }

    /** Replaced at patch time: starts the campaign query and returns its Single. */
    private static Object campaignLinkFlow(Object graphql, Object query, Object mapper) {
        return null;
    }

    /** Replaced at patch time: subscribes to the campaign query Single. */
    private static void subscribeCampaignLink(Object flow, Object onSuccess, Object onError) {
    }

    /** Replaced at patch time: invokes the presenter's Claim button event handler. */
    private static void tapClaim(Object presenter, Object claimable) {
    }
}
