/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.entity;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import android.content.Context;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.crimera.downloader.MediaType;
import app.morphe.extension.instagram.constants.PostType;

import com.instagram.common.session.UserSession;

/**
 * A media item. Its own fields are read by json key ({@link Entity#byKey}): 458 inlined the media
 * getters into their callers. The models it holds (caption, image info, music, audio) keep their
 * getters, whose names the patch fills in.
 */
public class MediaData extends Entity {
    private final Object obj;
    private final UserSession userSession;

    public MediaData(Object obj) {
        super(obj);
        this.obj = obj;
        this.userSession = null;
    }

    public MediaData(Object obj, UserSession userSession) {
        super(obj);
        this.obj = obj;
        this.userSession = userSession;
    }

    private Object key(String jsonKey) throws Exception {
        return Entity.byKey(this.obj, jsonKey);
    }

    public String getShortcode() {
        long instaId = Long.valueOf(this.getPostID());

        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";

        // Handle the edge case where the ID is 0
        if (instaId == 0) {
            return String.valueOf(alphabet.charAt(0));
        }

        StringBuilder shortCode = new StringBuilder();

        while (instaId > 0) {
            int remainder = (int) (instaId % 64);
            shortCode.append(alphabet.charAt(remainder));
            instaId = instaId / 64;
        }

        return shortCode.reverse().toString();
    }

    public String getPostID() {
        try {
            String postId_ts = String.valueOf(this.key("id"));
            return postId_ts.split("_")[0];
        } catch (Exception e) {
        }
        return "0";
    }

    public PostType getPostType() {
        try{
            String postType = this.getPostTypeKey().toLowerCase();
            if(postType.equals("clips")){
                return PostType.REEL;
            }
            if(postType.equals("story")){
                return PostType.STORY;
            }
            if(postType.contains("carousel")){
                return PostType.CAROUSEL;
            }
        } catch (Exception e) {

        }
        return PostType.POST;
    }

    private String getPostTypeKey() throws Exception {
        return (String) this.key("product_type");
    }

    private List<MediaData> getCarouselMediaData() throws Exception {
        List<MediaData> carouselMediaData = new ArrayList<>();
        List<Object> mediaList = this.getMediaList();
        if (mediaList.isEmpty()){
            carouselMediaData.add(new MediaData(this.obj, this.userSession));
        } else {
            mediaList.forEach(item->{
                carouselMediaData.add(new MediaData(item, this.userSession));
            });
        }
        return carouselMediaData;
    }

    public String getMediaPkId() throws Exception {
        Object pk = this.key("pk");
        return pk != null ? String.valueOf(pk) : null;
    }

    /** MediaType.VIDEO's id, the value "media_type" holds for a video (the patch checks it). */
    private static final int VIDEO_MEDIA_TYPE = 2;

    public boolean isVideo() throws Exception {
        Object type = this.key("media_type");
        return type instanceof Integer && (Integer) type == VIDEO_MEDIA_TYPE;
    }

    public boolean hasAudio() throws Exception {
        return this.getAudioMedia() != null;
    }

    private String getMediaExtension(MediaType mediaType) throws Exception {
        String imageExtension = ".jpg";
        String videoExtension = ".mp4";
        // Voice messages are AAC in an MP4 container (ftypisom/mp41), not MP3. Naming them
        // .mp3 makes the media scanner reject the file, so it never appears in the gallery.
        String audioExtension = ".m4a";

        if (mediaType.equals(MediaType.ANY)) {
            if (this.isVideo()) {
                return videoExtension;
            }
            return imageExtension;
        }

        if (mediaType.equals(MediaType.IMAGE)) return imageExtension;
        if (mediaType.equals(MediaType.VIDEO)) return videoExtension;
        if (mediaType.equals(MediaType.AUDIO)) return audioExtension;

        // Default fallback just in case.
        return imageExtension;
    }

    public String getDownloadFilename(MediaType mediaType) throws Exception {
        String mediaPkId = this.getMediaPkId();
        String extension = this.getMediaExtension(mediaType);
        return mediaPkId + extension;
    }

    public String getVariantFileName(MediaInterface mediaIntfData) throws Exception {
        String mediaPkId = this.getMediaPkId();
        String variantTag = mediaIntfData.getVariantTag();
        String extension = this.getMediaExtension(mediaIntfData.getMediaType());
        return mediaPkId + "_" +variantTag + extension;
    }

    /** The media's owner. (The session-aware helper piko used for it is gone from 458.) */
    public UserData getUserData() throws Exception {
        Object user = this.key("user");
        return user != null ? new UserData(user) : null;
    }

    /** The users mentioned in a story: each mention's user, through the mention's getter (name set by the patch). */
    public HashSet<UserData> getMentionSet() throws Exception {
        Object result = this.key("reel_mentions");
        if (result != null) {
            List userInteractionList = (List) result;
            HashSet<UserData> userDataHashSet = new HashSet<>();
            for(Object data:userInteractionList){
                Object userData = super.getMethod(data, "mentionUserGetter");
                userDataHashSet.add(new UserData(userData));
            }
            return userDataHashSet;
        }
        return null;
    }

    public List<Object> getMediaList() throws Exception {
        List mediaList = (List) this.key("carousel_media");
        if (mediaList != null) {
            return mediaList;
        }
        return Arrays.asList(this.obj);
    }

    public int getCarouselSize() throws Exception {
        return this.getMediaList().size();
    }

    public MediaData getMediaAt(int position) throws Exception {
        List<MediaData> mediaList = this.getCarouselMediaData();

        int safePosition = Math.max(0, Math.min(position, mediaList.size() - 1));
        return mediaList.get(safePosition);
    }

    public List getVideoVariants() throws Exception {
        List variantList = (List) this.key("video_versions");
        if (variantList == null) return null;

        List<VideoData> videoList = new ArrayList<>();
        variantList.forEach(item -> videoList.add(new VideoData(item)));
        return videoList;
    }

    /** The image candidates: the media's image info, then its candidates getter (name set by the patch). */
    public List getImageVariants() throws Exception {
        Object imageInfoObject = this.key("image_versions2");
        List variantList = (List) super.getMethod(imageInfoObject, "candidatesGetter");

        List<ImageData> imageList = new ArrayList<>();
        variantList.forEach(item -> imageList.add(new ImageData(item)));
        return imageList;
    }

    public String getVideoLink() throws Exception {
        List<VideoData> videoDataList = this.getVideoVariants();
        if(videoDataList!=null){
            return videoDataList.get(0).getUrl();
        }
        return null;
    }

    public String getImageLink() throws Exception {
        List<ImageData> imageDataList = this.getImageVariants();
        if(imageDataList!=null){
            return imageDataList.get(0).getUrl();
        }
        return null;
    }


    public String getMediaLink() throws Exception {
        return this.isVideo() ? this.getVideoLink() : this.getImageLink();
    }

    /** A reel's original sound: its clips metadata, then that model's original sound getter (name set by the patch). */
    private OriginalSoundDataIntf getOriginalSoundDataIntf() throws Exception {
        Object clipsMetadata = this.key("clips_metadata");
        if (clipsMetadata == null) return null;
        Object result = clipsMetadata.getClass().getMethod("originalSoundGetter").invoke(clipsMetadata);
        if (result != null) {
            return new OriginalSoundDataIntf(result);
        }
        return null;
    }

    /**
     * The media's music, from the first of its two music-carrying models that has one: each
     * model by its json key, then its MusicInfo getter (names set by the patch).
     */
    private TrackDataIntf getTrackDataIntf() throws Exception {
        Object musicInfo = musicInfoOf("clips_metadata", "clipsMusicInfoGetter");
        if (musicInfo == null) musicInfo = musicInfoOf("music_metadata", "musicMusicInfoGetter");
        return musicInfo == null ? null : new TrackDataIntf(musicInfo);
    }

    private Object musicInfoOf(String modelKey, String musicInfoGetter) throws Exception {
        Object model = this.key(modelKey);
        return model == null ? null : model.getClass().getMethod(musicInfoGetter).invoke(model);
    }

    public AudioMediaInterface getAudioMedia() throws Exception {
        AudioMediaInterface originalSoundDataIntf = this.getOriginalSoundDataIntf();
        if (originalSoundDataIntf != null) {
            return originalSoundDataIntf;
        }

        AudioMediaInterface TrackDataIntf = this.getTrackDataIntf();
        if (TrackDataIntf != null) {
            return TrackDataIntf;
        }
        return null;
    }

    /** The caption: the media's caption, then the caption's text getter (name set by the patch). */
    public String getDescriptionText() throws Exception {
        Object caption = this.key("caption");
        return caption != null ? (String) caption.getClass().getMethod("captionTextGetter").invoke(caption) : null;
    }

    /** A voice note's URL: the media's audio, then the audio's URL getter (name set by the patch). */
    public String getMessageAudioUrl() throws Exception {
        Object audioIntfObject = this.key("audio");
        return audioIntfObject != null ? (String) super.getMethod(audioIntfObject, "audioUrlGetter") : null;
    }

}
