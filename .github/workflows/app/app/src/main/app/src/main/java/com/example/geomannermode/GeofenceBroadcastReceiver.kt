package com.example.geomannermode

  import android.content.BroadcastReceiver
  import android.content.Context
  import android.content.Intent
  import android.media.AudioManager
  import android.widget.Toast
  import com.google.android.gms.location.Geofence
  import com.google.android.gms.location.GeofencingEvent

  class GeofenceBroadcastReceiver : BroadcastReceiver() {

      override fun onReceive(context: Context, intent: Intent) {
          val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
          if (geofencingEvent.hasError()) {
              return
          }

          if (geofencingEvent.geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
              val triggeringGeofences = geofencingEvent.triggeringGeofences ?: return
              val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

              for (geofence in triggeringGeofences) {
                  when (geofence.requestId) {
                      "MANNER_ON_AREA" -> {
                          audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                          Toast.makeText(context, "指定エリアに入ったためマナーモードにしました", Toast.LENGTH_SHORT).show()
                      }
                      "MANNER_OFF_AREA" -> {
                          audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
                          Toast.makeText(context, "指定エリアに入ったためマナーモードを解除しました", Toast.LENGTH_SHORT).show()
                      }
                  }
              }
          }
      }
  }
