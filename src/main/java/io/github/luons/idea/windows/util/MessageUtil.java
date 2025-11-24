package io.github.luons.idea.windows.util;

import com.intellij.notification.*;
import io.github.luons.idea.windows.datacenter.GlobalBus;

public class MessageUtil {
    public static void sendNotification(String title,String message,NotificationType notificationType) {
        NotificationGroupManager.getInstance()
                .getNotificationGroup("lilicode")
                .createNotification(title, message, notificationType)
                .notify(GlobalBus.project);
    }

    public static void sendErrorNotification(String title,String message) {
        sendNotification(title, message, NotificationType.ERROR);
    }
}
