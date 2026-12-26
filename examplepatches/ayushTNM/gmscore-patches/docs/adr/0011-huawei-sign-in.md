# Take two settings from microG's Huawei build, not the build itself

Google refuses some sign-ins from Huawei phones that aren't certified. microG publishes a separate `-hw` APK for these
phones. We compared its source with the normal build. For signing in it only changes two defaults: requests leave out
the device registration (`auth_include_android_id=false`) and the device name (`auth_strip_device_name=true`). A Huawei
user [reported](https://github.com/ReVanced/GmsCore/issues/6) that sign-in works with exactly these settings.

The normal APK has the same switches under Accounts and reads their defaults from the manifest. The optional patch
**Huawei sign-in** therefore adds two manifest entries and no code.

## What we left out

- **The `-hw` APK as input.** Its other main part tells Huawei's system to accept microG's fake Google signature. That
  service is written for the package name `com.google.android.gms`, which we replace, and it plays no part in signing in.
- **The other defaults of `-hw`**, such as showing accounts to all apps and enabling purchases.
- **MicroG-RE's Huawei button.** It registers the phone with Google as a Pixel 4 XL. It is a fallback if these settings
  turn out not to be enough.

## Consequences

- The patch is off by default, because leaving out the device registration may have side effects on other phones.
- It only sets defaults. A choice the user already made in the app wins.
- Not tested on a Huawei phone yet.
