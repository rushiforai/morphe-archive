package app.ch4s3r.extension.oebb;

import android.content.Context;
import android.graphics.Typeface;
import android.net.Uri;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressWarnings("unused")
public final class ReservedCoachLocationPatch {
    private static final String LOG_TAG = "ReservedCoachLocation";
    private static final String LIVE_INFO_URL = "https://live.oebb.at/backend/info";
    private static final String TICKET_SHOP_URL = "https://mobile.oebbtickets.at";
    private static final long FORMATION_CACHE_MILLIS = 50 * 1000;
    private static final long LIVE_REFRESH_MILLIS = 60 * 1000;
    private static final long FAILED_LOOKUP_RETRY_MILLIS = 55 * 1000;
    private static final int NETWORK_TIMEOUT_MILLIS = 10_000;
    private static final int PLATFORM_LAYOUT_ATTEMPTS = 5;
    private static final String BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android) AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36";
    private static final DateTimeFormatter SEAT_MAP_DEPARTURE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private static final ExecutorService networkWorker = Executors.newSingleThreadExecutor();
    private static final Map<String, CachedFormation> formationCache = new ConcurrentHashMap<>();
    private static final FormationMemory formationMemory = new FormationMemory();
    private static final Map<String, PlatformLayout> platformLayouts = new ConcurrentHashMap<>();
    private static final Map<String, String> ticketIdByConnectionId = new ConcurrentHashMap<>();
    private static final Map<String, Long> failedLookups = new ConcurrentHashMap<>();
    private static final Set<String> lookupsInFlight = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile Object latestUserTokens;

    private ReservedCoachLocationPatch() {
    }

    public static void rememberUserTokens(Object userTokens) {
        latestUserTokens = userTokens;
    }

    public static void rememberTicket(Object ticketInfoCard) {
        try {
            Object ticketId = fieldValue(ticketInfoCard, "id");
            Object connection = fieldValue(ticketInfoCard, "connection");
            String connectionKey = connection == null ? null : connectionKey(connection);
            if (ticketId != null && connectionKey != null) {
                ticketIdByConnectionId.put(connectionKey, ticketId.toString());
            }
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Could not remember a ticket", error);
        }
    }

    public static void showReservedCoaches(View connectionView, Object connection) {
        try {
            ReservationContainer container = existingContainer(connectionView);
            boolean isTicketCard = isOnTicketCard(connectionView);
            if (connection == null || !isTicketCard) {
                if (container != null) {
                    container.details.setVisibility(View.GONE);
                }
                return;
            }
            Context context = connectionView.getContext().getApplicationContext();
            String ticketId = ticketIdOf(connection);
            List<CalendarReservation> reservations = ticketId == null ? null : storedReservations(context, ticketId);
            if (ticketId != null && reservations == null) {
                loadReservations(context, ticketId, () -> showReservedCoaches(connectionView, connection), connectionView);
            }
            List<TrainRide> rides = trainRides(connection, reservations == null ? new ArrayList<>() : reservations);
            if (rides.isEmpty()) {
                if (container != null) {
                    container.details.setVisibility(View.GONE);
                }
                return;
            }
            if (container == null) {
                container = wrapInContainer(connectionView);
                if (container == null) {
                    return;
                }
            }
            container.setTag(connection);
            showRides(context, container, connectionView, rides);
        } catch (Throwable error) {
            Log.w(LOG_TAG, "Could not show the train formation", error);
        }
    }

    private static void showRides(Context context, ReservationContainer container, View connectionView, List<TrainRide> rides) {
        container.details.removeAllViews();
        container.details.setVisibility(View.VISIBLE);
        TextView styleSource = firstTextView(connectionView);
        Typeface typeface = styleSource == null ? Typeface.DEFAULT : styleSource.getTypeface();
        boolean german = isGerman();
        for (TrainRide ride : rides) {
            RidePanel panel = new RidePanel(container, typeface);
            panel.details.setText(ride.reservationLines.isEmpty() ? ride.trainName : String.join("\n", ride.reservationLines));
            panel.badge.setVisibility(View.GONE);
            panel.title.setText(ride.trainName);
            container.details.addView(panel.root);

            Object requestToken = new Object();
            panel.root.setTag(requestToken);
            Runnable liveRefresh = new Runnable() {
                @Override
                public void run() {
                    if (panel.root.getTag() != requestToken) {
                        return;
                    }
                    if (ride.reservation != null && needsSeatMap(context, ride)) {
                        loadCoachPlan(context, ride, () -> {
                            if (panel.root.getTag() == requestToken) {
                                refreshRide(context, ride, panel, german, requestToken);
                            }
                        }, panel.root);
                    }
                    refreshRide(context, ride, panel, german, requestToken);
                    if (panel.root.isAttachedToWindow() || !panel.root.isLaidOut()) {
                        panel.root.postDelayed(this, LIVE_REFRESH_MILLIS);
                    }
                }
            };
            liveRefresh.run();
        }
    }

    private static void refreshRide(Context context, TrainRide ride, RidePanel panel, boolean german, Object requestToken) {
        loadFormation(ride, formation -> {
            if (panel.root.getTag() == requestToken) {
                CoachPlan confirmedPlan = storedCoachPlan(context, ride);
                CoachPlan plan = confirmedPlan != null ? confirmedPlan : typicalCoachPlan(context, ride, formation);
                showFormation(ride, formation, plan, confirmedPlan == null && plan != null, panel, german);
            }
        }, panel.root);
    }

    private static void showFormation(TrainRide ride, TrainFormation formation, CoachPlan coachPlan, boolean typicalLayout,
                                      RidePanel panel, boolean german) {
        if (formation == null || formation.coaches.isEmpty()) {
            panel.formation.setVisibility(View.GONE);
            panel.footer.setVisibility(View.GONE);
            return;
        }
        Integer reservedCoachNumber = ride.reservation == null ? null : ride.reservation.coachNumber;
        FormationDiagram diagram = FormationDiagram.of(formation, reservedCoachNumber, ride.otherReservedCoaches(), coachPlan);
        panel.formation.setDiagram(diagram, german ? "Fahrtrichtung" : "Direction of travel");
        panel.formation.setVisibility(View.VISIBLE);
        boolean showCoachPlan = diagram.coachPlan != null && diagram.reservedSeatInMeters != null;
        if (showCoachPlan) {
            panel.coachPlan.setPlan(diagram.coachPlan, diagram.coachPlanHighXOnRight);
        }
        panel.coachPlan.setVisibility(showCoachPlan ? View.VISIBLE : View.GONE);

        String platform = CoachLocationText.platformLabel(formation.platformName, german);
        String sector = diagram.reservedCoachSector();
        boolean coachMissing = reservedCoachNumber != null && CoachLocator.locate(formation, reservedCoachNumber) == null;
        String title = coachMissing ? CoachLocationText.coachMissing(german)
                : sector != null ? CoachLocationText.sectorTitle(diagram, german)
                : platform != null ? platform : ride.trainName;
        panel.title.setText(title);
        panel.badge.setText(sector != null ? sector : formation.platformName == null ? "" : formation.platformName);
        panel.badge.setVisibility(panel.badge.getText().length() == 0 ? View.GONE : View.VISIBLE);

        String details = ride.reservationLines.isEmpty() ? ride.trainName : String.join("\n", ride.reservationLines);
        panel.details.setText(sector != null && platform != null ? platform + " · " + details : details);
        String hint = reservedCoachNumber == null ? null : CoachLocationText.boardingHint(diagram, german);
        String time = java.time.LocalTime.now().withSecond(0).withNano(0).toString();
        String footer = german ? "Live von ÖBB · aktualisiert " + time : "Live from ÖBB · updated " + time;
        if (typicalLayout && showCoachPlan) {
            footer += german ? " · typischer Wagenplan" : " · typical coach layout";
        }
        setTextOrHide(panel.footer, footer);
        panel.formation.setContentDescription(title + ". " + panel.details.getText() + (hint == null ? "" : ". " + hint));
        panel.root.post(() -> fitParentPager(panel.root));
    }

    private static void fitParentPager(View panelRoot) {
        View previous = null;
        for (View child = panelRoot; child.getParent() instanceof View; child = (View) child.getParent()) {
            View parent = (View) child.getParent();
            if (parent.getClass().getName().endsWith("ViewPager2")) {
                if (previous != null) {
                    keepPagerTallEnough(parent, previous);
                }
                return;
            }
            previous = child;
        }
    }

    private static void keepPagerTallEnough(View pager, View page) {
        growPagerToFit(pager, page);
        if (pager.getTag() instanceof PagerHeightKeeper) {
            ((PagerHeightKeeper) pager.getTag()).page = page;
            return;
        }
        PagerHeightKeeper keeper = new PagerHeightKeeper(page);
        pager.setTag(keeper);
        pager.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                view.post(() -> growPagerToFit(view, keeper.page)));
    }

    private static void growPagerToFit(View pager, View page) {
        if (page == null || page.getWidth() == 0 || page.getParent() == null) {
            return;
        }
        int widthSpec = View.MeasureSpec.makeMeasureSpec(page.getWidth(), View.MeasureSpec.EXACTLY);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        page.measure(widthSpec, heightSpec);
        int neededHeight = page.getMeasuredHeight() + pager.getPaddingTop() + pager.getPaddingBottom();
        ViewGroup.LayoutParams layoutParams = pager.getLayoutParams();
        if (pager.getHeight() < neededHeight && layoutParams.height != neededHeight) {
            layoutParams.height = neededHeight;
            pager.setLayoutParams(layoutParams);
        }
    }

    private static final class PagerHeightKeeper {
        View page;

        PagerHeightKeeper(View page) {
            this.page = page;
        }
    }

    private static void setTextOrHide(TextView view, String text) {
        view.setText(text == null ? "" : text);
        view.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    private static final class RidePanel {
        private static final int PANEL_COLOR = 0xFFF3F5F8;
        private static final int ACCENT_COLOR = 0xFFE2002A;
        private static final int TEXT_COLOR = 0xFF111827;
        private static final int SECONDARY_TEXT_COLOR = 0xFF4B5563;
        private static final int CAPTION_COLOR = 0xFF6B7280;

        final LinearLayout root;
        final TextView badge;
        final TextView title;
        final TextView details;
        final FormationView formation;
        final CoachPlanView coachPlan;
        final TextView footer;

        RidePanel(ViewGroup parent, Typeface typeface) {
            Context context = parent.getContext();
            root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
            background.setColor(PANEL_COLOR);
            background.setCornerRadius(dp(parent, 16));
            root.setBackground(background);
            int padding = dp(parent, 14);
            root.setPadding(padding, padding, padding, dp(parent, 10));
            LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            panelParams.topMargin = dp(parent, 12);
            root.setLayoutParams(panelParams);

            LinearLayout header = new LinearLayout(context);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(android.view.Gravity.CENTER_VERTICAL);

            badge = text(context, typeface, 20, 0xFFFFFFFF, true);
            badge.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable badgeBackground = new android.graphics.drawable.GradientDrawable();
            badgeBackground.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            badgeBackground.setColor(ACCENT_COLOR);
            badge.setBackground(badgeBackground);
            badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            int badgeSize = dp(parent, 44);
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(badgeSize, badgeSize);
            badgeParams.rightMargin = dp(parent, 12);
            header.addView(badge, badgeParams);

            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            title = text(context, typeface, 18, TEXT_COLOR, true);
            details = text(context, typeface, 14, SECONDARY_TEXT_COLOR, false);
            texts.addView(title);
            texts.addView(details);
            header.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            root.addView(header);

            formation = new FormationView(context);
            formation.setVisibility(View.GONE);
            LinearLayout.LayoutParams diagramParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            diagramParams.topMargin = dp(parent, 12);
            root.addView(formation, diagramParams);

            coachPlan = new CoachPlanView(context);
            coachPlan.setVisibility(View.GONE);
            coachPlan.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams planParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            planParams.topMargin = dp(parent, 8);
            root.addView(coachPlan, planParams);

            footer = text(context, typeface, 11, CAPTION_COLOR, false);
            footer.setVisibility(View.GONE);
            LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            footerParams.topMargin = dp(parent, 4);
            root.addView(footer, footerParams);
        }

        private static TextView text(Context context, Typeface typeface, int sizeSp, int color, boolean bold) {
            TextView view = new TextView(context);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
            view.setTextColor(color);
            view.setTypeface(typeface, bold ? Typeface.BOLD : Typeface.NORMAL);
            return view;
        }
    }

    private interface FormationCallback {
        void onFormation(TrainFormation formation);
    }

    private static void loadFormation(TrainRide ride, FormationCallback callback, View viewForMainThread) {
        String url = ride.liveInfoUrl();
        CachedFormation cached = formationCache.get(url);
        if (cached != null && cached.isFresh()) {
            callback.onFormation(formationMemory.keepLastKnownSeating(url, cached.formation));
            return;
        }
        TrainFormation lastKnownSeating = formationMemory.recall(url);
        if (lastKnownSeating != null) {
            callback.onFormation(lastKnownSeating);
        }
        networkWorker.execute(() -> {
            TrainFormation formation = null;
            try {
                for (int attempt = 0; attempt < PLATFORM_LAYOUT_ATTEMPTS; attempt++) {
                    formation = TrainFormationParser.parse(download(url, false));
                    if (formation == null || formation.platformLayout != null) {
                        break;
                    }
                }
                formation = withRememberedPlatformLayout(ride, formation);
            } catch (Throwable error) {
                Log.i(LOG_TAG, "No train formation for " + ride.trainName, error);
            }
            formationCache.put(url, new CachedFormation(formation));
            TrainFormation seatingToShow = formationMemory.keepLastKnownSeating(url, formation);
            viewForMainThread.post(() -> callback.onFormation(seatingToShow));
        });
    }

    private static TrainFormation withRememberedPlatformLayout(TrainRide ride, TrainFormation formation) {
        if (formation == null) {
            return null;
        }
        String platformKey = ride.platformKey();
        if (formation.platformLayout != null) {
            platformLayouts.put(platformKey, formation.platformLayout);
            return formation;
        }
        PlatformLayout rememberedLayout = platformLayouts.get(platformKey);
        return rememberedLayout == null
                ? formation
                : new TrainFormation(formation.platformName, formation.coaches, rememberedLayout);
    }

    private static void loadReservations(Context context, String ticketId, Runnable onLoaded, View viewForMainThread) {
        String lookupKey = "calendar:" + ticketId;
        if (!startLookup(lookupKey)) {
            return;
        }
        networkWorker.execute(() -> {
            try {
                String calendarJson = download(TICKET_SHOP_URL + "/api/order/v1/orderparts/"
                        + Uri.encode(ticketId) + "/calendar-information", true);
                CalendarReservation.parse(calendarJson, Locale.getDefault().getLanguage());
                CoachLocationStorage.of(context).saveCalendarJson(ticketId, calendarJson);
                viewForMainThread.post(onLoaded);
            } catch (Throwable error) {
                if (!(error instanceof java.io.IOException)) {
                    failedLookups.put(lookupKey, System.currentTimeMillis());
                }
                Log.i(LOG_TAG, "No reservation details for ticket " + ticketId, error);
            } finally {
                lookupsInFlight.remove(lookupKey);
            }
        });
    }

    private static void loadCoachPlan(Context context, TrainRide ride, Runnable onLoaded, View viewForMainThread) {
        String lookupKey = "plan:" + ride.rideKey();
        if (!startLookup(lookupKey)) {
            return;
        }
        networkWorker.execute(() -> {
            try {
                List<SeatMapCoach> coaches = downloadSeatMap(context, ride);
                rememberLayouts(context, ride, coaches);
                CoachPlan coachPlan = CoachPlan.of(coaches, ride.reservation.coachNumber, ride.seatsInReservedCoach());
                if (coachPlan == null) {
                    throw new IllegalStateException("Seat not found in the seat map");
                }
                CoachLocationStorage.of(context).savePlan(ride.rideKey(), coachPlan);
                viewForMainThread.post(onLoaded);
            } catch (Throwable error) {
                if (!(error instanceof java.io.IOException)) {
                    failedLookups.put(lookupKey, System.currentTimeMillis());
                }
                Log.i(LOG_TAG, "No seat map for " + ride.trainName, error);
            } finally {
                lookupsInFlight.remove(lookupKey);
            }
        });
    }

    private static List<SeatMapCoach> downloadSeatMap(Context context, TrainRide ride) throws Exception {
        try {
            ReservationRide reservationRide = reservationRideOf(context, ride);
            if (reservationRide != null) {
                return SeatMapParser.parse(download(ride.seatMapUrl(reservationRide), true));
            }
        } catch (java.io.IOException offline) {
            throw offline;
        } catch (Exception bookingLookupFailed) {
            Log.i(LOG_TAG, "No reservation system codes for " + ride.trainName, bookingLookupFailed);
        }
        TrainOrigin origin = TrainOrigin.parse(post(TrainOrigin.JOURNEY_SEARCH_URL,
                TrainOrigin.journeySearchRequest(ride.trainName, LocalDateTime.parse(ride.departure)), false),
                LocalDateTime.parse(ride.departure));
        return SeatMapParser.parse(download(ride.seatMapUrl(origin), true));
    }

    private static ReservationRide reservationRideOf(Context context, TrainRide ride) throws Exception {
        CoachLocationStorage storage = CoachLocationStorage.of(context);
        ReservationRide stored = storage.reservationRide(ride.rideKey());
        if (stored != null) {
            return stored;
        }
        LocalDateTime departure = LocalDateTime.parse(ride.departure);
        LocalDateTime searchFrom = departure.minusMinutes(10).withSecond(0).withNano(0);
        String trainNumber = ride.trainNumber.replaceAll("\\D", "");
        String travelActions = post(TICKET_SHOP_URL + ReservationRideLookup.TRAVEL_ACTIONS_PATH,
                ReservationRideLookup.travelActionRequest(ride.stationName, Integer.parseInt(ride.stationNumber),
                        ride.arrivalStationName, Integer.parseInt(ride.arrivalStationNumber), searchFrom), true);
        String timetableRequest = ReservationRideLookup.timetableRequest(travelActions, searchFrom);
        if (timetableRequest == null) {
            Log.i(LOG_TAG, "No reservation-only search for " + ride.trainName);
            return null;
        }
        String timetable = post(TICKET_SHOP_URL + ReservationRideLookup.TIMETABLE_PATH, timetableRequest, true);
        String[] timetableConnection = ReservationRideLookup.timetableConnection(timetable, trainNumber, departure);
        String connectionId = timetableConnection == null ? null : timetableConnection[0];
        if (connectionId == null) {
            Log.i(LOG_TAG, "Train " + ride.trainName + " not in the reservation timetable");
            return null;
        }
        String[] offer = ReservationRideLookup.reservationOffer(
                post(TICKET_SHOP_URL + ReservationRideLookup.OFFERS_PATH, ReservationRideLookup.offersRequest(connectionId), true));
        if (offer == null) {
            Log.i(LOG_TAG, "No reservation-only offer for " + ride.trainName);
            return null;
        }
        String details = post(TICKET_SHOP_URL + ReservationRideLookup.RESERVATION_DETAILS_PATH,
                ReservationRideLookup.reservationDetailsRequest(connectionId, offer[0], offer[1]), true);
        ReservationRide reservationRide = ReservationRideLookup.ride(details, timetableConnection[1]);
        if (reservationRide != null) {
            storage.saveReservationRide(ride.rideKey(), reservationRide);
        } else {
            int graphicalAt = details.indexOf("\"graphical\"");
            Log.i(LOG_TAG, "No graphical ride for " + ride.trainName + " as " + timetableConnection[1] + ": "
                    + (graphicalAt < 0 ? "none" : preview(details.substring(graphicalAt))));
        }
        return reservationRide;
    }

    private static String preview(String response) {
        return response.length() > 300 ? response.substring(0, 300) : response;
    }

    private static boolean startLookup(String lookupKey) {
        Long failedAt = failedLookups.get(lookupKey);
        if (failedAt != null && System.currentTimeMillis() - failedAt < FAILED_LOOKUP_RETRY_MILLIS) {
            return false;
        }
        return lookupsInFlight.add(lookupKey);
    }

    private static List<CalendarReservation> storedReservations(Context context, String ticketId) {
        String calendarJson = CoachLocationStorage.of(context).calendarJson(ticketId);
        if (calendarJson == null) {
            return null;
        }
        try {
            return CalendarReservation.parse(calendarJson, Locale.getDefault().getLanguage());
        } catch (Throwable corrupted) {
            return null;
        }
    }

    private static CoachPlan storedCoachPlan(Context context, TrainRide ride) {
        CoachPlan plan = ride.reservation == null ? null : CoachLocationStorage.of(context).plan(ride.rideKey());
        return plan == null ? null : plan.withReservedSeats(ride.seatsInReservedCoach());
    }

    private static CoachPlan typicalCoachPlan(Context context, TrainRide ride, TrainFormation formation) {
        if (ride.reservation == null || formation == null) {
            return null;
        }
        SeatCapacity capacity = null;
        for (Coach coach : formation.coaches) {
            if (!coach.isLocomotive && coach.number == ride.reservation.coachNumber) {
                capacity = coach.capacity;
            }
        }
        StoredLayout layout = CoachLayoutLibrary.bestMatch(storedLayouts(context), capacity, ride.reservation.coachNumber);
        if (layout == null) {
            return null;
        }
        CoachPlan plan = layout.plan.forCoach(ride.reservation.coachNumber).withReservedSeats(ride.seatsInReservedCoach());
        return plan.reservedSeats.isEmpty() ? null : plan;
    }

    private static boolean needsSeatMap(Context context, TrainRide ride) {
        CoachLocationStorage storage = CoachLocationStorage.of(context);
        return storage.plan(ride.rideKey()) == null || !storage.hasLayoutsLearnedFrom(ride.trainAndDate());
    }

    private static List<StoredLayout> storedLayouts(Context context) {
        return CoachLocationStorage.of(context).layouts();
    }

    private static void rememberLayouts(Context context, TrainRide ride, List<SeatMapCoach> coaches) {
        String learnedFrom = ride.trainAndDate();
        List<StoredLayout> layouts = new ArrayList<>();
        for (SeatMapCoach coach : coaches) {
            CoachPlan layoutPlan = coach.layoutId.isEmpty() ? null : CoachPlan.layoutOf(coaches, coach.number);
            if (layoutPlan != null) {
                layouts.add(StoredLayout.learnedFrom(coach, layoutPlan, learnedFrom));
            }
        }
        CoachLocationStorage.of(context).saveLayouts(layouts);
    }


    private static String download(String url, boolean signedIn) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(NETWORK_TIMEOUT_MILLIS);
        connection.setReadTimeout(NETWORK_TIMEOUT_MILLIS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", BROWSER_USER_AGENT);
        if (signedIn) {
            String accessToken = currentAccessToken();
            if (accessToken == null) {
                throw new IllegalStateException("Not signed in");
            }
            connection.setRequestProperty("AccessToken", accessToken);
            connection.setRequestProperty("Channel", "mob_andr");
            connection.setRequestProperty("Lang", isGerman() ? "de" : "en");
        }
        try {
            int status = connection.getResponseCode();
            if (status >= 400) {
                throw new IllegalStateException("HTTP " + status + " for " + url);
            }
            try (InputStream body = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = body.read(buffer)) != -1) {
                    bytes.write(buffer, 0, read);
                }
                return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String post(String url, String jsonBody, boolean signedIn) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(NETWORK_TIMEOUT_MILLIS);
        connection.setReadTimeout(NETWORK_TIMEOUT_MILLIS);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("User-Agent", BROWSER_USER_AGENT);
        if (signedIn) {
            String accessToken = currentAccessToken();
            if (accessToken == null) {
                throw new IllegalStateException("Not signed in");
            }
            connection.setRequestProperty("AccessToken", accessToken);
            connection.setRequestProperty("Channel", "mob_andr");
            connection.setRequestProperty("Lang", isGerman() ? "de" : "en");
        }
        try {
            try (java.io.OutputStream requestBody = connection.getOutputStream()) {
                requestBody.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
            if (connection.getResponseCode() >= 400) {
                throw new IllegalStateException("HTTP " + connection.getResponseCode() + " for " + url);
            }
            try (InputStream body = connection.getInputStream()) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = body.read(buffer)) != -1) {
                    bytes.write(buffer, 0, read);
                }
                return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String currentAccessToken() throws Exception {
        Object userTokens = latestUserTokens;
        Object accessToken = userTokens == null ? null : fieldValue(userTokens, "accessToken");
        return accessToken == null || accessToken.toString().isEmpty() ? null : accessToken.toString();
    }

    private static List<TrainRide> trainRides(Object connection, List<CalendarReservation> reservations) throws Exception {
        List<TrainRide> sectionRides = new ArrayList<>();
        for (Object section : sections(connection)) {
            TrainRide ride = trainRideOf(section);
            if (ride != null) {
                sectionRides.add(ride);
            }
        }
        TrainRide firstReservedRide = null;
        boolean german = isGerman();
        for (CalendarReservation reservation : reservations) {
            for (TrainRide ride : sectionRides) {
                if (!reservation.belongsTo(ride.trainName, ride.departure)) {
                    continue;
                }
                if (firstReservedRide == null) {
                    firstReservedRide = ride.withReservation(reservation);
                }
                if (ride.trainName.equals(firstReservedRide.trainName) && ride.departure.equals(firstReservedRide.departure)) {
                    firstReservedRide.sameTrainReservations.add(reservation);
                    firstReservedRide.reservationLines.add(CoachLocationText.seatLine(reservation.description, german));
                }
                break;
            }
        }
        if (firstReservedRide != null) {
            return Collections.singletonList(firstReservedRide);
        }
        List<TrainRide> departingSoon = new ArrayList<>();
        for (TrainRide ride : sectionRides) {
            if (departsSoon(ride.departure)) {
                departingSoon.add(ride);
            }
        }
        return departingSoon;
    }

    private static TrainRide trainRideOf(Object section) throws Exception {
        Object category = fieldValue(section, "category");
        Object departureStation = fieldValue(section, "from");
        Object arrivalStation = fieldValue(section, "to");
        Object trainNumber = category == null ? null : fieldValue(category, "number");
        Object departure = departureStation == null ? null : fieldValue(departureStation, "departure");
        Object stationNumber = departureStation == null ? null : fieldValue(departureStation, "esn");
        Object arrivalStationNumber = arrivalStation == null ? null : fieldValue(arrivalStation, "esn");
        if (trainNumber == null || departure == null || stationNumber == null
                || trainNumber.toString().replaceAll("\\D", "").isEmpty()) {
            return null;
        }
        Object displayName = fieldValue(category, "displayName");
        String categoryName = displayName == null ? "" : displayName.toString();
        String trainName = (categoryName.isEmpty() ? "" : categoryName + " ") + trainNumber;
        Object stationName = fieldValue(departureStation, "name");
        Object arrivalStationName = arrivalStation == null ? null : fieldValue(arrivalStation, "name");
        return new TrainRide(trainName, categoryName, trainNumber.toString(), stationNumber.toString(),
                arrivalStationNumber == null ? "" : arrivalStationNumber.toString(),
                stationName == null ? "" : stationName.toString(),
                arrivalStationName == null ? "" : arrivalStationName.toString(), departure.toString(), null);
    }

    private static String ticketIdOf(Object connection) throws Exception {
        String connectionKey = connectionKey(connection);
        return connectionKey == null ? null : ticketIdByConnectionId.get(connectionKey);
    }

    private static String connectionKey(Object connection) throws Exception {
        Object from = fieldValue(connection, "from");
        Object to = fieldValue(connection, "to");
        if (from == null || to == null) {
            return null;
        }
        return fieldValue(from, "esn") + "|" + fieldValue(from, "departure") + "|" + fieldValue(to, "esn");
    }

    private static boolean departsSoon(String departure) {
        try {
            LocalDateTime departureTime = LocalDateTime.parse(departure);
            LocalDateTime now = LocalDateTime.now();
            return departureTime.isAfter(now.minusHours(3)) && departureTime.isBefore(now.plusHours(36));
        } catch (Exception unparsableDeparture) {
            return false;
        }
    }

    private static boolean isOnTicketCard(View connectionView) {
        int travelAssistantId = connectionView.getResources().getIdentifier(
                "travelAssistantView", "id", connectionView.getContext().getPackageName());
        if (travelAssistantId == 0) {
            return false;
        }
        for (ViewParent parent = connectionView.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (((View) parent).findViewById(travelAssistantId) != null) {
                return true;
            }
        }
        return false;
    }

    private static List<?> sections(Object connection) throws Exception {
        Object sections = fieldValue(connection, "sections");
        return sections instanceof List ? (List<?>) sections : new ArrayList<>();
    }

    private static Object fieldValue(Object owner, String fieldName) throws Exception {
        Field field = findField(owner.getClass(), fieldName);
        return field == null ? null : field.get(owner);
    }

    private static Field findField(Class<?> type, String fieldName) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static ReservationContainer existingContainer(View connectionView) {
        ViewParent parent = connectionView.getParent();
        return parent instanceof ReservationContainer ? (ReservationContainer) parent : null;
    }

    private static ReservationContainer wrapInContainer(View connectionView) {
        ViewParent parent = connectionView.getParent();
        if (!(parent instanceof ViewGroup)) {
            return null;
        }
        ViewGroup parentGroup = (ViewGroup) parent;
        int index = parentGroup.indexOfChild(connectionView);
        ViewGroup.LayoutParams originalLayoutParams = connectionView.getLayoutParams();

        ReservationContainer container = new ReservationContainer(connectionView);
        parentGroup.removeViewAt(index);
        container.addView(connectionView, 0, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parentGroup.addView(container, index, originalLayoutParams);
        return container;
    }

    private static TextView firstTextView(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = firstTextView(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isGerman() {
        return "de".equals(Locale.getDefault().getLanguage());
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    private static final class ReservationContainer extends LinearLayout {
        final LinearLayout details;

        ReservationContainer(View connectionView) {
            super(connectionView.getContext());
            setOrientation(VERTICAL);
            setId(connectionView.getId());
            details = new LinearLayout(connectionView.getContext());
            details.setOrientation(VERTICAL);
            int horizontalPadding = Math.round(16 * connectionView.getResources().getDisplayMetrics().density);
            details.setPadding(horizontalPadding, 0, horizontalPadding, 0);
            addView(details, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private static final class TrainRide {
        final String trainName;
        final String category;
        final String trainNumber;
        final String stationNumber;
        final String arrivalStationNumber;
        final String stationName;
        final String arrivalStationName;
        final String departure;
        final CalendarReservation reservation;
        final List<String> reservationLines = new ArrayList<>();
        final List<CalendarReservation> sameTrainReservations = new ArrayList<>();

        TrainRide(String trainName, String category, String trainNumber, String stationNumber,
                  String arrivalStationNumber, String stationName, String arrivalStationName, String departure,
                  CalendarReservation reservation) {
            this.trainName = trainName;
            this.category = category;
            this.trainNumber = trainNumber;
            this.stationNumber = stationNumber;
            this.arrivalStationNumber = arrivalStationNumber;
            this.stationName = stationName;
            this.arrivalStationName = arrivalStationName;
            this.departure = departure;
            this.reservation = reservation;
        }

        TrainRide withReservation(CalendarReservation seatReservation) {
            return new TrainRide(trainName, category, trainNumber, stationNumber, arrivalStationNumber, stationName,
                    arrivalStationName, departure, seatReservation);
        }

        String headline() {
            return reservation == null ? trainName : trainName + " · " + reservation.description;
        }

        String trainAndDate() {
            return trainName + " " + departure.substring(0, Math.min(10, departure.length()));
        }

        String rideKey() {
            return trainNumber + "|" + departure.substring(0, Math.min(10, departure.length()))
                    + "|" + reservation.coachNumber;
        }

        List<String> seatsInReservedCoach() {
            List<String> seats = new ArrayList<>();
            for (CalendarReservation sameTrainReservation : sameTrainReservations) {
                if (sameTrainReservation.coachNumber == reservation.coachNumber) {
                    seats.addAll(sameTrainReservation.seatNumbers);
                }
            }
            if (seats.isEmpty()) {
                seats.addAll(reservation.seatNumbers);
            }
            return seats;
        }

        java.util.Set<Integer> otherReservedCoaches() {
            java.util.Set<Integer> coaches = new java.util.HashSet<>();
            for (CalendarReservation sameTrainReservation : sameTrainReservations) {
                coaches.add(sameTrainReservation.coachNumber);
            }
            return coaches;
        }

        String platformKey() {
            return trainNumber + "|" + stationNumber + "|" + departure.substring(0, Math.min(10, departure.length()));
        }

        String liveInfoUrl() {
            Uri.Builder url = Uri.parse(LIVE_INFO_URL).buildUpon()
                    .appendQueryParameter("trainNr", trainNumber.replaceAll("\\D", ""))
                    .appendQueryParameter("station", stationNumber)
                    .appendQueryParameter("date", departure.substring(0, 10));
            if (departure.length() >= 16) {
                url.appendQueryParameter("time", departure.substring(11, 16));
            }
            return url.appendQueryParameter("cref", "live_web").build().toString();
        }

        String seatMapUrl(ReservationRide reservationRide) {
            return Uri.parse(TICKET_SHOP_URL + "/api/offer/v1/graphicalReservation").buildUpon()
                    .appendQueryParameter("category", reservationRide.category)
                    .appendQueryParameter("number", reservationRide.number)
                    .appendQueryParameter("from", String.valueOf(reservationRide.fromStation))
                    .appendQueryParameter("to", String.valueOf(reservationRide.toStation))
                    .appendQueryParameter("departure", reservationRide.departure)
                    .appendQueryParameter("origin", String.valueOf(reservationRide.originStation))
                    .appendQueryParameter("originDeparture", reservationRide.originDeparture)
                    .appendQueryParameter("personCount", "1")
                    .build().toString();
        }

        String seatMapUrl(TrainOrigin origin) {
            ZoneId vienna = ZoneId.of("Europe/Vienna");
            String departureWithOffset = LocalDateTime.parse(departure).atZone(vienna).format(SEAT_MAP_DEPARTURE);
            Uri.Builder url = Uri.parse(TICKET_SHOP_URL + "/api/offer/v1/graphicalReservation").buildUpon()
                    .appendQueryParameter("category", category)
                    .appendQueryParameter("number", trainNumber.replaceAll("\\D", ""))
                    .appendQueryParameter("from", stationNumber)
                    .appendQueryParameter("to", arrivalStationNumber)
                    .appendQueryParameter("departure", departureWithOffset);
            if (origin != null) {
                url.appendQueryParameter("origin", origin.stationNumber)
                        .appendQueryParameter("originDeparture", origin.departure.atZone(vienna).format(SEAT_MAP_DEPARTURE));
            }
            return url.appendQueryParameter("personCount", "1").build().toString();
        }
    }

    private static final class CachedFormation {
        final TrainFormation formation;
        final long loadedAtMillis = System.currentTimeMillis();

        CachedFormation(TrainFormation formation) {
            this.formation = formation;
        }

        boolean isFresh() {
            return System.currentTimeMillis() - loadedAtMillis < FORMATION_CACHE_MILLIS;
        }
    }
}
