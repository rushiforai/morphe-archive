package org.ungoogled.car;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.net.UrlQuerySanitizer;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.car.app.CarAppService;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.Session;
import androidx.car.app.validation.HostValidator;

import org.ungoogled.ui.Shapes;

/**
 * Experimental: Maps as a Car App Library navigation app, so Android Auto lists it (it does not list
 * a re-signed Maps through Maps' own projection service). Step 1: show that the host accepts the app
 * and hands over a Surface.
 */
public final class MapsCarAppService extends CarAppService {
    private static final String MAPS_NAVIGATE = "android.intent.action.NAVIGATE";

    @Override
    public void onCreate() {
        super.onCreate();
        // Android Auto can start Maps without attaching a phone activity.
        Shapes.refreshNavZoom(this);
    }

    @NonNull
    @Override
    public HostValidator createHostValidator() {
        // The host of a sideloaded app is Android Auto itself; accept any host while this is a probe.
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR;
    }

    @NonNull
    @Override
    public Session onCreateSession() {
        return new Session() {
            private MapsCarScreen screen;

            @NonNull
            @Override
            public Screen onCreateScreen(@NonNull Intent intent) {
                screen = new MapsCarScreen(getCarContext(), this);
                onNewIntent(intent);
                return screen;
            }

            @Override
            public void onCarConfigurationChanged(@NonNull Configuration configuration) {
                if (screen != null) screen.carConfigurationChanged();
            }

            @Override
            public void onNewIntent(@NonNull Intent intent) {
                if (screen == null) return;
                if (isStopNavigation(intent)) {
                    Log.i("UA-CAR-NAV", "Received voice intent to stop navigation");
                    screen.stopNavigation();
                    return;
                }
                Intent destination = projectedNavigation(intent);
                if (intent.getData() != null) {
                    Log.d("UA-CAR-NAV", "Car intent action=" + intent.getAction() + " scheme=" + intent.getScheme()
                            + " forwarded=" + (destination != null));
                }
                if (destination != null) screen.navigate(destination);
            }
        };
    }

    private static boolean isStopNavigation(Intent intent) {
        Uri data = intent.getData();
        if (data == null) return false;
        String action = intent.getAction();
        if ("geo.action".equals(data.getScheme())) {
            return Intent.ACTION_VIEW.equals(action)
                    && "exit_navigation".equals(new UrlQuerySanitizer(data.toString()).getValue("act"));
        }
        // Android Auto can rewrite VIEW to NAVIGATE for Gemini's Maps-specific EXIT_NAVIGATION command.
        return (Intent.ACTION_VIEW.equals(action) || CarContext.ACTION_NAVIGATE.equals(action))
                && "google.maps".equals(data.getScheme()) && "maps.google.com".equals(data.getAuthority())
                && "/".equals(data.getPath()) && "9".equals(data.getQueryParameter("act"));
    }

    /** Translate the host's action to the one Maps' own car UI understands. */
    private static Intent projectedNavigation(Intent intent) {
        Uri destination = intent.getData();
        if (destination == null || TextUtils.isEmpty(destination.getEncodedSchemeSpecificPart())) return null;
        String action = intent.getAction();
        boolean navigate = CarContext.ACTION_NAVIGATE.equals(action) || MAPS_NAVIGATE.equals(action);
        String scheme = destination.getScheme();
        boolean search = Intent.ACTION_VIEW.equals(action) || Intent.ACTION_SEARCH.equals(action);
        if ("geo".equals(scheme)) {
            Uri searchLink = projectedGeoSearch(destination, action);
            if (searchLink != null) return projectedIntent(intent, Intent.ACTION_VIEW, searchLink);
            if (navigate || Intent.ACTION_VIEW.equals(action)) return projectedIntent(intent, MAPS_NAVIGATE, destination);
        }
        if (!navigate && !search) return null;
        if (isMapsSearchLink(destination)) {
            return projectedIntent(intent, Intent.ACTION_VIEW, destination);
        }
        if ("google.navigation".equals(scheme)) {
            return projectedIntent(intent, Intent.ACTION_VIEW, destination);
        }
        // Assistant can send a second command after Maps offers several destinations.
        if ("geo.action".equals(scheme)) {
            UrlQuerySanitizer params = new UrlQuerySanitizer(destination.toString());
            if ("select_search_result".equals(params.getValue("act")) && params.getValue("id") != null) {
                return projectedIntent(intent, Intent.ACTION_VIEW, destination);
            }
        }
        if ("google.maps".equals(scheme) && "maps.google.com".equals(destination.getAuthority())
                && "/".equals(destination.getPath()) && destination.getQueryParameter("act") != null) {
            return projectedIntent(intent, Intent.ACTION_VIEW, destination);
        }
        return null;
    }

    private static Uri projectedGeoSearch(Uri uri, String action) {
        boolean search = Intent.ACTION_VIEW.equals(action) || Intent.ACTION_SEARCH.equals(action);
        String data = uri.getEncodedSchemeSpecificPart();
        // Gearhead rewrites an unresolved Maps search to CAL NAVIGATE with only geo:0,0?q=...
        // Resolved coordinates and navigation intents carrying route options use the existing path.
        boolean hostQuery = CarContext.ACTION_NAVIGATE.equals(action) && data.startsWith("0,0?");
        if (!search && !hostQuery) return null;
        int queryStart = data.indexOf('?');
        if (queryStart < 0 || queryStart == data.length() - 1) return null;
        Uri.Builder builder = new Uri.Builder().scheme("https").authority("maps.google.com").path("/maps")
                .encodedQuery(data.substring(queryStart + 1));
        Uri link = builder.build();
        String query = link.getQueryParameter("q");
        if (search) return !TextUtils.isEmpty(query) || link.getQueryParameter("results") != null ? link : null;
        if (TextUtils.isEmpty(query) || link.getQueryParameterNames().size() != 1) return null;
        // Use Maps' navigation search so it can resolve one destination or show multiple matching places.
        return builder.appendQueryParameter("nav", "1").build();
    }

    private static boolean isMapsSearchLink(Uri uri) {
        String scheme = uri.getScheme();
        if (!"https".equals(scheme) && !"http".equals(scheme)) return false;
        String authority = uri.getAuthority();
        if (!"maps.google.com".equals(authority) && !"www.google.com".equals(authority)) return false;
        String path = uri.getPath();
        if (!"/maps".equals(path) && !"/maps/".equals(path)
                && !("maps.google.com".equals(authority) && "/".equals(path))) return false;
        return uri.getQueryParameter("q") != null || uri.getQueryParameter("results") != null
                || uri.getQueryParameter("daddr") != null;
    }

    private static Intent projectedIntent(Intent source, String action, Uri data) {
        return new Intent(action, data).putExtras(source);
    }
}
