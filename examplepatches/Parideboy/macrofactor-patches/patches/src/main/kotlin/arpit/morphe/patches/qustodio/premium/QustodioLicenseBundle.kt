package arpit.morphe.patches.qustodio.premium

import app.morphe.patcher.patch.PatchException

/**
 * Patches Qustodio's React web bundle in three places:
 *
 * 1. **License response** — the app is a Cordova shell around a React app, and its entire
 *    client-side plan state comes from `LicenseRecord.fromPayload(payload)` in
 *    `records/license.ts`. That maps the account license response into the Immutable record
 *    (`type`, `subtype`, `maxDevices`, `maxProfiles`, `endDate`) that every local gate reads.
 *    The override reports `premium_complete` / `LICENSE_PREMIUM` with high limits and a
 *    far-future expiry.
 * 2. **Features response** — the backend also answers
 *    `GET v2/accounts/{uid}/features` with per-feature statuses (`available`,
 *    `requires_upgrade`, `not_available`). The client maps those payloads in
 *    `requestReceiveFeatures` (`response.features.map(feature => FeaturesOperations.fromPayload(feature))`).
 *    The mapper is wrapped so `requires_upgrade` becomes `available`, unlocking the premium
 *    configuration/rules surfaces the backend still marks as upgrade-only. `not_available` is
 *    left intact because it means the feature does not exist on this build/platform, not that
 *    it needs a higher plan.
 * 3. **Native map adapter** — both map components (`MyFamilyMap` and `DynamicMap`) call the
 *    Cordova Google Maps plugin's `plugin.google.maps.Map.getMap`. On a re-signed sideload the
 *    native Maps SDK rejects Qustodio's certificate-restricted API key and renders a black
 *    view. The app already loads the Google Maps JavaScript API at startup for Places
 *    (`helpers/googleMaps.ts`), so an appended adapter replaces `Map.getMap` with a small
 *    `google.maps.Map` implementation supporting the map/marker/circle/camera calls those two
 *    components use. The native plugin object and its event constants stay untouched for the
 *    rest of Cordova.
 *
 * The bundle is minified, so the response hooks are located by structure (the license payload
 * field sequence and the features-map callback around `fromPayload`) rather than by minified
 * class or function names. Every anchor must be unique; anything else fails the patch instead
 * of corrupting the bundle.
 */
internal class QustodioLicenseBundle(private val source: String) {
    private companion object {
        /** The tail of the license record literal; unique per bundle. */
        const val SUBTYPE_FIELD = ".licenseSubType,isEligibleForManualTrial"

        /** The minified `fromPayload` function prefix. */
        const val FROM_PAYLOAD = ".fromPayload=function("

        /** How far before the subtype field the parser signature may sit. */
        const val MAX_SIGNATURE_DISTANCE = 2000

        const val PREMIUM_SUBTYPE = "premium_complete"
        const val PREMIUM_TYPE = "LICENSE_PREMIUM"

        /** A valid non-expiring-ish date so date formatting never renders `Invalid date`. */
        const val FAR_FUTURE_DATE = "2099-12-31 23:59:59"

        const val UNLIMITED_LIMIT = 999

        /**
         * The features response mapper, e.g.
         * `.features.map((function(e){return o.fromPayload(e)}))` in the minified bundle.
         * Group 1 is the callback parameter used by the `fromPayload` call.
         */
        val FEATURE_MAP_PATTERN = Regex(
            """\.features\.map\(\(function\(([A-Za-z_${'$'}][\w${'$'}]*)\)\{return [A-Za-z_${'$'}][\w${'$'}]*\.fromPayload\(\1\)\}\)\)""",
        )

        /**
         * Appended vanilla JS adapter. It waits for the Cordova Google Maps plugin object and
         * wraps `Map.getMap`; `google.maps` is the JS API script already loaded by the app.
         */
        val WEB_MAPS_ADAPTER = """

;(function () {
  if (window.__qustodioWebMapsInstalled) return;
  window.__qustodioWebMapsInstalled = true;

  var seq = 0;
  var EVENT_MARKER_CLICK = 'marker_click';
  var EVENT_INFO_CLOSE = 'info_close';

  function hasGoogleMaps() {
    return !!(window.google && window.google.maps && window.google.maps.Map &&
      window.google.maps.Marker && window.google.maps.LatLngBounds &&
      window.google.maps.Size && window.google.maps.Point);
  }

  function whenGoogleMaps(callback) {
    if (hasGoogleMaps()) {
      callback();
      return;
    }
    var attempts = 0;
    var timer = setInterval(function () {
      attempts += 1;
      if (hasGoogleMaps()) {
        clearInterval(timer);
        callback();
      } else if (attempts >= 300) {
        clearInterval(timer);
      }
    }, 100);
  }

  function toLatLng(point) {
    if (!point) return null;
    var lat = point.lat;
    var lng = point.lng;
    if (typeof lat === 'function') lat = lat.call(point);
    if (typeof lng === 'function') lng = lng.call(point);
    lat = Number(lat);
    lng = Number(lng);
    if (!isFinite(lat) || !isFinite(lng)) return null;
    return { lat: lat, lng: lng };
  }

  function moveToTarget(map, params) {
    if (!map || !params || !params.target) return;
    var list = Array.isArray(params.target) ? params.target : [params.target];
    var points = [];
    for (var i = 0; i < list.length; i += 1) {
      var p = toLatLng(list[i]);
      if (p) points.push(p);
    }
    if (!points.length) return;
    if (points.length === 1) {
      map.setCenter(points[0]);
      map.setZoom(16);
      return;
    }
    var bounds = new window.google.maps.LatLngBounds();
    for (var j = 0; j < points.length; j += 1) bounds.extend(points[j]);
    var padding = typeof params.padding === 'number' ? params.padding : 50;
    map.fitBounds(bounds, padding);
  }

  function WebMarker(mapWrapper, options) {
    this.mapWrapper = mapWrapper;
    this.options = options || {};
    this.props = {};
    this.handlers = {};
    this.visible = this.options.visible !== false;
    this.icon = this.options.icon || null;
    this.anchor = null;
    this.marker = null;
    this.info = null;
    this.hashCode = 'qst_marker_' + (++seq);
    this.create();
  }

  WebMarker.prototype.buildIcon = function () {
    if (!this.icon || !this.icon.url) return null;
    var icon = { url: this.icon.url };
    if (this.icon.size && this.icon.size.width && this.icon.size.height) {
      icon.scaledSize = new window.google.maps.Size(this.icon.size.width, this.icon.size.height);
    }
    if (this.anchor) {
      icon.anchor = new window.google.maps.Point(this.anchor[0], this.anchor[1]);
    }
    return icon;
  };

  WebMarker.prototype.create = function () {
    if (this.marker || !this.mapWrapper.map) return;
    var position = toLatLng(this.options.position);
    if (!position) return;
    var self = this;
    var options = {
      position: position,
      visible: this.visible,
      map: this.mapWrapper.map,
      title: this.options.title || ''
    };
    var icon = this.buildIcon();
    if (icon) options.icon = icon;
    this.marker = new window.google.maps.Marker(options);
    if (this.options.title || this.options.snippet) {
      var content = document.createElement('div');
      if (this.options.title) {
        var title = document.createElement('div');
        title.textContent = String(this.options.title);
        content.appendChild(title);
      }
      if (this.options.snippet) {
        var snippet = document.createElement('div');
        snippet.textContent = String(this.options.snippet);
        content.appendChild(snippet);
      }
      this.info = new window.google.maps.InfoWindow({ content: content });
      this.info.addListener('closeclick', function () {
        self.emit(EVENT_INFO_CLOSE);
      });
    }
    this.marker.addListener('click', function () {
      if (self.info) self.info.open(self.mapWrapper.map, self.marker);
      self.emit(EVENT_MARKER_CLICK);
    });
  };

  WebMarker.prototype.emit = function (eventName) {
    var list = this.handlers[eventName] || [];
    for (var i = 0; i < list.length; i += 1) {
      try { list[i](null, this); } catch (e) {}
    }
  };

  WebMarker.prototype.on = function (eventName, callback) {
    if (typeof callback !== 'function') return this;
    if (!this.handlers[eventName]) this.handlers[eventName] = [];
    this.handlers[eventName].push(callback);
    return this;
  };

  WebMarker.prototype.set = function (key, value) {
    this.props[key] = value;
    return this;
  };

  WebMarker.prototype.get = function (key) {
    return this.props[key];
  };

  WebMarker.prototype.setVisible = function (visible) {
    this.visible = !!visible;
    if (this.marker) this.marker.setVisible(this.visible);
    return this;
  };

  WebMarker.prototype.setIconAnchor = function (x, y) {
    this.anchor = [x, y];
    if (this.marker && this.icon) {
      var icon = this.buildIcon();
      if (icon) this.marker.setIcon(icon);
    }
    return this;
  };

  WebMarker.prototype.remove = function (callback) {
    if (this.info) {
      this.info.close();
      this.info = null;
    }
    if (this.marker) {
      this.marker.setMap(null);
      this.marker = null;
    }
    if (typeof callback === 'function') callback();
  };

  function WebCircle(mapWrapper, options) {
    this.mapWrapper = mapWrapper;
    this.options = options || {};
    this.circle = null;
    this.hashCode = 'qst_circle_' + (++seq);
    this.create();
  }

  WebCircle.prototype.create = function () {
    if (this.circle || !this.mapWrapper.map) return;
    var center = toLatLng(this.options.center);
    if (!center) return;
    var options = {
      center: center,
      radius: Number(this.options.radius) || 0,
      map: this.mapWrapper.map,
      fillColor: this.options.fillColor || '#2aabcb',
      fillOpacity: 0.18,
      strokeColor: this.options.strokeColor || '#2aabcb',
      strokeOpacity: 0,
      clickable: false
    };
    this.circle = new window.google.maps.Circle(options);
  };

  WebCircle.prototype.setRadius = function (radius) {
    if (this.circle) this.circle.setRadius(Number(radius) || 0);
    return this;
  };

  WebCircle.prototype.remove = function (callback) {
    if (this.circle) {
      this.circle.setMap(null);
      this.circle = null;
    }
    if (typeof callback === 'function') callback();
  };

  function WebMap(node, options) {
    this.node = node;
    this.options = options || {};
    this.map = null;
    this.ready = false;
    this.readyCallbacks = [];
    this.markers = [];
    this.circles = [];
    var self = this;
    whenGoogleMaps(function () {
      self.initMap();
    });
  }

  WebMap.prototype.initMap = function () {
    var mapOptions = {
      center: { lat: 20, lng: 0 },
      zoom: 2,
      disableDefaultUI: true,
      zoomControl: false,
      mapTypeControl: false,
      streetViewControl: false,
      fullscreenControl: false,
      clickableIcons: false
    };
    if (this.options && this.options.styles) {
      mapOptions.styles = this.options.styles;
    }
    this.map = new window.google.maps.Map(this.node, mapOptions);
    this.ready = true;
    var callbacks = this.readyCallbacks;
    this.readyCallbacks = [];
    for (var i = 0; i < callbacks.length; i += 1) {
      try { callbacks[i](this); } catch (e) {}
    }
  };

  WebMap.prototype.one = function (eventName, callback) {
    if (typeof callback !== 'function') return this;
    if (this.ready) {
      callback(this);
    } else {
      this.readyCallbacks.push(callback);
    }
    return this;
  };

  WebMap.prototype.on = function (eventName, callback) {
    return this.one(eventName, callback);
  };

  WebMap.prototype.addMarker = function (options, callback) {
    var marker = new WebMarker(this, options);
    this.markers.push(marker);
    if (typeof callback === 'function') callback(marker);
    return marker;
  };

  WebMap.prototype.addCircle = function (options, callback) {
    var circle = new WebCircle(this, options);
    this.circles.push(circle);
    if (typeof callback === 'function') callback(circle);
    return circle;
  };

  WebMap.prototype.clear = function (callback) {
    while (this.markers.length) {
      var marker = this.markers.pop();
      marker.remove();
    }
    if (typeof callback === 'function') callback();
  };

  WebMap.prototype.moveCamera = function (params, callback) {
    moveToTarget(this.map, params);
    if (typeof callback === 'function') callback();
  };

  WebMap.prototype.animateCamera = function (params, callback) {
    this.moveCamera(params, callback);
  };

  WebMap.prototype.setAllGesturesEnabled = function (enabled) {
    if (!this.map) return;
    this.map.setOptions({
      draggable: !!enabled,
      zoomControl: !!enabled,
      scrollwheel: !!enabled,
      gestureHandling: enabled ? 'auto' : 'none'
    });
  };

  WebMap.prototype.setClickable = function (enabled) {
    if (this.map) this.map.setOptions({ clickableIcons: !!enabled });
  };

  WebMap.prototype.remove = function () {
    this.clear();
    while (this.circles.length) {
      var circle = this.circles.pop();
      circle.remove();
    }
    this.map = null;
    this.ready = false;
    this.readyCallbacks = [];
    if (this.node) this.node.innerHTML = '';
  };

  function installWebMaps() {
    var pg = window.plugin && window.plugin.google && window.plugin.google.maps;
    if (!pg || !pg.Map) return false;
    var current = pg.Map.getMap;
    if (!current || current.__qustodioWebMaps) return true;
    var nativeGetMap = current;
    var wrapped = function (div, options) {
      try {
        return new WebMap(div, options || {});
      } catch (e) {
        return nativeGetMap.apply(this, arguments);
      }
    };
    wrapped.__qustodioWebMaps = true;
    pg.Map.getMap = wrapped;
    return true;
  }

  function tryInstall() {
    return installWebMaps();
  }

  if (!tryInstall()) {
    var attempts = 0;
    var timer = setInterval(function () {
      attempts += 1;
      if (tryInstall() || attempts > 1200) clearInterval(timer);
    }, 50);
    document.addEventListener('deviceready', tryInstall, false);
  }
  setInterval(tryInstall, 1000);
})();
""".trimIndent()
    }

    fun unlockPremium(): String {
        val licensePatched = patchLicenseParser(source)
        val featuresPatched = patchFeaturesResponse(licensePatched)
        return patchMapAdapter(featuresPatched)
    }

    private fun patchLicenseParser(input: String): String {
        val fieldIndex = input.singleIndexOf(SUBTYPE_FIELD)
        val signatureStart = input.lastIndexOf(FROM_PAYLOAD, fieldIndex)
        if (signatureStart < 0 || fieldIndex - signatureStart > MAX_SIGNATURE_DISTANCE) {
            throw PatchException(
                "Qustodio license parser not found: the `$FROM_PAYLOAD` signature does not precede " +
                    "`$SUBTYPE_FIELD` in the web bundle.",
            )
        }

        val paramsStart = signatureStart + FROM_PAYLOAD.length
        val paramsEnd = input.indexOf(')', paramsStart)
        if (paramsEnd < 0 || paramsEnd - paramsStart > 64) {
            throw PatchException("Qustodio license parser has an unexpected signature near offset $signatureStart.")
        }
        val payload = input.substring(paramsStart, paramsEnd).trim()
        if (!payload.matches(Regex("[A-Za-z_$][A-Za-z0-9_$]*"))) {
            throw PatchException(
                "Qustodio license parser parameter is not a plain identifier: `$payload`.",
            )
        }

        val bodyStart = input.indexOf('{', paramsEnd)
        if (bodyStart < 0 || bodyStart - paramsEnd > 8) {
            throw PatchException("Qustodio license parser has no function body near offset $paramsEnd.")
        }

        // Mutate the payload before `fromPayload` reads it. Writing the payload instead of replacing
        // the returned record keeps every non-plan field (id, affiliate, purchase, campaign) from
        // the backend response intact.
        val injection = buildString {
            append(payload).append('=').append(payload).append("||{};")
            append(payload).append(".type=\"").append(PREMIUM_TYPE).append("\";")
            append(payload).append(".trial=false;")
            append(payload).append(".licenseSubType=\"").append(PREMIUM_SUBTYPE).append("\";")
            append(payload).append(".maxDevices=").append(UNLIMITED_LIMIT).append(';')
            append(payload).append(".maxProfiles=").append(UNLIMITED_LIMIT).append(';')
            append(payload).append(".endDate=\"").append(FAR_FUTURE_DATE).append("\";")
            append(payload).append(".autorenewal=false;")
            append(payload).append(".conversionElementsVisibility=false;")
            append(payload).append(".isEligibleForManualTrial=false;")
        }

        val patched = input.substring(0, bodyStart + 1) +
            injection +
            input.substring(bodyStart + 1)

        // Guard against a no-op replacement (e.g. accidentally matched wrong function).
        if (patched == input ||
            patched.substring(0, bodyStart + 1 + injection.length) !=
            input.substring(0, bodyStart + 1) + injection
        ) {
            throw PatchException("Qustodio license parser injection did not apply.")
        }

        return patched
    }

    private fun patchFeaturesResponse(input: String): String {
        val matches = FEATURE_MAP_PATTERN.findAll(input).toList()
        if (matches.size != 1) {
            throw PatchException(
                "Qustodio features mapper not found/ambiguous: expected one `features.map(... fromPayload(...))` " +
                    "callback, found ${matches.size}.",
            )
        }
        val match = matches.single()
        val payload = match.groupValues[1]
        val callback = match.value
        val bodyMarker = "){"
        val bodyAt = callback.indexOf(bodyMarker)
        if (bodyAt < 0) {
            throw PatchException("Qustodio features mapper callback has no body: `$callback`.")
        }

        // Upgrade-only features become available locally; `not_available` stays untouched because it
        // means the feature does not exist for this build/platform.
        val injection =
            "if($payload.status===\"requires_upgrade\")$payload.status=\"available\";"
        val replacement = callback.substring(0, bodyAt + bodyMarker.length) +
            injection +
            callback.substring(bodyAt + bodyMarker.length)

        return input.substring(0, match.range.first) +
            replacement +
            input.substring(match.range.last + 1)
    }

    private fun patchMapAdapter(input: String): String {
        // Keep the appended IIFE after the bundle's `//# sourceMappingURL=...` line comment.
        return input + "\n" + WEB_MAPS_ADAPTER + "\n"
    }

    private fun String.singleIndexOf(needle: String): Int {
        var found = -1
        var from = 0
        while (true) {
            val at = indexOf(needle, from)
            if (at < 0) break
            if (found >= 0) {
                throw PatchException(
                    "Qustodio web bundle is ambiguous: `$needle` occurs more than once " +
                        "(offsets $found and $at).",
                )
            }
            found = at
            from = at + 1
        }
        if (found < 0) {
            throw PatchException(
                "Qustodio web bundle no longer matches this version: `$needle` is missing.",
            )
        }
        return found
    }
}
