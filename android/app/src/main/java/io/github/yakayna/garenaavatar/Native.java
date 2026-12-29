package io.github.yakayna.garenaavatar;

/**
 * The only Java-facing surface of the Rust core.
 *
 * Normal operation errors are returned as JSON; this class intentionally
 * exposes no account storage, logging or analytics methods.
 */
public final class Native {
    static {
        System.loadLibrary("garena_avatar_core");
    }

    private Native() {
    }

    public static native byte[] prepareImage(byte[] input);

    public static native String changeAvatar(String account, String password, byte[] image, String model);

    public static native String continueCaptcha(long handle, String answer);

    public static native void cancel(long handle);

    public static native String version();
}

