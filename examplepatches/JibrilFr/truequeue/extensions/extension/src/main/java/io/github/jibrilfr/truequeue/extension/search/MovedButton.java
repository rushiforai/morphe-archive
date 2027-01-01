package io.github.jibrilfr.truequeue.extension.search;

/**
 * A button of the page that makes room for the search, and that goes in the menu of the page instead.
 *
 * @param label   Its text, in the language of the app.
 * @param icon    The number of its icon for a menu, which is not the name it has on the page.
 * @param command What it does.
 */
record MovedButton(String label, int icon, byte[] command) {
}
