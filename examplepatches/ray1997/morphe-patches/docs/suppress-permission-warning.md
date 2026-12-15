# Suppress permission warning — Ricoh Smart Device Connector

Target: `com.ricoh.smartdeviceconnector` 3.17.0.

The MFP activity `com.ricoh.smartdeviceconnector.view.activity.b` has a `Q()V` method that builds a
list of runtime permissions (contacts, location, camera, Bluetooth, nearby Wi-Fi, and on Android
16+ `ACCESS_LOCAL_NETWORK`). It calls `checkSelfPermission` for each one, and when one is denied it
opens a dialog with `error_permission_not_allowed`:

> This app is currently not permitted to use all of this smart device's functions.

The patch matches the `ACCESS_LOCAL_NETWORK` string literal, which is unique to this method, and
replaces the method body with `return-void`. The dialog no longer appears.

The check is only a warning; the app's own functions are unchanged. Grant the permissions in
Android settings if a function asks for one.
