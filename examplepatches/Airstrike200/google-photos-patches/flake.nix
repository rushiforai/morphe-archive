{
  description = "google-photos-patches build environment";

  inputs.nixpkgs.url = "https://channels.nixos.org/nixpkgs-unstable/nixexprs.tar.zst";

  outputs =
    { nixpkgs, ... }:
    let
      systems = [
        "aarch64-darwin"
        "x86_64-darwin"
        "aarch64-linux"
        "x86_64-linux"
      ];
      forAllSystems = f: nixpkgs.lib.genAttrs systems (system: f system);
    in
    {
      devShells = forAllSystems (
        system:
        let
          pkgs = import nixpkgs {
            inherit system;
            config.allowUnfree = true;
          };

          jdk = pkgs.temurin-bin-21;

          androidEnv = pkgs.callPackage "${pkgs.path}/pkgs/development/mobile/androidenv" {
            inherit pkgs;
            licenseAccepted = true;
          };

          android = androidEnv.composeAndroidPackages {
            platformVersions = [ "37.1" ];
            buildToolsVersions = [ "36.0.0" ];
            includeNDK = false;
            includeEmulator = false;
            includeSystemImages = false;
          };

          sdk = android.androidsdk;
          sdkRoot = "${sdk}/libexec/android-sdk";
        in
        {
          default = pkgs.mkShell {
            name = "google-photos-patches";

            packages = [
              jdk
              sdk
              pkgs.gradle_9
              pkgs.git
              pkgs.kotlin
              pkgs.python3
              pkgs.detekt
              pkgs.ktfmt
              pkgs.pmd
              pkgs.shellcheck
              pkgs.shellharden
              pkgs.shfmt
              pkgs.nixfmt
              pkgs.osv-scanner
            ];

            JAVA_HOME = "${jdk}";
            ANDROID_HOME = sdkRoot;
            ANDROID_SDK_ROOT = sdkRoot;

            shellHook = ''
              if [ ! -f local.properties ]; then
                printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
              fi
            '';
          };
        }
      );
    };
}
