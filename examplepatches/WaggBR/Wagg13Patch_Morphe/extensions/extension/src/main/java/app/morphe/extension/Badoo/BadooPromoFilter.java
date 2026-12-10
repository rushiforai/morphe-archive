package app.morphe.extension.badoo.patches;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Esconde os banners promocionais de venda do Badoo (5.494.0).
 *
 * <p>O servidor manda PromoBlocks ({@code Lcom/badoo/mobile/model/st;}) em duas respostas:
 * {@code ja} (ClientPromoBlocks) e {@code o9} (ClientNextPromoBlocks). Ambas guardam a lista
 * em {@code ArrayList a} e a entregam por {@code g()}. O patch chama {@link #prune(Object)} no
 * início de {@code g()}, que remove da lista os blocos cujo tipo ({@code st.l}, enum {@code
 * Lb/ytu;}, valor {@code short a}) é de venda. Blocos funcionais (verificar foto/e-mail/telefone,
 * adicionar fotos, permissões, onboarding, "quem curtiu você") não estão na lista e continuam.
 *
 * <p>Qualquer erro de reflexão é engolido: a lista fica como veio.
 */
@SuppressWarnings("unused")
public final class BadooPromoFilter {
    private static final String TAG = "BadooPromoFilter";

    // PROMO_BLOCK_TYPE_* de venda/upsell, ids do enum Lb/ytu; (conferidos no dex).
    private static final Set<Integer> BLOCKED = new HashSet<>();

    static {
        Collections.addAll(BLOCKED,
                1, 2,           // RISEUP, RISEUP_2
                3, 16,          // SPECIAL_DELIVERY, SPECIAL_DELIVERY_2
                8, 44, 65, 114, 144, // SPP, CROSS_SELL_SPP, SPP_DELAYED, SPP_EXPIRED, SPP_MORE_MESSAGES
                9, 50, 51, 52, // SPOTLIGHT, MORE_VISITS, MORE_MESSAGES, PROMOTE_PHOTOS
                10, 11,         // EXTRA_SHOWS, EXTRA_SHOWS_2
                17, 56,         // BOOST, ATTENTION_BOOST
                24, 26, 27,     // GIFT, SECRET_COMMENTS, EXCLUSIVE_ATTENTION
                35, 43,         // GAME_UNDO, UNDO_VOTE
                37, 40,         // VIEW_OTHERS_INVISIBLY, TOP_CHAT
                39,             // FACEBOOK_AD
                41, 45, 54, 58, // DOUBLE_CREDITS, CROSS_SELL_CREDITS, UNLOCK_ONE_LIKED_YOU_FOR_CREDITS, CONTACTS_FOR_CREDITS
                48, 59,         // VOTE_QUOTA, CHAT_QUOTA
                49, 57, 103,    // PACK_SALE, BUNDLE_SALE, GENERIC_DISCOUNT
                60, 115,        // BUMBLE_PARTNER_PROMO, BUMBLE_THINK_BIGGER
                63, 88,         // INCREASE_YOUR_CROWD, INCREASE_POPULARITY
                64,             // STICKER_PACK
                73, 80, 81, 90, 91, // BUMBLE_BOOST, _ADMIRERS, _REMATCH, _EXTENSION, BUMBLE_PREMATCH_EXTENSION
                119, 121, 138,  // REMOVE_ADS, FLASH_SALE, FREE_STUFF
                140, 141, 142,  // REWIND, GET_MORE_SPARKS, GET_MORE_REWINDS
                149, 164, 175, 176, 178, 181   // CREDITS, PAYMENT_BENEFITS, *_SPEED_PAYMENT, SPP_FOR_REGISTRATIONS
        );
    }

    private static Field listField;
    private static Field typeField;
    private static Field idField;

    /** Remove da lista do ja/o9 os blocos de venda. {@code response} é o próprio ja ou o9. */
    public static void prune(Object response) {
        try {
            if (response == null) return;
            if (listField == null) {
                listField = response.getClass().getField("a");
            }
            Object value = listField.get(response);
            if (!(value instanceof ArrayList)) return;

            Iterator<?> it = ((ArrayList<?>) value).iterator();
            while (it.hasNext()) {
                if (isBlocked(it.next())) {
                    it.remove();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "prune failed, keeping promo blocks", t);
        }
    }

    private static boolean isBlocked(Object block) throws ReflectiveOperationException {
        if (block == null) return false;
        if (typeField == null) {
            typeField = block.getClass().getField("l");
        }
        Object type = typeField.get(block);
        if (type == null) return false;
        if (idField == null) {
            idField = type.getClass().getField("a");
        }
        return BLOCKED.contains((int) idField.getShort(type));
    }

    private BadooPromoFilter() {
    }
}
