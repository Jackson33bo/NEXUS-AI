#!/bin/bash
# Gradle wrapper script for NEXUS AI
set -e

APP_HOME="${0%/*}"
if [ -z "$GRADLE_USER_HOME" ]; then
    GRADLE_USER_HOME="${HOME}/.gradle"
fi

# Locate java
if [ -n "$JAVA_HOME" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
else
    JAVA_CMD=java
fi

GRADLE_VERSION=8.4
GRADLE_DIST_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
WRAPPER_JAR="${APP_HOME}/gradle/wrapper/gradle-wrapper.jar"

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Gradle wrapper jar not found at $WRAPPER_JAR" >&2
    echo "Please run: gradle wrapper --gradle-version 8.4" >&2
    exit 1
fi

exec "$JAVA_CMD" -jar "$WRAPPER_JAR" "$@"
