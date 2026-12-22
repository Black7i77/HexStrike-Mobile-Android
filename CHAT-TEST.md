# HexStrike Mobile 1.3.1 chat test

This test branch is based on v1.3.1-beta. It contains source and tests. No APK or model is published here. See [issue #4](https://github.com/Black7i77/HexStrike-Mobile-Android/issues/4).

## Quick Linux test

Run with Bash and a JDK (17 or 21) from the repository root.

```bash
bash tests/test-chat-patch.sh
```

Expected output is `Session memory and note ranking tests passed.` This compiles the two standalone Java classes and runs assertions, including 50 shuffled sets of 200 notes. It does not run Android, OCR, or the language model.

## Optional Motorola test build

Use the Android SDK with platform 35, NDK 27.2.12479018 and CMake 3.22.1. Use local Gradle 8.11.1 and JDK 17 or 21. There is no Gradle wrapper. Set ANDROID_HOME to your SDK path. Reuse the known working llama.cpp checkout from your beta build if possible. A new upstream checkout may need compatibility fixes. Keep native dependencies, model files and keys out of commits.

```bash
# From the repository root, in a fresh checkout
export ANDROID_HOME="$HOME/Android/Sdk"
# Replace this with your existing working llama.cpp directory
ln -s /absolute/path/to/llama.cpp app/src/main/cpp/llama.cpp
test -f app/src/main/cpp/llama.cpp/CMakeLists.txt || exit 1
# Optional download of about 1.12 GB. Skip if importing a compatible GGUF via CHANGE MODEL.
bash scripts/prepare-model.sh
"$HOME/Downloads/gradle-8.11.1/bin/gradle" --no-daemon :app:assembleDebug
```

Only install a successful debug build. With your own phone connected and USB debugging authorised, use:

```bash
"$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/debug/app-debug.apk
"$ANDROID_HOME/platform-tools/adb" shell am start -n com.scarface.hexstrikemobile.chattest/com.scarface.hexstrikemobile.MainActivity
```

The test debug package ends in .chattest and starts with separate data. Leave your original app installed. The visual interface and icon are unchanged.

## What to check

1. Start a fresh conversation without matching notes. Say “My test colour is teal. Reply OK.” Then “My test animal is a fox. Reply OK.” Ask “What colour and animal did I give you?” Expect teal and fox. Use Reset conversation context and ask again. The prior messages should no longer be supplied. A model can still guess.
2. Add two local notes with the same title and different information dates. Ask about the full title. Check that the newer note appears first in local references. A newer note is not necessarily accurate.
3. Ask the offline model to read your latest GitHub commit. Expect it to request pasted content. The prompt is a reminder, not a guarantee.
4. Compare both builds with the same GGUF, four threads, mode and prompt. Warm up once, reset context before each run, then record five elapsed times and answer lengths per build. Compare the middle times for similarly sized answers. Note any retries.

The memory budget is 1,200 characters across up to three exchanges. Long prompts omit history. Attachments, note-backed answers and errors clear the history. Model generation speed, factual accuracy, code correctness and device stability are unverified. Report results on issue #4 without private data.
