{ pkgs, inputs, ... }:

let
  androidSdk = inputs.android-nixpkgs.sdk.${pkgs.stdenv.hostPlatform.system} (sdk: [
    sdk.cmdline-tools-latest
    sdk.platform-tools
    sdk.build-tools-36-0-0
    sdk.platforms-android-36
  ]);
  androidHome = "${androidSdk}/share/android-sdk";
in
{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk21;
  };

  packages = [ androidSdk ];

  env = {
    ANDROID_HOME = androidHome;
    ANDROID_SDK_ROOT = androidHome;
  };
}
