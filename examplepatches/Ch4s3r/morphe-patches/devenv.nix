{ pkgs, inputs, config, lib, ... }:

let
  androidSdk = inputs.android-nixpkgs.sdk.${pkgs.stdenv.hostPlatform.system} (sdk: [
    sdk.cmdline-tools-latest
    sdk.platform-tools
    sdk.build-tools-36-0-0
    sdk.platforms-android-36
  ] ++ config.androidSdk.extraPackages sdk);
  androidHome = "${androidSdk}/share/android-sdk";
  morpheDesktopVersion = "2.9.0";
  morpheDesktop = pkgs.fetchurl {
    url = "https://github.com/MorpheApp/morphe-cli/releases/download/v${morpheDesktopVersion}/morphe-desktop-${morpheDesktopVersion}-all.jar";
    sha256 = "3da858a137836cf0c98499183320d8689a4df90c7fc62e560156ff6c9d4b54bd";
  };
  apatch = pkgs.fetchurl {
    url = "https://github.com/bmax121/APatch/releases/download/11307/APatch_11307_6ccd02f_HEAD-release-signed.apk";
    sha256 = "ebe74d0c404d438bae4a3195708463ec70e9e4e54450b51a991cc9e735e57be5";
  };
in
{
  options.androidSdk.extraPackages = lib.mkOption {
    type = lib.types.functionTo (lib.types.listOf lib.types.package);
    default = sdk: [ ];
  };

  config = {
    languages.java = {
      enable = true;
      jdk.package = pkgs.jdk21;
    };

    packages = [ androidSdk ];

    env = {
      ANDROID_HOME = androidHome;
      ANDROID_SDK_ROOT = androidHome;
    };

    profiles.emulator.module = { config, ... }: {
      androidSdk.extraPackages = sdk: [
        sdk.emulator
        sdk.system-images-android-37-0-default-arm64-v8a
      ];

      packages = [ pkgs.python3 ];

      env = {
        ANDROID_USER_HOME = "${config.devenv.state}/android";
        ANDROID_AVD_HOME = "${config.devenv.state}/android/avd";
        APATCH_APK = apatch;
      };

      scripts.morphe-desktop.exec = ''
        data_directory="$DEVENV_STATE/morphe-desktop"
        install -D -m 644 ${morpheDesktop} "$data_directory/morphe-desktop.jar"
        exec java -jar "$data_directory/morphe-desktop.jar" "$@"
      '';

      scripts.test-recipekeeper.exec = ''
        exec python3 "$DEVENV_ROOT/emulator-tests/recipekeeper.py" "$@"
      '';

      scripts.test-myrecipebox.exec = ''
        exec python3 "$DEVENV_ROOT/emulator-tests/myrecipebox.py" "$@"
      '';
    };
  };
}
