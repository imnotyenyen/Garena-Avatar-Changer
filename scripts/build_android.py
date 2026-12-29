#!/usr/bin/env python3
"""Build the Rust core for Android and package the signed APK.

The script is intentionally stdlib-only. It calls cargo-ndk for the native
libraries and Gradle (through the wrapper) for the Compose/Miuix app.
"""

from __future__ import annotations

import argparse
import hashlib
import os
import shutil
import subprocess
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
ANDROID = ROOT / "android"
VERSION = "1.0.0"
ABIS = ("arm64-v8a", "armeabi-v7a", "x86_64")
DEFAULT_NDK = "29.0.14206865"


def run(command: list[str], *, cwd: Path | None = None, env: dict[str, str] | None = None) -> None:
    print("+ " + " ".join(str(part) for part in command), flush=True)
    subprocess.run(command, cwd=str(cwd or ROOT), env=env, check=True)


def find_sdk() -> Path:
    candidates = [
        os.environ.get("ANDROID_HOME"),
        os.environ.get("ANDROID_SDK_ROOT"),
    ]
    local_properties = ANDROID / "local.properties"
    if local_properties.is_file():
        for line in local_properties.read_text(encoding="utf-8").splitlines():
            if line.strip().startswith("sdk.dir="):
                value = line.split("=", 1)[1].strip()
                value = value.replace("\\\\", "\\").replace("\\:", ":").replace("\\ ", " ")
                candidates.append(value)
    candidates.extend(
        [
            str(Path.home() / "AppData/Local/Android/Sdk"),
            str(Path.home() / "Android/Sdk"),
            str(Path.home() / "Library/Android/sdk"),
            "/opt/android-sdk",
            "/usr/local/lib/android/sdk",
        ]
    )
    for candidate in candidates:
        if candidate:
            path = Path(candidate).expanduser()
            if (path / "build-tools").is_dir() and (path / "platforms").is_dir():
                return path.resolve()
    raise SystemExit(
        "Android SDK not found. Set ANDROID_HOME or create android/local.properties with sdk.dir=..."
    )


def find_ndk(sdk: Path) -> Path:
    candidates = [
        os.environ.get("ANDROID_NDK_HOME"),
        os.environ.get("ANDROID_NDK_ROOT"),
        str(sdk / "ndk" / DEFAULT_NDK),
    ]
    for candidate in candidates:
        if candidate:
            path = Path(candidate).expanduser()
            if (path / "toolchains/llvm/prebuilt").is_dir():
                return path.resolve()
    raise SystemExit(
        f"Android NDK {DEFAULT_NDK} not found. Install it with sdkmanager or set ANDROID_NDK_HOME."
    )


def find_cargo() -> str:
    cargo = shutil.which("cargo")
    if cargo:
        return cargo
    cargo_home = os.environ.get("CARGO_HOME") or str(Path.home() / ".cargo")
    for name in ("cargo.exe", "cargo"):
        candidate = Path(cargo_home) / "bin" / name
        if candidate.is_file():
            return str(candidate)
    raise SystemExit("cargo not found on PATH. Install Rust and cargo-ndk 4.1.2 first.")


def find_java() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        for name in ("java.exe", "java"):
            candidate = Path(java_home) / "bin" / name
            if candidate.is_file():
                return str(candidate)
    java = shutil.which("java")
    if java:
        return java
    raise SystemExit("Java 17 not found. Set JAVA_HOME to a JDK 17 installation.")


def build_rust(env: dict[str, str]) -> None:
    jni_libs = ANDROID / "app" / "src" / "main" / "jniLibs"
    if jni_libs.exists():
        shutil.rmtree(jni_libs)
    jni_libs.mkdir(parents=True)
    command = [
        find_cargo(),
        "ndk",
        *[part for abi in ABIS for part in ("-t", abi)],
        "-o",
        str(jni_libs),
        "--platform",
        "28",
        "build",
        "--release",
        "--locked",
    ]
    run(command, env=env)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    variant_group = parser.add_mutually_exclusive_group()
    variant_group.add_argument("--release", action="store_true", help="build the release variant (default)")
    variant_group.add_argument("--debug", action="store_true", help="build the debug variant instead of release")
    parser.add_argument("--skip-rust", action="store_true", help="reuse the native libraries in jniLibs")
    parser.add_argument("--out", help="copy the final APK to this path")
    args = parser.parse_args()

    sdk = find_sdk()
    ndk = find_ndk(sdk)
    java = find_java()
    env = os.environ.copy()
    env["ANDROID_HOME"] = str(sdk)
    env["ANDROID_SDK_ROOT"] = str(sdk)
    env["ANDROID_NDK_HOME"] = str(ndk)
    env.setdefault("JAVA_HOME", str(Path(java).resolve().parents[1]))

    if args.skip_rust and not any((ANDROID / "app/src/main/jniLibs").glob("*/*.so")):
        raise SystemExit("--skip-rust was passed but jniLibs has no native libraries")
    if not args.skip_rust:
        build_rust(env)

    release = not args.debug
    task = "assembleRelease" if release else "assembleDebug"
    if release and not env.get("ANDROID_KEYSTORE_PATH"):
        print(
            "WARNING: ANDROID_KEYSTORE_PATH is not set; Gradle will sign this release "
            "with the local debug keystore.",
            flush=True,
        )
    wrapper_jar = ANDROID / "gradle" / "wrapper" / "gradle-wrapper.jar"
    run(
        [
            java,
            "-Dfile.encoding=UTF-8",
            "-classpath",
            str(wrapper_jar),
            "org.gradle.wrapper.GradleWrapperMain",
            "--no-daemon",
            "--console=plain",
            task,
        ],
        cwd=ANDROID,
        env=env,
    )

    variant = "release" if release else "debug"
    built = ANDROID / "app/build/outputs/apk" / variant / f"app-{variant}.apk"
    if not built.is_file():
        raise SystemExit(f"Gradle finished but no APK was found at {built}")

    default_name = f"GarenaAvatarChanger-v{VERSION}{'' if release else '-debug'}.apk"
    output = Path(args.out) if args.out else ROOT / "Final" / default_name
    output = output if output.is_absolute() else ROOT / output
    output.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(built, output)
    digest = hashlib.sha256(output.read_bytes()).hexdigest()
    print(f"\nAPK: {output}")
    print(f"Size: {output.stat().st_size:,} bytes")
    print(f"SHA-256: {digest}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
