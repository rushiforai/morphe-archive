FROM ubuntu:26.04

ARG MISE_VERSION
ENV MISE_DATA_DIR=/opt/mise

SHELL ["/bin/bash", "-o", "pipefail", "-c"]

RUN apt-get update -qq \
    && apt-get install -y --no-install-recommends ca-certificates curl git \
    && rm -rf /var/lib/apt/lists/* \
    && curl -fsSL https://mise.run | MISE_VERSION="$MISE_VERSION" MISE_INSTALL_PATH=/usr/local/bin/mise sh

WORKDIR /opt/toolchain
COPY mise.toml .
RUN export MISE_CACHE_DIR=/tmp/mise-cache \
    && mise trust mise.toml \
    && mise install \
    && mise run android-sdk \
    && rm -rf "$MISE_CACHE_DIR" "$HOME/.android"
