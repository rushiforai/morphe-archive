# syntax=docker/dockerfile:1
FROM denoland/deno:bin AS deno

# The BgUtils proof-of-origin token server, built on the same base as the app
# so its native canvas module matches the runtime's libraries.
FROM oven/bun:debian AS pot-server
# Changing the version needs the release tarball's new checksum below.
ARG BGUTIL_VERSION=2.0.2
COPY --from=deno /deno /usr/local/bin/deno
ADD --checksum=sha256:1f2ae9ec39405b8e80397dfc2551f58deed09d8dff4b2b8fbc314df8e091c0a1 \
  https://github.com/Brainicism/bgutil-ytdlp-pot-provider/archive/refs/tags/${BGUTIL_VERSION}.tar.gz /tmp/bgutil.tar.gz
RUN mkdir /bgutil \
  && tar -xzf /tmp/bgutil.tar.gz -C /bgutil --strip-components=1 \
  && cd /bgutil/server \
  && DENO_DIR=/tmp/deno deno install --allow-scripts=npm:canvas --frozen

FROM oven/bun:debian
ARG BGUTIL_VERSION=2.0.2

RUN apt-get update && apt-get upgrade -y \
  && apt-get install -y --no-install-recommends \
    ca-certificates ffmpeg fonts-noto-cjk fonts-noto-color-emoji \
    fonts-noto-core python3 \
  && rm -rf /var/lib/apt/lists/*
# python3-venv is only needed to create the venv; it's purged afterwards with
# the bootstrap pip and setuptools wheels it ships, which go stale.
RUN apt-get update && apt-get install -y --no-install-recommends python3-venv \
  && python3 -m venv /opt/yt-dlp \
  && /opt/yt-dlp/bin/pip install --no-cache-dir --upgrade "pip>=26.3" \
  && /opt/yt-dlp/bin/pip install --no-cache-dir --upgrade --pre "yt-dlp[default]" \
    "bgutil-ytdlp-pot-provider==${BGUTIL_VERSION}" \
    "requests>=2.34.2" "urllib3>=2.8.0" "certifi>=2026.11.20" \
  && apt-get purge -y --auto-remove python3-venv python3.13-venv \
    python3-pip-whl python3-setuptools-whl \
  && rm -rf /var/lib/apt/lists/*

COPY --from=deno /deno /usr/local/bin/deno
COPY --from=pot-server /bgutil/server /opt/bgutil/server
# The Doom engine, with the shareware episode built in (src/doom.ts). It is
# GPL-2.0-or-later, from https://github.com/jacobenget/doom.wasm. Changing the
# version needs the new checksums. ADD would make the folder with the files'
# mode, which bun could not open.
RUN mkdir /opt/doom
ADD --chmod=644 --checksum=sha256:8edfe49a7583fd975199969302d8e9adcf8e714d0af72bf3e672f991fd810faa \
  https://github.com/jacobenget/doom.wasm/releases/download/v0.1.0/doom-v0.1.0.wasm /opt/doom/doom.wasm
ADD --chmod=644 --checksum=sha256:8177f97513213526df2cf6184d8ff986c675afb514d4e68a404010521b880643 \
  https://raw.githubusercontent.com/jacobenget/doom.wasm/v0.1.0/LICENSE /opt/doom/LICENSE
ENV PATH="/opt/yt-dlp/bin:${PATH}" \
    BGUTIL_SERVER_HOME=/opt/bgutil/server \
    BIND_ADDRESS=127.0.0.1 \
    PORT=3210

WORKDIR /app
COPY --chown=bun:bun package.json bun.lock ./
COPY --chown=bun:bun patches ./patches
RUN bun install --frozen-lockfile --production
COPY --chown=bun:bun index.ts tsconfig.json ./
COPY --chown=bun:bun src ./src
# A volume takes its mount point's owner, and the app writes there as bun.
RUN mkdir -p /app/data && chown bun:bun /app/data

USER bun
VOLUME ["/app/data"]
EXPOSE 3210
CMD ["bun", "run", "start"]
