FROM mcr.microsoft.com/devcontainers/base:ubuntu-24.04

ENV DEBIAN_FRONTEND=noninteractive \
    ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    GRADLE_USER_HOME=/home/vscode/.gradle \
    PATH="/opt/android-sdk/cmdline-tools/latest/bin:/opt/android-sdk/platform-tools:/opt/android-sdk/build-tools/35.0.0:${PATH}"

# Core build, reverse-engineering, and release-script utilities
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-21-jdk \
    git \
    gh \
    curl \
    wget \
    unzip \
    zip \
    binutils \
    jq \
    python3 \
    python3-pip \
    python3-venv \
    apktool \
    aapt \
    zipalign \
    && rm -rf /var/lib/apt/lists/*

# Install the official jadx CLI bundle (not packaged for Ubuntu 24.04).
RUN wget -q https://github.com/skylot/jadx/releases/download/v1.5.7/jadx-1.5.7.zip -O /tmp/jadx.zip \
    && echo "1755e4242ade71a077438723689f404079592ec7764a3a0572f98fef94ebcbf3  /tmp/jadx.zip" | sha256sum --check --status \
    && mkdir -p /opt/jadx \
    && unzip -q /tmp/jadx.zip -d /opt/jadx \
    && ln -s /opt/jadx/bin/jadx /usr/local/bin/jadx \
    && rm /tmp/jadx.zip

# Install the just command runner.
RUN wget -q https://github.com/casey/just/releases/download/1.60.0/just-1.60.0-x86_64-unknown-linux-musl.tar.gz -O /tmp/just.tar.gz \
    && echo "c8f0c3c43a4ad4061857a491dce23427f2828f24cff2ebb6dd8d8024ba79a131  /tmp/just.tar.gz" | sha256sum --check --status \
    && tar -xzf /tmp/just.tar.gz -C /usr/local/bin just \
    && chmod +x /usr/local/bin/just \
    && rm /tmp/just.tar.gz

# Optional Node.js (useful if running semantic-release checks locally and for
# fetching a matching Hermes compiler with `npm pack hermes-compiler@<version>`).
RUN curl -fsSL https://deb.nodesource.com/setup_22.x | bash - \
    && apt-get install -y --no-install-recommends nodejs \
    && npm install --global opencode-ai \
    && rm -rf /var/lib/apt/lists/*

# Android SDK command-line tools + platform-tools + build-tools
RUN mkdir -p /opt/android-sdk/cmdline-tools \
    && wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O /tmp/cmdtools.zip \
    && unzip -q /tmp/cmdtools.zip -d /opt/android-sdk/cmdline-tools \
    && mv /opt/android-sdk/cmdline-tools/cmdline-tools /opt/android-sdk/cmdline-tools/latest \
    && rm /tmp/cmdtools.zip \
    && yes | sdkmanager --licenses >/dev/null \
    && sdkmanager "platform-tools" "build-tools;35.0.0" "platforms;android-35"

RUN chown -R vscode:vscode /opt/android-sdk

USER vscode
WORKDIR /workspaces/morphe-patches