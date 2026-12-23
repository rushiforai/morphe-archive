{
  description = "Development shell for inspecting, editing and rebuilding Android APKs";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { nixpkgs, flake-utils, ... }:
    # Apktool depends on aapt2, packaged for these platforms.
    flake-utils.lib.eachSystem [ "x86_64-linux" "aarch64-darwin" ] (system:
      let
        pkgs = import nixpkgs {
          inherit system;
          config = {
            allowUnfree = true;
            android_sdk.accept_license = builtins.getEnv "ANDROID_SDK_ACCEPT_LICENSE" == "yes";
          };
        };
        android = pkgs.androidenv.composeAndroidPackages {
          platformVersions = [ "36" "37" ];
          buildToolsVersions = [ "36.0.0" "37.0.0" ];
          includeEmulator = false;
          includeSystemImages = false;
        };
        desktop = pkgs.fetchurl {
          url = "https://github.com/MorpheApp/morphe-desktop/releases/download/v2.8.0/morphe-desktop-2.8.0-all.jar";
          sha256 = "75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0";
        };
      in
      {
        devShells.default = pkgs.mkShell {
          JAVA_HOME = pkgs.jdk21.home;
          MORPHE_CLI = desktop;
          shellHook = ''
            if [ -z "''${ANDROID_HOME:-}" ] && [ -d "$PWD/out/android-sdk/libexec/android-sdk" ]; then
              export ANDROID_HOME="$PWD/out/android-sdk/libexec/android-sdk"
            fi
            if [ -n "''${ANDROID_HOME:-}" ]; then
              export ANDROID_SDK_ROOT="$ANDROID_HOME"
            fi
            export GRADLE_OPTS="''${GRADLE_OPTS:-} -Dorg.gradle.project.android.aapt2FromMavenOverride=${pkgs.aapt}/bin/aapt2"
          '';
          # Compile-only API 26 framework, also provides org.json for JVM tests.
          X2_ANDROID_JAR = pkgs.fetchurl {
            url = "https://repo.maven.apache.org/maven2/org/robolectric/android-all/8.0.0_r4-robolectric-0/android-all-8.0.0_r4-robolectric-0.jar";
            hash = "sha256-P7qS6ifafN07qgmsviywPRSJ5MElHjMmAL+5t7ueejY=";
          };
          X2_D8_JAR = pkgs.fetchurl {
            url = "https://storage.googleapis.com/r8-releases/raw/8.3.37/r8.jar";
            hash = "sha256-kA37xklRmWn8Wkx1INa3NVM45WX6EkmHTgGQuNYbEZk=";
          };
          packages = with pkgs; [
            gnumake
            patch
            apktool       # Decode resources and smali, then rebuild
            jadx          # Decompile DEX to Java for inspection
            jdk21
            gh
            gnupg         # Detached release signatures and pinned-signer verification
            nodejs_24
            aapt          # aapt2 for Android resources
            apksigner
            android-tools # adb
            python313     # APK reconstruction, packaging and tests
            uv            # Python environments and locked dependencies
            zip
            unzip
            ripgrep
            vim
          ];
        };
        packages.android-sdk = android.androidsdk;
      });
}
