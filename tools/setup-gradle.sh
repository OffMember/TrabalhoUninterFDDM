#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
base=https://raw.githubusercontent.com/gradle/gradle/v8.9.0
for file in gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar; do
  curl --fail --location --retry 2 "$base/$file" -o "$file"
done
chmod +x gradlew
printf '%s\n' 'Wrapper oficial 8.9 obtido. Abra a pasta NovaMeridiana no Android Studio.'
