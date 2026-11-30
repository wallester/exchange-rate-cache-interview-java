FROM mcr.microsoft.com/devcontainers/java:3-21-bookworm

RUN apt-get update \
    && apt-get install -y --no-install-recommends maven make \
    && rm -rf /var/lib/apt/lists/*
