package com.facebook.messaging.model.attachment;

/**
 * One attachment on a message, shaped like Messenger's: the media it holds sits in a field named nothing useful, and which
 * kind it is shows only in that field's type.
 */
public final class Attachment {
    public int A00;
    public long A01;
    public AudioData A05;
    public ImageData A07;
    public VideoData A08;
    public String A0C;
    public String A0J;
    public String A0L;
    /** The type Messenger reads to tell a picture from anything else, "image/jpeg" or "video/mp4". */
    public String A0O;

    /**
     * An encrypted chat's attachment as the push translator builds it, with an id and a type and no media yet, or a copy
     * of one: the translator builds both from the one builder, so they say the same thing.
     */
    public static Attachment pushed(String id, String type) {
        Attachment attachment = new Attachment();
        attachment.A0L = id;
        attachment.A0O = type;
        return attachment;
    }

    public static Attachment audio(AudioData audio) {
        Attachment attachment = new Attachment();
        attachment.A05 = audio;
        attachment.A0L = "attachment-id";
        return attachment;
    }

    public static Attachment image(ImageData image) {
        Attachment attachment = new Attachment();
        attachment.A07 = image;
        attachment.A0L = "attachment-id";
        return attachment;
    }

    public static Attachment video(VideoData video) {
        Attachment attachment = new Attachment();
        attachment.A08 = video;
        return attachment;
    }
}
