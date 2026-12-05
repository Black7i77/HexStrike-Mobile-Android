# HexStrike Mobile v1.1 — WolfCore Vision (OCR preview)

Built from the uploaded GitHub v0.9.1 source. Original logo, colours, package name and device checks are retained. Camera and gallery read text locally with bundled ML Kit; the language model receives recognized text, **not image pixels**. General photo/object recognition is not included. Code mode requests up to 1024 output tokens (general mode 512); the native context is 4096 tokens. A short previous turn and the device date are supplied to the model. Current date does not provide live information. No live web access. OCR text remains in the on-screen transcript until the activity closes; clearing the attachment only removes it from subsequent prompts. Camera uses the system camera app and temporary private cache files; gallery uses Android's document picker. Build dependencies are downloaded at build time, not required for inference.

## Build on Kali

Use the same compatible llama.cpp checkout that compiled the existing v0.9 build; this archive excludes llama.cpp and the large GGUF. In a terminal:

```bash
cd ~/Downloads/HexStrike-Mobile-v1.1-Source
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
export ANDROID_HOME="$HOME/Android/Sdk"
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
OLD="$HOME/Downloads/HexStrike-Mobile-v0.9-WolfCore-Turbo"
cp -a --reflink=auto "$OLD/app/src/main/cpp/llama.cpp" app/src/main/cpp/
"$HOME/Downloads/gradle-8.13/bin/gradle" --no-daemon :app:assembleDebug
```

If the old checkout is elsewhere, change OLD. Android SDK 35, NDK 27.2.12479018 and CMake 3.22.1 must be installed. To bundle the original 1.5B model, run `bash scripts/prepare-model.sh` before building, or copy the existing matching asset from your old project. Alternatively, install the smaller APK and use CHANGE MODEL; an existing app-private model should be retained if the update is signed with the same key. For better coding, download the optional Qwen2.5-Coder-3B-Instruct Q4_K_M GGUF from https://huggingface.co/Qwen/Qwen2.5-Coder-3B-Instruct-GGUF/tree/main and import via CHANGE MODEL. It needs more RAM and disk space. Test on your own device. Do not uninstall the previous app if the update reports a signing or version conflict: doing so can erase the existing private model and data.

## Test checklist
- Verify original logo, colors and device check; keyboard and controls fit.
- In airplane mode, take a photo of printed text and check OCR; select a screenshot from local storage; cancel both pickers; clear the attachment.
- Ask for a small ordinary programming example in code mode. Check date and next-turn context. Ask about an image with no text: it should explicitly report that full vision is unavailable.
- Inspect merged manifest for no INTERNET permission; verify no camera or storage permission requested by HexStrike itself. An external camera or document provider has its own permissions.
- Verify camera capture and model import survive normal navigation. Check performance and memory usage, and revert to 1.5B if necessary.

## Validation
Source-only experimental build. Java syntax parsed and XML parsed in preparation environment; native compilation, dependency resolution, APK installation, runtime OCR, UI and performance are not yet tested. Existing model API and llama.cpp compatibility must be verified on the developer machine. No APK or model included. No repository changes made.
