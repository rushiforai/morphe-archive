/*
 * From Spicetify for Android (https://github.com/spicetify/morphe-patches), GPL-3.0.
 * Changed for Israel Cinema on 2026-12-17: written as Java constants.
 */

package app.israel.theme;

/** Which of Spotify 9.2.4.2644's colors each theme role sets. */
final class SpotifyColors {
    /** {@code role:resource,resource|role:...} */
    static final String ROLES = "main:gray_7,gray_10,dark_base_background_base,bg_gradient_end_color,sthlm_blk|"
            + "main-elevated:dark_base_background_elevated_base,bg_page_bottom_sheet_color,context_menu_option_bg|"
            + "card:gray_15,gray_layer,merch_card_background|"
            + "highlight:dark_base_background_highlight,benefit_list_default_color|"
            + "highlight-elevated:dark_base_background_elevated_highlight|"
            + "text:dark_base_text_base,dark_base_essential_base|"
            + "subtext:dark_base_text_subdued,gray_70,dark_base_essential_subdued|"
            + "button:dark_brightaccent_background_base,dark_brightaccent_background_highlight,"
            + "dark_base_text_brightaccent,dark_base_essential_brightaccent,green_light,spotify_green_157,"
            + "dark_base_essential_positive,dark_base_text_positive,dark_appframe_essential_brightaccent,"
            + "dark_appframe_text_brightaccent,dark_inverteddark_essential_brightaccent,"
            + "dark_inverteddark_text_brightaccent,dark_mutedaccent_essential_brightaccent,"
            + "dark_mutedaccent_text_brightaccent,dark_positive_background_base,dark_positive_background_highlight,"
            + "green,local_files_fill|"
            + "button-active:dark_brightaccent_background_press,dark_positive_background_press,"
            + "dark_brightaccent_decorative_subdued,green_trailing_icon,dark_positive_decorative_subdued|"
            + "on-button:dark_brightaccent_text_base,dark_brightaccent_essential_base,dark_positive_text_base,"
            + "dark_positive_essential_base,dark_brightaccent_decorative_base,dark_positive_decorative_base|"
            + "button-disabled:gray_30|"
            + "selected-row:dark_base_background_tinted_base,dark_base_background_tinted_highlight,"
            + "dark_base_background_tinted_press,opacity_white_10|"
            + "tab-active:gray_20|"
            + "notification:dark_announcement_background_base,dark_base_text_announcement,"
            + "dark_base_essential_announcement|"
            + "notification-error:dark_negative_background_base,dark_base_text_negative,"
            + "dark_base_essential_negative|"
            + "shadow:artwork_shadow,bottom_sheet_background_color";

    /**
     * Compose colors: a field path in Spotify's dark Encore palette, then after the {@code ;} one in Encore's raw
     * colors, and the color resource it follows. A trailing {@code *} marks a field that turns see-through.
     */
    static final String COMPOSE = "a.a.a.a=dark_base_background_elevated_base,a.a.a.b=dark_base_background_elevated_highlight,"
            + "a.a.b.a=dark_base_background_tinted_base,a.a.b.b=dark_base_background_tinted_highlight,"
            + "a.a.b.c=dark_base_background_tinted_press,a.a.c=dark_base_background_base*,"
            + "a.a.d=dark_base_background_highlight,a.b.a=dark_base_text_base,a.b.b=dark_base_text_subdued,"
            + "a.b.c=dark_base_text_brightaccent,a.b.d=dark_base_text_negative,a.b.f=dark_base_text_positive,"
            + "a.b.g=dark_base_text_announcement,a.c.a=dark_base_essential_base,a.c.b=dark_base_essential_subdued,"
            + "a.c.c=dark_base_essential_brightaccent,a.c.d=dark_base_essential_negative,"
            + "a.c.f=dark_base_essential_positive,a.c.g=dark_base_essential_announcement,"
            + "b.a.a.a=dark_brightaccent_background_highlight,b.a.a.b=dark_brightaccent_background_highlight,"
            + "b.a.a.c=dark_brightaccent_background_press,b.a.b.a=dark_brightaccent_background_base,"
            + "b.a.b.b=dark_brightaccent_background_base,b.a.b.c=dark_brightaccent_background_base,"
            + "b.a.c=dark_brightaccent_background_base,b.a.d=dark_brightaccent_background_highlight,"
            + "b.a.e=dark_brightaccent_background_press,b.b.a=dark_brightaccent_text_base,"
            + "b.b.b=dark_brightaccent_text_base,b.b.c=dark_brightaccent_text_base,"
            + "b.b.d=dark_brightaccent_text_base,b.b.e=dark_brightaccent_text_base,"
            + "b.b.f=dark_brightaccent_text_base,b.b.g=dark_brightaccent_text_base,"
            + "b.c.a=dark_brightaccent_essential_base,b.c.b=dark_brightaccent_essential_base,"
            + "b.c.c=dark_brightaccent_essential_base,b.c.d=dark_brightaccent_essential_base,"
            + "b.c.e=dark_brightaccent_essential_base,b.c.f=dark_brightaccent_essential_base,"
            + "b.c.g=dark_brightaccent_essential_base,b.d.a=dark_brightaccent_decorative_base,"
            + "b.d.b=dark_brightaccent_decorative_subdued,c.a.b.a=dark_negative_background_base,"
            + "c.a.b.b=dark_negative_background_base,c.a.b.c=dark_negative_background_base,"
            + "c.a.c=dark_negative_background_base,e.a.a.a=dark_positive_background_highlight,"
            + "e.a.a.b=dark_positive_background_highlight,e.a.a.c=dark_positive_background_press,"
            + "e.a.b.a=dark_positive_background_base,e.a.b.b=dark_positive_background_base,"
            + "e.a.b.c=dark_positive_background_base,e.a.c=dark_positive_background_base,"
            + "e.a.d=dark_positive_background_highlight,e.a.e=dark_positive_background_press,"
            + "e.b.a=dark_positive_text_base,e.b.b=dark_positive_text_base,e.b.c=dark_positive_text_base,"
            + "e.b.d=dark_positive_text_base,e.b.e=dark_positive_text_base,e.b.f=dark_positive_text_base,"
            + "e.b.g=dark_positive_text_base,e.c.a=dark_positive_essential_base,e.c.b=dark_positive_essential_base,"
            + "e.c.c=dark_positive_essential_base,e.c.d=dark_positive_essential_base,"
            + "e.c.e=dark_positive_essential_base,e.c.f=dark_positive_essential_base,"
            + "e.c.g=dark_positive_essential_base,e.d.a=dark_positive_decorative_base,"
            + "e.d.b=dark_positive_decorative_subdued,f.a.b.a=dark_announcement_background_base,"
            + "f.a.b.b=dark_announcement_background_base,f.a.b.c=dark_announcement_background_base,"
            + "f.a.c=dark_announcement_background_base,g.b.c=dark_inverteddark_text_brightaccent,"
            + "g.c.c=dark_inverteddark_essential_brightaccent,i.b.c=dark_mutedaccent_text_brightaccent,"
            + "i.c.c=dark_mutedaccent_essential_brightaccent,j.b.c=dark_appframe_text_brightaccent,"
            + "j.c.c=dark_appframe_essential_brightaccent;"
            + "b.c=gray_7,b.j=spotify_green_157,d.a=gray_7*,d.b=gray_10,d.c=gray_15,d.d=gray_20,d.e=gray_30*,"
            + "d.g=gray_70";

    private SpotifyColors() {}
}
