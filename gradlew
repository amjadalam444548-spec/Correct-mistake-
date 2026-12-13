#!/bin/sh
# Utopian AI Gradle wrapper launcher (requires gradle or gradle-wrapper.jar)
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
exec java -Xmx64m -Xms64m -classpath "$PWD/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
