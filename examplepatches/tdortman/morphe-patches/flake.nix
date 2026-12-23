{
  description = "Development environment for Morphe patches";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    treefmt-nix = {
      url = "github:numtide/treefmt-nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
  };

  outputs =
    {
      self,
      nixpkgs,
      treefmt-nix,
    }:
    let
      # The emulator needs KVM and an image matching the host CPU.
      system = "x86_64-linux";

      pkgs = import nixpkgs {
        inherit system;
        config = {
          allowUnfree = true;
          android_sdk.accept_license = true;
        };
      };

      # The Morphe Gradle plugin compiles extensions against this platform,
      # and its Android Gradle plugin asks for these build tools.
      platformVersion = "37.0";
      buildToolsVersion = "36.0.0";
      # google_apis images allow `adb root`, google_apis_playstore images do not.
      systemImageType = "google_apis";
      abi = "x86_64";
      avdName = "morphe";

      android = pkgs.androidenv.composeAndroidPackages {
        platformVersions = [ platformVersion ];
        buildToolsVersions = [ buildToolsVersion ];
        includeEmulator = true;
        includeSystemImages = true;
        systemImageTypes = [ systemImageType ];
        abiVersions = [ abi ];
      };
      sdk = "${android.androidsdk}/libexec/android-sdk";

      jdk = pkgs.jdk21;

      morpheVersion = "2.8.0";
      morpheJar = pkgs.fetchurl {
        url = "https://github.com/MorpheApp/morphe-desktop/releases/download/v${morpheVersion}/morphe-desktop-${morpheVersion}-all.jar";
        hash = "sha256-dVU6k+j+jhIDKg4M4RKRkais1ugZg2LkPcJhEhTl6tA=";
      };
      unzip = "${pkgs.unzip}/bin/unzip";

      # Without MORPHE_DATA_DIR the CLI keeps its files, such as the keystore that signs
      # the patched apps, in ~/morphe.
      morphe-cli = pkgs.writeShellScriptBin "morphe-cli" ''
        export MORPHE_DATA_DIR="''${MORPHE_DATA_DIR:-''${XDG_DATA_HOME:-$HOME/.local/share}/morphe}"
        exec ${jdk}/bin/java -jar ${morpheJar} "$@"
      '';

      # Creates the AVD on first use, then boots it. Extra arguments go to the emulator.
      morphe-emulator = pkgs.writeShellScriptBin "morphe-emulator" ''
        set -eu
        if ! avdmanager list avd -c | grep -qx ${avdName}; then
          echo no | avdmanager create avd \
            --name ${avdName} \
            --package "system-images;android-${platformVersion};${systemImageType};${abi}" \
            --device pixel_8
        fi
        exec emulator -avd ${avdName} "$@"
      '';

      # Builds the patches, applies them to the given APK or APKM, and installs the result
      # on the device adb sees. Extra arguments go to `morphe-cli patch`.
      morphe-patch = pkgs.writeShellScriptBin "morphe-patch" ''
        set -eu
        if [ $# -lt 1 ]; then
          echo "usage: morphe-patch <input.apk|input.apkm> [morphe-cli patch options]" >&2
          exit 2
        fi
        input=$1
        shift
        root=$(git rev-parse --show-toplevel)
        "$root/gradlew" -p "$root" buildAndroid
        output="$root/build/patched/$(basename "''${input%.*}")-patched.apk"
        mkdir -p "$root/build/patched"
        morphe-cli patch \
          --patches "$(ls -t "$root"/patches/build/libs/patches-*.mpp | head -n1)" \
          --out "$output" \
          "$@" "$input"
        # -d: patches of other sources can raise the version code of the installed app.
        adb install -r -d "$output"

        # Some apps only search an APK for native libraries of the first ABI of the device.
        # The emulator runs arm64 code by translation but is an x86_64 device, so there these
        # apps crash unless the arm64 libraries are also next to the installed APK.
        if [ "$(adb shell getprop ro.product.cpu.abi)" = x86_64 ] \
          && ! ${unzip} -l "$output" 'lib/x86_64/*' > /dev/null \
          && ${unzip} -l "$output" 'lib/arm64-v8a/*' > /dev/null; then
          libraries=$(mktemp -d)
          trap 'rm -rf "$libraries"' EXIT
          ${unzip} -q -j "$output" 'lib/arm64-v8a/*' -d "$libraries"
          adb root > /dev/null
          adb wait-for-device
          package=$(${sdk}/build-tools/${buildToolsVersion}/aapt2 dump packagename "$output")
          directory=$(adb shell pm path "$package" | head -n1 | tr -d '\r')
          directory=''${directory#package:}
          directory=''${directory%/*}/lib/arm64
          adb shell "mkdir -p '$directory'"
          adb push "$libraries/." "$directory/" > /dev/null
          adb shell "chmod -R 755 '$directory' && restorecon -R '$directory'"
        fi
      '';

      treefmt = treefmt-nix.lib.evalModule pkgs {
        projectRootFile = "flake.nix";
        programs.nixfmt.enable = true;
        # Takes its style from .editorconfig.
        programs.ktlint.enable = true;
        programs.google-java-format = {
          enable = true;
          aospStyle = true;
        };
      };
    in
    {
      devShells.${system}.default = pkgs.mkShell {
        packages = [
          jdk
          android.androidsdk
          morphe-cli
          morphe-emulator
          treefmt.config.build.wrapper
          morphe-patch
          pkgs.jadx
          pkgs.apktool
        ];

        JAVA_HOME = jdk.home;
        ANDROID_HOME = sdk;
        ANDROID_SDK_ROOT = sdk;
        # The aapt2 that the Android Gradle plugin downloads from Maven does not run on NixOS.
        GRADLE_OPTS = "-Dorg.gradle.project.android.aapt2FromMavenOverride=${sdk}/build-tools/${buildToolsVersion}/aapt2";
      };

      # `nix fmt` formats the Nix, Kotlin and Java sources.
      formatter.${system} = treefmt.config.build.wrapper;

      checks.${system}.formatting = treefmt.config.build.check self;
    };
}
