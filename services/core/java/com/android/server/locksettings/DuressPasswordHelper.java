package com.android.server.locksettings;

import android.annotation.Nullable;

import com.android.internal.widget.LockscreenCredential;
import com.android.internal.widget.VerifyCredentialResponse;

/**
 * Stub. Duress-credential handling is not implemented in this build.
 */
public class DuressPasswordHelper {

    DuressPasswordHelper(LockSettingsService lockSettingsService,
            LockSettingsStorage lockSettingsStorage, SyntheticPasswordManager spManager) {
    }

    protected void onVerifyCredentialResult(@Nullable VerifyCredentialResponse res,
            @Nullable LockscreenCredential credential) {
        // No-op stub.
    }

    protected void setDuressCredentials(LockscreenCredential ownerCredential,
            LockscreenCredential pin, LockscreenCredential password) {
        // No-op stub.
    }

    protected boolean hasDuressCredentials(LockscreenCredential ownerCredential) {
        return false;
    }
}
