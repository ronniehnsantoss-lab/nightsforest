package com.seuusuario.nightsforest.client;

/** Copia do contador no cliente (preenchida por SyncNightPacket). */
public final class ClientNightData {
    private static int nights;
    private static boolean completed;

    public static void set(int newNights, boolean newCompleted) {
        nights = newNights;
        completed = newCompleted;
    }

    public static int getNights() { return nights; }
    public static boolean isCompleted() { return completed; }

    private ClientNightData() {}
}
