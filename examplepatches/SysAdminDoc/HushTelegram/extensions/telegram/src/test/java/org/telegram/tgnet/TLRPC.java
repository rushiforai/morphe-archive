/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.tgnet;

/** Test stand-ins carrying the names and public fields the extension reads from Telegram's own classes. */
public final class TLRPC {
    private TLRPC() { }

    /** Formatting over part of a message's text. */
    public static class MessageEntity {
        public int offset;
        public int length;
        public String url;
    }

    /** An address written out in the text. */
    public static class TL_messageEntityUrl extends MessageEntity { }

    /** An address behind other text. */
    public static class TL_messageEntityTextUrl extends MessageEntity { }

    public static class TL_messageEntityItalic extends MessageEntity { }

    /** A group, as Telegram keeps a basic one. */
    public static class Chat extends TLObject {
        public long id;
        public String title;
        public String username;
        public java.util.ArrayList<TL_username> usernames = new java.util.ArrayList<>();
        public boolean broadcast;
        public boolean megagroup;
        public boolean noforwards;
        public boolean forum;
        public boolean monoforum;
    }

    /** A channel or supergroup. */
    public static class TL_channel extends Chat { }

    /** A channel that banned you: Telegram sends its ID and title, and no public name. */
    public static class TL_channelForbidden extends Chat { }

    /** A basic group. */
    public static class TL_chat extends Chat { }

    /** A group's or channel's full details, which Telegram loads when its profile opens. */
    public static class ChatFull {
        public long id;
        public String about;
        public int participants_count;
        public int admins_count;
        public boolean participants_hidden;
        public ChatParticipants participants;
    }

    public static class TL_channelFull extends ChatFull { }

    public static class TL_chatFull extends ChatFull { }

    /** A basic group's members, as its full details carry them. */
    public static class ChatParticipants {
        public long chat_id;
        public java.util.ArrayList<ChatParticipant> participants = new java.util.ArrayList<>();
    }

    public static class TL_chatParticipants extends ChatParticipants { }

    public static class ChatParticipant {
        public long user_id;
        public long inviter_id;
        public int date;
    }

    public static class TL_chatParticipant extends ChatParticipant { }

    public static class TL_chatParticipantAdmin extends ChatParticipant { }

    public static class TL_chatParticipantCreator extends ChatParticipant { }

    /** An admin's rights; manage_linked_peers stands for a right a newer Telegram adds. */
    public static class TL_chatAdminRights {
        public int flags;
        public boolean change_info;
        public boolean post_messages;
        public boolean edit_messages;
        public boolean delete_messages;
        public boolean ban_users;
        public boolean invite_users;
        public boolean pin_messages;
        public boolean add_admins;
        public boolean anonymous;
        public boolean manage_call;
        public boolean other;
        public boolean manage_topics;
        public boolean post_stories;
        public boolean edit_stories;
        public boolean delete_stories;
        public boolean manage_direct_messages;
        public boolean manage_ranks;
        public boolean manage_linked_peers;
    }

    /** A supergroup's or channel's member, as channels.getParticipants lists them. */
    public static class ChannelParticipant {
        public Peer peer;
        public long inviter_id;
        public int date;
        public TL_chatAdminRights admin_rights;
        public String rank;
    }

    public static class TL_channelParticipant extends ChannelParticipant { }

    public static class TL_channelParticipantAdmin extends ChannelParticipant { }

    public static class TL_channelParticipantCreator extends ChannelParticipant { }

    public static class TL_channels_channelParticipants {
        public int count;
        public java.util.ArrayList<ChannelParticipant> participants = new java.util.ArrayList<>();
        public java.util.ArrayList<Object> chats = new java.util.ArrayList<>();
        public java.util.ArrayList<User> users = new java.util.ArrayList<>();
    }

    /** A person's full details, which Telegram loads when the profile opens. */
    public static class UserFull {
        public long id;
        public String about;
        public boolean noforwards_my_enabled;
        public boolean noforwards_peer_enabled;
    }

    public static class TL_userFull extends UserFull { }

    /** Asks for a person's profile. */
    public static class TL_users_getFullUser extends TLObject {
        public InputUser id;
    }

    /** The answer: the profile, with the people and chats it names. */
    public static class TL_users_userFull extends TLObject {
        public UserFull full_user;
        public java.util.ArrayList<Chat> chats = new java.util.ArrayList<>();
        public java.util.ArrayList<User> users = new java.util.ArrayList<>();
    }

    public static class InputUser {
        public long user_id;
        public long access_hash;
    }

    public static class TL_inputUser extends InputUser { }

    /** One chat in the chat list. */
    public static class Dialog {
        public long id;
        public int unread_count;
        public int read_inbox_max_id;
    }

    public static class TL_dialog extends Dialog { }

    public static class TL_boolTrue { }

    public static class TL_boolFalse { }

    /** The request the phone screen sends for a login code. */
    public static class TL_auth_sendCode { }

    /** Any other request, for the cases that aren't sign-in. */
    public static class TL_auth_resendCode { }

    /** Joins a public channel or supergroup. */
    public static class TL_channels_joinChannel { }

    /** Joins a chat by its invite link. */
    public static class TL_messages_importChatInvite { }

    /** Looks an invite link up before joining. */
    public static class TL_messages_checkChatInvite { }

    /** Leaving a channel, which a block on new chats lets through. */
    public static class TL_channels_leaveChannel { }

    public static class InputChannel {
        public long channel_id;
        public long access_hash;
    }

    public static class TL_inputChannel extends InputChannel { }

    /** Asking for a channel's messages again, as Telegram does for fresh file references. */
    public static class TL_channels_getMessages {
        public InputChannel channel;
        public java.util.ArrayList<Object> id = new java.util.ArrayList<>();
    }

    /** Asking for messages outside channels again. */
    public static class TL_messages_getMessages {
        public java.util.ArrayList<Object> id = new java.util.ArrayList<>();
    }

    /** Marks a channel or supergroup read up to max_id. */
    public static class TL_channels_readHistory {
        public InputChannel channel;
        public int max_id;
    }

    /** Telegram declares every input peer's IDs on this one class. */
    public static class InputPeer {
        public long user_id;
        public long chat_id;
        public long channel_id;
        public long access_hash;
    }

    public static class TL_inputPeerUser extends InputPeer { }

    public static class TL_inputPeerChat extends InputPeer { }

    public static class TL_inputPeerChannel extends InputPeer { }

    /** Saved Messages, which names no one. */
    public static class TL_inputPeerSelf extends InputPeer { }

    /** Marks a private chat or basic group read up to max_id. */
    public static class TL_messages_readHistory {
        public InputPeer peer;
        public int max_id;
    }

    /** Fetches posts' view counts; increment also counts a view on each. */
    public static class TL_messages_getMessagesViews {
        public InputPeer peer;
        public boolean increment;
    }

    public static class TL_messages_sendMessage {
        public InputPeer peer;
        public String message;
    }

    public static class TL_messages_sendMedia {
        public int flags;
        public InputPeer peer;
        public InputMedia media;
        public String message;
        public long random_id;
        public java.util.ArrayList<Object> entities = new java.util.ArrayList<>();
    }

    /** An album's send: Telegram fills the list where it declares it. */
    public static class TL_messages_sendMultiMedia {
        public int flags;
        public InputPeer peer;
        public java.util.ArrayList<TL_inputSingleMedia> multi_media = new java.util.ArrayList<>();
    }

    public static class TL_inputSingleMedia {
        public int flags;
        public InputMedia media;
        public long random_id;
        public String message;
        public java.util.ArrayList<Object> entities = new java.util.ArrayList<>();
    }

    public static class InputMedia {
        public int flags;
        public boolean spoiler;
    }

    public static class TL_inputMediaPhoto extends InputMedia {
        public InputPhoto id;
    }

    public static class TL_inputMediaDocument extends InputMedia {
        public InputDocument id;
    }

    public static class InputPhoto {
        public long id;
        public long access_hash;
        public byte[] file_reference;
    }

    public static class TL_inputPhoto extends InputPhoto { }

    public static class InputDocument {
        public long id;
        public long access_hash;
        public byte[] file_reference;
    }

    public static class TL_inputDocument extends InputDocument { }

    public static class Updates { }

    public static class TL_updates extends Updates { }

    public static class TL_inputEncryptedChat {
        public int chat_id;
        public long access_hash;
    }

    /** Marks a secret chat read up to max_date. */
    public static class TL_messages_readEncryptedHistory {
        public TL_inputEncryptedChat peer;
        public int max_date;
    }

    public static class TL_messages_sendEncrypted {
        public TL_inputEncryptedChat peer;
    }

    public static class Peer {
        public long user_id;
        public long chat_id;
        public long channel_id;
    }

    public static class TL_peerUser extends Peer { }

    public static class TL_peerChat extends Peer { }

    public static class TL_peerChannel extends Peer { }

    public static class Reaction { }

    public static class TL_reactionEmoji extends Reaction {
        public String emoticon;
    }

    public static class TL_reactionCustomEmoji extends Reaction {
        public long document_id;
    }

    public static class MessagePeerReaction {
        public int flags;
        public Peer peer_id;
        public Reaction reaction;
        public int date;
        public boolean unread;
    }

    public static class MessageReactions {
        public java.util.ArrayList<MessagePeerReaction> recent_reactions = new java.util.ArrayList<>();
        public boolean reactions_as_tags;
    }

    public static class TL_messageReactions extends MessageReactions { }

    public static class Message {
        public int id;
        public int date;
        public long dialog_id;
        public boolean out;
        public boolean post;
        public Peer peer_id;
        public Peer from_id;
        public MessageFwdHeader fwd_from;
        public MessageAction action;
        public TL_messageReactions reactions;
        public MessageMedia media;
        public String message;
        public java.util.ArrayList<Object> entities = new java.util.ArrayList<>();
        public long grouped_id;
        public int ttl_period;
        public boolean noforwards;

        /** Telegram reads a stored message back out of its database this way. */
        public static Message TLdeserialize(InputSerializedData stream, int constructor, boolean exception) {
            return stream.message;
        }
    }

    /** A message's attachment: a photo or a document, each null for the other kind. */
    public static class MessageMedia {
        public Photo photo;
        public Document document;
        public WebPage webpage;
        public boolean spoiler;
        public int ttl_seconds;
    }

    /** Where a forwarded message came from. */
    public static class MessageFwdHeader { }

    /** What a line about the chat itself says happened. */
    public static class MessageAction { }

    public static class TL_messageActionConferenceCall extends MessageAction { }

    public static class WebPage {
        public String url;
    }

    public static class TL_messageMediaWebPage extends MessageMedia { }

    public static class TL_messageMediaPhoto extends MessageMedia { }

    public static class TL_messageMediaDocument extends MessageMedia { }

    public static class Photo {
        public long id;
        public long access_hash;
        public byte[] file_reference;
        public java.util.ArrayList<PhotoSize> sizes = new java.util.ArrayList<>();
    }

    public static class TL_photo extends Photo { }

    public static class TL_photoEmpty extends Photo { }

    public static class PhotoSize {
        public String type;
    }

    public static class TL_photoSize extends PhotoSize { }

    public static class TL_photoSizeProgressive extends PhotoSize { }

    public static class TL_photoStrippedSize extends PhotoSize { }

    public static class TL_photoCachedSize extends PhotoSize { }

    public static class TL_photoPathSize extends PhotoSize { }

    public static class TL_photoSizeEmpty extends PhotoSize { }

    public static class TL_document extends Document { }

    public static class Document {
        public long id;
        public long access_hash;
        public byte[] file_reference;
        public long size;
        public java.util.ArrayList<PhotoSize> thumbs = new java.util.ArrayList<>();
        public java.util.ArrayList<DocumentAttribute> attributes = new java.util.ArrayList<>();
    }

    /** What a document is: Telegram declares every attribute's fields on this one class. */
    public static class DocumentAttribute {
        public boolean round_message;
        public boolean voice;
        public String file_name;
    }

    public static class TL_documentAttributeFilename extends DocumentAttribute { }

    public static class TL_documentAttributeVideo extends DocumentAttribute { }

    public static class TL_documentAttributeAudio extends DocumentAttribute { }

    public static class TL_documentAttributeAnimated extends DocumentAttribute { }

    public static class TL_documentAttributeSticker extends DocumentAttribute { }

    /** The kind of message a search is for. */
    public static class MessagesFilter { }

    public static class TL_inputMessagesFilterEmpty extends MessagesFilter { }

    public static class TL_inputMessagesFilterPhotos extends MessagesFilter { }

    public static class TL_inputMessagesFilterDocument extends MessagesFilter { }

    public static class TL_inputMessagesFilterUrl extends MessagesFilter { }

    public static class TL_inputPeerEmpty extends InputPeer { }

    /** The search inside a chat, and the shared media pages. */
    public static class TL_messages_search extends TLObject {
        public int flags;
        public InputPeer peer;
        public String q;
        public InputPeer from_id;
        public InputPeer saved_peer_id;
        public java.util.ArrayList<Reaction> saved_reaction = new java.util.ArrayList<>();
        public int top_msg_id;
        public MessagesFilter filter;
        public int min_date;
        public int max_date;
        public int offset_id;
        public int add_offset;
        public int limit;
        public int max_id;
        public int min_id;
        public long hash;
    }

    /** The search in every chat. */
    public static class TL_messages_searchGlobal extends TLObject {
        public int flags;
        public boolean broadcasts_only;
        public boolean groups_only;
        public boolean users_only;
        public int folder_id;
        public String q;
        public MessagesFilter filter;
        public int min_date;
        public int max_date;
        public int offset_rate;
        public InputPeer offset_peer;
        public int offset_id;
        public int limit;
        public InputChannel community;
    }

    /** An answer with messages in it. */
    public static class messages_Messages extends TLObject {
        public java.util.ArrayList<Message> messages = new java.util.ArrayList<>();
        public java.util.ArrayList<Chat> chats = new java.util.ArrayList<>();
        public java.util.ArrayList<User> users = new java.util.ArrayList<>();
        public int flags;
        public int count;
        public int next_rate;
    }

    public static class TL_messages_messagesSlice extends messages_Messages { }

    /** Deleting messages in a private chat or a basic group, which names no chat. */
    public static class TL_messages_deleteMessages extends TLObject {
        public int flags;
        public boolean revoke;
        public java.util.ArrayList<Integer> id = new java.util.ArrayList<>();
    }

    /** Deleting messages in a supergroup or channel. */
    public static class TL_channels_deleteMessages extends TLObject {
        public InputChannel channel;
        public java.util.ArrayList<Integer> id = new java.util.ArrayList<>();
    }

    /** What the server says to a deletion. */
    public static class TL_messages_affectedMessages extends TLObject {
        public int pts;
        public int pts_count;
    }

    /** Asking for the list of blocked users. */
    public static class TL_contacts_getBlocked extends TLObject {
        public int flags;
        public boolean my_stories_from;
        public int offset;
        public int limit;
    }

    /** Taking one off that list. */
    public static class TL_contacts_unblock extends TLObject {
        public int flags;
        public boolean my_stories_from;
        public InputPeer id;
    }

    public static class TL_peerBlocked {
        public Peer peer_id;
        public int date;
    }

    /** One page of the list of blocked users. */
    public static class contacts_Blocked extends TLObject {
        public java.util.ArrayList<TL_peerBlocked> blocked = new java.util.ArrayList<>();
        public java.util.ArrayList<Chat> chats = new java.util.ArrayList<>();
        public java.util.ArrayList<User> users = new java.util.ArrayList<>();
        public int count;
    }

    /** A secret chat. */
    public static class EncryptedChat { }

    /** The typing, recording or uploading status shown in a chat. */
    public static class TL_messages_setTyping {
        public InputPeer peer;
        public SendMessageAction action;
    }

    /** Marks voice messages and mentions as played or seen, by message id alone. */
    public static class TL_messages_readMessageContents {
        public java.util.ArrayList<Integer> id = new java.util.ArrayList<>();
    }

    /** The same in a supergroup or channel, which names the chat too. */
    public static class TL_channels_readMessageContents {
        public InputChannel channel;
        public java.util.ArrayList<Integer> id = new java.util.ArrayList<>();
    }

    /** The same status in a secret chat. */
    public static class TL_messages_setEncryptedTyping {
        public TL_inputEncryptedChat peer;
    }

    /** A person, with the fields Special contacts compares. */
    public static class User extends TLObject {
        public long id;
        public long access_hash;
        public String first_name;
        public String last_name;
        public String username;
        public java.util.ArrayList<TL_username> usernames = new java.util.ArrayList<>();
        public String phone;
        public UserProfilePhoto photo;
        public UserStatus status;
        public boolean self;
        public boolean contact;
        public boolean mutual_contact;
        public boolean deleted;
        public boolean bot;
        public boolean bot_forum_view;
        public boolean min;
    }

    public static class TL_user extends User { }

    public static class TL_userEmpty extends User { }

    public static class TL_username {
        public boolean editable;
        public boolean active;
        public String username;
    }

    /** Telegram keeps the last seen time of an offline status in expires too. */
    public static class UserStatus {
        public int expires;
    }

    public static class TL_userStatusOnline extends UserStatus { }

    public static class TL_userStatusOffline extends UserStatus { }

    public static class TL_userStatusRecently extends UserStatus { }

    public static class TL_userStatusLastWeek extends UserStatus { }

    public static class TL_userStatusLastMonth extends UserStatus { }

    public static class TL_userStatusEmpty extends UserStatus { }

    public static class UserProfilePhoto {
        public long photo_id;
        public boolean personal;
        public int dc_id;
    }

    public static class TL_userProfilePhoto extends UserProfilePhoto { }

    public static class TL_userProfilePhotoEmpty extends UserProfilePhoto { }

    /** What a chat's typing line says someone is doing. */
    public static class SendMessageAction { }

    public static class TL_sendMessageTypingAction extends SendMessageAction { }

    public static class TL_sendMessageCancelAction extends SendMessageAction { }

    public static class TL_sendMessageRecordAudioAction extends SendMessageAction { }

    /** A sign-in's answer, which a bot token sign-in hands to the login screen. */
    public static class TL_auth_authorization { }

    /** Requests a bot can't make, and the empty answers a bot account gets for them on the phone. */
    public static class TL_messages_getDialogs { }

    public static class TL_messages_getHistory extends TLObject {
        public InputPeer peer;
        public int offset_id;
        public int offset_date;
        public int add_offset;
        public int limit;
        public int max_id;
        public int min_id;
        public long hash;
    }

    public static class TL_contacts_getContacts { }

    public static class TL_messages_getAllStickers { }

    public static class TL_messages_getMaskStickers { }

    public static class TL_messages_getEmojiStickers { }

    public static class TL_messages_getFeaturedStickers { }

    public static class TL_messages_getFeaturedEmojiStickers { }

    /** Telegram fills some lists where it declares them and leaves others for the reader. */
    public static class TL_messages_dialogs {
        public java.util.ArrayList<Object> dialogs = new java.util.ArrayList<>();
        public java.util.ArrayList<Object> messages;
        public java.util.ArrayList<Object> chats;
        public java.util.ArrayList<Object> users;
        public int count;
    }

    public static class TL_messages_messages {
        public java.util.ArrayList<Object> messages;
        public java.util.ArrayList<Object> chats;
        public java.util.ArrayList<Object> users;
    }

    public static class TL_contacts_contacts {
        public java.util.ArrayList<Object> contacts;
        public java.util.ArrayList<Object> users;
        public int saved_count;
    }

    public static class TL_messages_allStickers {
        public long hash;
        public java.util.ArrayList<Object> sets;
    }

    public static class TL_messages_featuredStickers {
        public java.util.ArrayList<Object> sets;
        public java.util.ArrayList<Object> unread;
    }

    public static class TL_error {
        public int code;
        public String text;

        public TL_error() {}

        public TL_error(int code, String text) {
            this.code = code;
            this.text = text;
        }
    }

    /** Somebody in a voice chat, with Telegram's names for their camera and shared screen. */
    public static class GroupCallParticipant {
        public Peer peer;
        public boolean self;
        public String videoEndpoint;
        public String presentationEndpoint;
    }
}
