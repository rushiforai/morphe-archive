# syntax=docker/dockerfile:1
#
# Reproducible development environment for Morphe patches.
# Includes JDK 21, Android SDK tools, jadx, APKEditor, Morphe Desktop and gh.
#
FROM eclipse-temurin:21-jdk

ARG DEBIAN_FRONTEND=noninteractive
ARG UID=1000
ARG GID=1000
ARG CMDLINE_TOOLS_VERSION=13114758
ARG BUILD_TOOLS_VERSION=35.0.0
ARG PLATFORM_VERSION=android-35
ARG JADX_VERSION=1.5.7
ARG APKEDITOR_VERSION=1.4.9
ARG MORPHE_DESKTOP_VERSION=2.4.0
ARG GH_VERSION=2.106.0

RUN apt-get update && apt-get install -y --no-install-recommends \
        bash \
        ca-certificates \
        curl \
        git \
        gnupg \
        jq \
        less \
        libarchive-tools \
        nano \
        openssh-client \
        python3 \
        python3-pip \
        python3-venv \
        unzip \
        xz-utils \
        zip \
    && rm -rf /var/lib/apt/lists/*

# Node.js 24 matches the LTS version used by GitHub Actions.
RUN curl -fsSL https://deb.nodesource.com/setup_24.x | bash - \
    && apt-get install -y --no-install-recommends nodejs \
    && rm -rf /var/lib/apt/lists/*

# GitHub CLI.
RUN curl -fsSL "https://github.com/cli/cli/releases/download/v${GH_VERSION}/gh_${GH_VERSION}_linux_amd64.tar.gz" \
        | tar -xz -C /opt \
    && ln -sf "/opt/gh_${GH_VERSION}_linux_amd64/bin/gh" /usr/local/bin/gh

# Android command line tools and the tools used by Morphe/APKEditor.
ENV ANDROID_HOME=/opt/android-sdk
ENV ANDROID_SDK_ROOT=/opt/android-sdk
RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" \
    && curl -fsSL "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip" \
        -o /tmp/cmdline-tools.zip \
    && unzip -q /tmp/cmdline-tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
    && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
    && rm /tmp/cmdline-tools.zip \
    && (yes | "${ANDROID_HOME}/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null || true) \
    && "${ANDROID_HOME}/cmdline-tools/latest/bin/sdkmanager" --install \
        "platform-tools" \
        "platforms;${PLATFORM_VERSION}" \
        "platforms;android-36" \
        "build-tools;${BUILD_TOOLS_VERSION}" \
        "build-tools;36.0.0" >/dev/null \
    && ln -sf "${ANDROID_HOME}/platform-tools/adb" /usr/local/bin/adb \
    && ln -sf "${ANDROID_HOME}/build-tools/${BUILD_TOOLS_VERSION}/aapt2" /usr/local/bin/aapt2 \
    && ln -sf "${ANDROID_HOME}/build-tools/${BUILD_TOOLS_VERSION}/apksigner" /usr/local/bin/apksigner \
    && ln -sf "${ANDROID_HOME}/build-tools/${BUILD_TOOLS_VERSION}/zipalign" /usr/local/bin/zipalign

# jadx for reverse engineering.
RUN curl -fsSL "https://github.com/skylot/jadx/releases/download/v${JADX_VERSION}/jadx-${JADX_VERSION}.zip" \
        -o /tmp/jadx.zip \
    && mkdir -p /opt/jadx \
    && unzip -q /tmp/jadx.zip -d /opt/jadx \
    && chmod +x /opt/jadx/bin/jadx /opt/jadx/bin/jadx-gui \
    && ln -sf /opt/jadx/bin/jadx /usr/local/bin/jadx \
    && rm /tmp/jadx.zip

# APKEditor can merge split APKs (APKS/APKM/XAPK) into a single APK.
RUN curl -fsSL "https://github.com/REAndroid/APKEditor/releases/download/V${APKEDITOR_VERSION}/APKEditor-${APKEDITOR_VERSION}.jar" \
        -o /opt/apkeditor.jar \
    && printf '#!/bin/sh\nexec java -jar /opt/apkeditor.jar "$@"\n' > /usr/local/bin/apkeditor \
    && chmod +x /usr/local/bin/apkeditor

# Morphe Desktop CLI (contains the patcher engine and CLI).
RUN mkdir -p /opt/morphe \
    && curl -fsSL "https://github.com/MorpheApp/morphe-desktop/releases/download/v${MORPHE_DESKTOP_VERSION}/morphe-desktop-${MORPHE_DESKTOP_VERSION}-all.jar" \
        -o /opt/morphe/morphe-desktop.jar \
    && printf '#!/bin/sh\nexec java -jar /opt/morphe/morphe-desktop.jar "$@"\n' > /usr/local/bin/morphe \
    && chmod +x /usr/local/bin/morphe

# git-filter-repo is used for the one-time history purge.
RUN pip3 install --no-cache-dir --break-system-packages git-filter-repo

# Run as a non-root user matching the host UID/GID so bind mounts stay writable.
# The Temurin image already has UID 1000 as "ubuntu"; rename it instead of
# creating a duplicate UID.
RUN set -eux; \
    if getent passwd "${UID}" >/dev/null; then \
        existing_user="$(getent passwd "${UID}" | cut -d: -f1)"; \
        existing_group="$(getent group "${GID}" | cut -d: -f1)"; \
        if [ "${existing_user}" != "dev" ]; then \
            usermod -l dev -d /home/dev -m "${existing_user}"; \
        fi; \
        if [ "${existing_group}" != "dev" ]; then \
            groupmod -n dev "${existing_group}"; \
        fi; \
    else \
        groupadd -g "${GID}" dev; \
        useradd -m -u "${UID}" -g dev -s /bin/bash dev; \
    fi; \
    mkdir -p /home/dev/.gradle /home/dev/.android /home/dev/.local/share/morphe /home/dev/.config/gh; \
    chown -R dev:dev /home/dev; \
    chown -R dev:dev "${ANDROID_HOME}"

USER dev
ENV HOME=/home/dev
ENV GRADLE_USER_HOME=/home/dev/.gradle
ENV MORPHE_DATA_DIR=/home/dev/.local/share/morphe
ENV PATH="${ANDROID_HOME}/platform-tools:${ANDROID_HOME}/cmdline-tools/latest/bin:${PATH}"

WORKDIR /workspace
ENTRYPOINT ["/bin/bash"]
CMD ["--login"]
