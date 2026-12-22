// Where the user edits the connections, for the messages and links that send them there. Plain
// constants in a file of their own, so a plugin that imports them brings nothing else along.

/** The title of the plugin's settings, and of their row in Crack's settings list. */
export const SETTINGS_TITLE = 'AI 연결 설정';
/** The title of the screen that edits the credentials, which the settings open. */
export const CONNECTIONS_TITLE = '연결 관리';
/** Where that screen is, for messages that send the user there. */
export const SETTINGS_PLACE = `앱 설정 > ${SETTINGS_TITLE} > ${CONNECTIONS_TITLE}`;
