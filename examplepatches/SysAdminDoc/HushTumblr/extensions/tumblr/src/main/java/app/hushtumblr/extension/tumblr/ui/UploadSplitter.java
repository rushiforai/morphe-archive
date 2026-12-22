/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import okhttp3.FormBody;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Sends a post saved with more than 20 new images in turns (#21, {@link UploadSplit} has the why). It
 * sits first among every OkHttp client's interceptors, ahead of the ones that sign and send Tumblr's
 * requests, so each request it makes is signed like the app's own. Any other request, and a save it
 * can't read or split, goes on as the app wrote it. It goes by More images per post's switch, like
 * the raised limit it comes with: switched off or paused, a save goes as the app wrote it.
 */
public final class UploadSplitter implements Interceptor {
    private static final UploadSplitter INSTANCE = new UploadSplitter();

    /** What the report counts each time a save goes up in turns. */
    static final String SPLIT = "upload split";

    private UploadSplitter() {
    }

    /**
     * Called first thing in OkHttpClient.Builder.build(): puts the splitter in front of the client's
     * interceptors, once, when the raised image limit is in this build.
     */
    public static void install(OkHttpClient.Builder builder) {
        try {
            if (!PatchFamily.Capability.IMAGE_LIMIT.installed()) return;
            List<Interceptor> interceptors = builder.interceptors();
            for (Interceptor each : interceptors) if (each instanceof UploadSplitter) return;
            interceptors.add(0, INSTANCE);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MORE_IMAGES_PER_POST, SPLIT, failure);
        }
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Turns turns = turns(request);
        if (turns == null) return chain.proceed(request);
        HookStatus.counted(FamilyNames.MORE_IMAGES_PER_POST, SPLIT);
        return turns.send(chain);
    }

    /** The turns [request] goes up in, or null when it goes as it is. */
    private static Turns turns(Request request) {
        try {
            HttpUrl url = request.url();
            String path = url.encodedPath();
            if (!UploadSplit.savesPost(request.method(), url.host(), path)) return null;
            RequestBody body = request.body();
            if (!(body instanceof MultipartBody)) return null;
            MultipartBody multipart = (MultipartBody) body;
            MultipartBody.Part json = null;
            Map<String, MultipartBody.Part> files = new LinkedHashMap<>();
            for (MultipartBody.Part part : multipart.parts()) {
                Headers headers = part.headers();
                String disposition = headers == null ? null : headers.get("Content-Disposition");
                String name = UploadSplit.partName(disposition);
                if (name == null) return null;
                if (UploadSplit.isFile(disposition)) {
                    if (files.put(name, part) != null) return null;
                } else if ("json".equals(name) && json == null) {
                    json = part;
                } else {
                    return null;
                }
            }
            if (json == null || files.size() <= UploadSplit.MOST_NEW_FILES || !MoreImages.on()) return null;
            String text = new String(UploadSplit.bytesOf(json.body()), StandardCharsets.UTF_8);
            UploadSplit split = UploadSplit.of(text, files.keySet());
            if (split == null) return null;
            return new Turns(request, multipart, json, files, split, UploadSplit.blog(path), UploadSplit.editedId(path));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MORE_IMAGES_PER_POST, SPLIT, failure);
            return null;
        }
    }

    private static final class Turns {
        private final Request request;
        private final MultipartBody multipart;
        private final MultipartBody.Part json;
        private final Map<String, MultipartBody.Part> files;
        private final UploadSplit split;
        private final String blog;
        private final String edited;

        Turns(Request request, MultipartBody multipart, MultipartBody.Part json, Map<String, MultipartBody.Part> files,
              UploadSplit split, String blog, String edited) {
            this.request = request;
            this.multipart = multipart;
            this.json = json;
            this.files = files;
            this.split = split;
            this.blog = blog;
            this.edited = edited;
        }

        /**
         * Each turn, then the post fetched back to learn how Tumblr stored its images. A new post that
         * fails after its draft is made has the draft deleted, so the app's retry doesn't leave a second
         * one, and the app gets the failing answer either way.
         */
        Response send(Chain chain) throws IOException {
            boolean newPost = edited == null;
            String id = edited;
            int steps = split.steps();
            for (int step = 0; step < steps; step++) {
                boolean last = step == steps - 1;
                Response answer;
                try {
                    MultipartBody body = body(step, newPost);
                    answer = chain.proceed(newPost && step == 0 ? write(request.url(), "POST", body) : write(postUrl(id), "PUT", body));
                } catch (IOException | RuntimeException failure) {
                    if (newPost && id != null) delete(chain, id);
                    throw failure;
                }
                if (!answer.isSuccessful()) {
                    if (newPost && id != null) delete(chain, id);
                    return answer;
                }
                if (last) return newPost ? created(answer) : answer;
                try {
                    String said = read(answer);
                    if (said == null) {
                        if (newPost && id != null) delete(chain, id);
                        return failed(answer, "Tumblr's answer couldn't be read.");
                    }
                    if (newPost && step == 0) {
                        id = UploadSplit.createdId(said);
                        if (id == null) return failed(answer, "The new post's id didn't come back.");
                    }
                    Response fetched = chain.proceed(fetch(postUrl(id)));
                    if (!fetched.isSuccessful()) {
                        if (newPost) delete(chain, id);
                        return fetched;
                    }
                    String stored = read(fetched);
                    if (stored == null || !split.took(step, stored)) {
                        if (newPost) delete(chain, id);
                        return failed(answer, "The images didn't come back as they were sent.");
                    }
                } catch (org.json.JSONException unreadable) {
                    if (newPost && id != null) delete(chain, id);
                    return failed(answer, "Tumblr's answer couldn't be read.");
                } catch (IOException | RuntimeException failure) {
                    if (newPost && id != null) delete(chain, id);
                    throw failure;
                }
            }
            throw new IllegalStateException("no turns");
        }

        /** Turn [step]'s body: its JSON, then the files it carries, with the app's own boundary and headers. */
        private MultipartBody body(int step, boolean newPost) {
            byte[] text;
            try {
                text = split.request(step, newPost).toString().getBytes(StandardCharsets.UTF_8);
            } catch (org.json.JSONException impossible) {
                throw new IllegalStateException(impossible);
            }
            MultipartBody.Builder builder = new MultipartBody.Builder(multipart.boundary()).setType(multipart.type());
            builder.addPart(json.headers(), RequestBody.create(text, json.body().contentType()));
            for (Map.Entry<String, MultipartBody.Part> file : files.entrySet()) {
                if (split.files(step).contains(file.getKey())) builder.addPart(file.getValue().headers(), file.getValue().body());
            }
            return builder.build();
        }

        /** The app's address moved to [path], without the save's own query, which isn't this request's. */
        private HttpUrl at(String path) {
            return request.url().newBuilder().encodedPath(path).encodedQuery(null).build();
        }

        private HttpUrl postUrl(String id) {
            return at("/v2/blog/" + blog + "/posts/" + id);
        }

        private Request write(HttpUrl url, String method, RequestBody body) {
            return request.newBuilder().url(url).method(method, body).removeHeader("Content-Length").removeHeader("Content-Type").build();
        }

        private Request fetch(HttpUrl url) {
            return request.newBuilder().url(url).get().removeHeader("Content-Length").removeHeader("Content-Type").build();
        }

        /** Deletes the draft a failed new post left, the way the app deletes a post. */
        private void delete(Chain chain, String id) {
            try {
                RequestBody form = new FormBody.Builder().add("id", id).build();
                chain.proceed(write(at("/v2/blog/" + blog + "/post/delete"), "POST", form)).close();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MORE_IMAGES_PER_POST, "upload split draft delete", failure);
            }
        }

        /** The last edit's answer as the app's create expects it. */
        private Response created(Response answer) throws IOException {
            String said;
            try {
                said = ReplyText.read(answer);
            } catch (IOException | RuntimeException failure) {
                answer.close();
                throw failure;
            }
            // Too big or still encoded: the reply goes on unread, with the status the app's create expects.
            if (said == null) return answer.newBuilder().code(201).message("Created").build();
            try {
                return answer.newBuilder().code(201).message("Created").removeHeader("Content-Length")
                        .body(ResponseBody.create(UploadSplit.asCreated(said), jsonType())).build();
            } catch (org.json.JSONException unreadable) {
                return answer.newBuilder().code(201).message("Created").removeHeader("Content-Length")
                        .body(ResponseBody.create(said, jsonType())).build();
            }
        }

        private Response failed(Response answer, String detail) {
            return answer.newBuilder().code(400).message("Bad Request").removeHeader("Content-Length").removeHeader("Content-Encoding")
                    .body(ResponseBody.create(UploadSplit.failure(detail), jsonType())).build();
        }
    }

    /** [response]'s text, closing it either way. Null when it's too big or still encoded to read. */
    private static String read(Response response) throws IOException {
        try {
            return ReplyText.read(response);
        } finally {
            response.close();
        }
    }

    private static MediaType jsonType() {
        return MediaType.parse("application/json; charset=utf-8");
    }
}
