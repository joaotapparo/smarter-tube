package com.google.android.exoplayer2.source.sabr.parser.exceptions;

/**
 * The server told us to back off, honor it instead of re-requesting
 * immediately - otherwise we burn exactly the waiting period the server asked for.
 */
public class SabrBackoffError extends SabrStreamError {
    public final int backoffMs;
    /**
     * The server keeps replying ATTESTATION_PENDING: it won't accept the poToken no matter
     * how long we wait. Waiting longer just stalls the player.
     */
    public final boolean isAttestationPending;

    public SabrBackoffError(int backoffMs) {
        this(backoffMs, false);
    }

    public SabrBackoffError(int backoffMs, boolean isAttestationPending) {
        super(String.format("Server asked to back off for %s ms", backoffMs));
        this.backoffMs = backoffMs;
        this.isAttestationPending = isAttestationPending;
    }
}
