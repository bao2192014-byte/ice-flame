package dev.bloxfruits.systems.client;

import dev.bloxfruits.systems.network.Net;

/** Plain data holder: no client-only imports, so it is safe to reference from the packet class. */
public final class ClientData {
    public static Net.Sync state;
    public static void accept(Net.Sync s) { state = s; }
}
