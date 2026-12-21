package android.net;

import android.os.Parcel;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Minimal pure-JVM {@link Uri} stub for testing {@code AzotaRuntime.handleIntent}
 * without Robolectric. Opaque URIs throw {@link UnsupportedOperationException} from
 * {@link #getQueryParameter(String)} to mirror Android's real {@code Uri} contract.
 */
public final class AzotaTestUri extends Uri {
    private final boolean hierarchical;
    private final String scheme;
    private final String host;
    private final Map<String, String> queryParams;

    public AzotaTestUri(boolean hierarchical, String scheme, String host, Map<String, String> queryParams) {
        this.hierarchical = hierarchical;
        this.scheme = scheme;
        this.host = host;
        this.queryParams = queryParams != null ? queryParams : Collections.emptyMap();
    }

    @Override
    public boolean isHierarchical() {
        return hierarchical;
    }

    @Override
    public boolean isRelative() {
        return scheme == null;
    }

    @Override
    public String getScheme() {
        return scheme;
    }

    @Override
    public String getHost() {
        return host;
    }

    @Override
    public String getQueryParameter(String key) {
        if (!hierarchical) {
            throw new UnsupportedOperationException("This isn't a hierarchical URI.");
        }
        return queryParams.get(key);
    }

    @Override
    public String getSchemeSpecificPart() {
        return null;
    }

    @Override
    public String getEncodedSchemeSpecificPart() {
        return null;
    }

    @Override
    public String getAuthority() {
        return host;
    }

    @Override
    public String getEncodedAuthority() {
        return host;
    }

    @Override
    public String getUserInfo() {
        return null;
    }

    @Override
    public String getEncodedUserInfo() {
        return null;
    }

    @Override
    public int getPort() {
        return -1;
    }

    @Override
    public String getPath() {
        return null;
    }

    @Override
    public String getEncodedPath() {
        return null;
    }

    @Override
    public String getQuery() {
        return null;
    }

    @Override
    public String getEncodedQuery() {
        return null;
    }

    @Override
    public String getFragment() {
        return null;
    }

    @Override
    public String getEncodedFragment() {
        return null;
    }

    @Override
    public List<String> getPathSegments() {
        return Collections.emptyList();
    }

    @Override
    public String getLastPathSegment() {
        return null;
    }

    @Override
    public String toString() {
        return scheme + (hierarchical ? "://" + host : ":");
    }

    @Override
    public Builder buildUpon() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        throw new UnsupportedOperationException();
    }
}
