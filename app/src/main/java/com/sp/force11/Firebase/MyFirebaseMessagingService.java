package com.sp.force11.Firebase;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.sp.force11.Activity.MainActivity;
import com.sp.force11.R;
import com.sp.force11.Utils.AppUtils;
import com.sp.force11.Utils.UserSessionManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "FCM Service";

    Bitmap bitmap;
    String id;
    String title="force11";
    String message;
    int x = 0;
    UserSessionManager session;

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        AppUtils.showLog(TAG,remoteMessage.toString());

        session = new UserSessionManager(this);

        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ

        id = remoteMessage.getMessageId();
        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            message = remoteMessage.getNotification().getBody();
            title = remoteMessage.getNotification().getTitle();

            AppUtils.showLog(TAG,message);
            AppUtils.showLog(TAG,title);

        }
        String data = remoteMessage.getData().toString();
        try {
            JSONObject mainob = new JSONObject(data);

            JSONObject ob = mainob.getJSONObject("data");

            title = ob.getString("title");
            message = ob.getString("message");

            AppUtils.showLog(TAG,message);
            AppUtils.showLog(TAG,title);


        } catch (JSONException e) {
            e.printStackTrace();
        }
        noti(message, title, bitmap);
    }

    public void noti(String messageBody,String title, Bitmap image)
    {
        NotificationManager notificationManager = (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);

        Intent notificationIntent;
        notificationIntent = new Intent(this, MainActivity.class);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent intent =
                PendingIntent.getActivity(this, 0,
                        notificationIntent,PendingIntent.FLAG_IMMUTABLE);

        String message = messageBody;
        int icon = R.drawable.logo_dhoom11;
        long when = System.currentTimeMillis();
        Uri sound = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.notification);

        Notification notification;

        if(image != null) {
            notification = new NotificationCompat.Builder(this)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(intent)
                    .setSmallIcon(icon)
                    .setWhen(when)
                    .setSound(sound)
                    .setStyle(new NotificationCompat.BigPictureStyle()
                            .bigPicture(image))
//                    .setAutoCancel(true)
                    .build();
        }

        else {
            notification = new NotificationCompat.Builder(this)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(intent)
                    .setSmallIcon(icon)
                    .setWhen(when)
                    .setSound(sound)
//                    .setAutoCancel(true)
                    .build();
        }
        notification.flags |= Notification.FLAG_AUTO_CANCEL;

//        notification.defaults |= Notification.DEFAULT_SOUND;
        notification.defaults =  Notification.DEFAULT_LIGHTS | Notification.DEFAULT_VIBRATE;
        notification.sound = sound;

        x= new Random().nextInt(101);
        notificationManager.notify(x, notification);

        NotificationCompat.Builder mBuilder =
                new NotificationCompat.Builder(getApplicationContext(), getResources().getString(R.string.notification_channel_id));
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0,
                notificationIntent,PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.BigTextStyle bigText = new NotificationCompat.BigTextStyle();
        bigText.bigText(message);
//        bigText.setBigContentTitle("title 2");
//        bigText.setSummaryText("title 3");

        mBuilder.setContentIntent(pendingIntent);
        mBuilder.setSmallIcon(R.drawable.logo);
        mBuilder.setContentTitle(title);
//        mBuilder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        mBuilder.setPriority(Notification.PRIORITY_MAX);
        mBuilder.setStyle(bigText);
        if(session.isNotificationSound())
            mBuilder.setSound(sound);
        mBuilder.setAutoCancel(true);
        if(image != null) {
            mBuilder.setLargeIcon(image);
            mBuilder.setStyle(new NotificationCompat.BigPictureStyle().bigLargeIcon(image));
            mBuilder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(image));
        }

        AppUtils.showLog(TAG,message);
        AppUtils.showLog(TAG,title);
        AppUtils.showLog(TAG,mBuilder.toString());

        mBuilder.setContentText(message).build();
        notificationManager.notify(x, mBuilder.build());
    }
}