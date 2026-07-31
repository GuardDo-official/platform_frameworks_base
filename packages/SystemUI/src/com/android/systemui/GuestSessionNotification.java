/*
 * Copyright (C) 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.systemui;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;

import com.android.internal.messages.nano.SystemMessageProto;
import com.android.systemui.res.R;
import com.android.systemui.util.NotificationChannels;

import javax.inject.Inject;

/**
 * Posts a persistent notification on entry to guest mode
 */
public final class GuestSessionNotification {

    private static final String TAG = GuestSessionNotification.class.getSimpleName();

    private final Context mContext;
    private final NotificationManager mNotificationManager;

    @Inject
    public GuestSessionNotification(Context context,
            NotificationManager notificationManager) {
        mContext = context;
        mNotificationManager = notificationManager;
    }

    private void overrideNotificationAppName(Notification.Builder notificationBuilder) {
        final Bundle extras = new Bundle();
        String appName = mContext.getString(R.string.guest_notification_app_name);

        extras.putString(Notification.EXTRA_SUBSTITUTE_APP_NAME, appName);

        notificationBuilder.addExtras(extras);
    }
}
