package com.example.geomannermode

  import android.Manifest
  import android.annotation.SuppressLint
  import android.app.NotificationManager
  import android.app.PendingIntent
  import android.content.Context
  import android.content.Intent
  import android.content.pm.PackageManager
  import android.os.Build
  import android.os.Bundle
  import android.provider.Settings
  import android.widget.Button
  import android.widget.LinearLayout
  import android.widget.TextView
  import android.widget.Toast
  import androidx.appcompat.app.AppCompatActivity
  import androidx.core.app.ActivityCompat
  import com.google.android.gms.location.Geofence
  import com.google.android.gms.location.GeofencingClient
  import com.google.android.gms.location.GeofencingRequest
  import com.google.android.gms.location.LocationServices

  class MainActivity : AppCompatActivity() {

      private lateinit var geofencingClient: GeofencingClient
      private lateinit var statusText: TextView

      // ★設定したい場所の緯度・経度
      private val mannerOnLat = 38.1715
      private val mannerOnLng = 140.8919
      private val mannerOffLat = 38.1800
      private val mannerOffLng = 140.8950
      private val radiusMeters = 100f

      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)

          val layout = LinearLayout(this).apply {
              orientation = LinearLayout.VERTICAL
              setPadding(60, 120, 60, 60)
          }

          statusText = TextView(this).apply {
              text = "ステータス: 未登録\n1. まず権限を許可してください\n2. エリア監視を開始してください"
              textSize = 16f
              setPadding(0, 0, 0, 40)
          }

          val btnDndPermission = Button(this).apply {
              text = "1. マナーモード変更権限を許可"
              setOnClickListener { requestDndPermission() }
          }

          val btnLocationPermission = Button(this).apply {
              text = "2. 位置情報権限を許可"
              setOnClickListener { requestLocationPermissions() }
          }

          val btnStart = Button(this).apply {
              text = "3. GPSエリア監視を開始する"
              setOnClickListener { registerGeofences() }
          }

          layout.addView(statusText)
          layout.addView(btnDndPermission)
          layout.addView(btnLocationPermission)
          layout.addView(btnStart)
          setContentView(layout)

          geofencingClient = LocationServices.getGeofencingClient(this)
      }

      private fun requestDndPermission() {
          val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
          if (!notificationManager.isNotificationPolicyAccessGranted) {
              val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
              startActivity(intent)
          } else {
              Toast.makeText(this, "マナーモード変更権限はすでに許可されています", Toast.LENGTH_SHORT).show()
          }
      }

      private fun requestLocationPermissions() {
          val permissions = mutableListOf(
              Manifest.permission.ACCESS_FINE_LOCATION,
              Manifest.permission.ACCESS_COARSE_LOCATION
          )
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 100)
          }
      }

      @SuppressLint("MissingPermission")
      private fun registerGeofences() {
          if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
              != PackageManager.PERMISSION_GRANTED
          ) {
              Toast.makeText(this, "先に位置情報権限を許可してください", Toast.LENGTH_SHORT).show()
              return
          }

          val geofenceList = listOf(
              Geofence.Builder()
                  .setRequestId("MANNER_ON_AREA")
                  .setCircularRegion(mannerOnLat, mannerOnLng, radiusMeters)
                  .setExpirationDuration(Geofence.NEVER_EXPIRE)
                  .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                  .build(),
              Geofence.Builder()
                  .setRequestId("MANNER_OFF_AREA")
                  .setCircularRegion(mannerOffLat, mannerOffLng, radiusMeters)
                  .setExpirationDuration(Geofence.NEVER_EXPIRE)
                  .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER)
                  .build()
          )

          val request = GeofencingRequest.Builder().apply {
              setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
              addGeofences(geofenceList)
          }.build()

          val intent = Intent(this, GeofenceBroadcastReceiver::class.java)
          val pendingIntent = PendingIntent.getBroadcast(
              this,
              0,
              intent,
              PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
          )

          geofencingClient.addGeofences(request, pendingIntent).run {
              addOnSuccessListener {
                  statusText.text = "ステータス: 監視中！\n指定の半径${radiusMeters}m以内に入ると自動で切り替わります。"
                  Toast.makeText(this@MainActivity, "エリア監視を開始しました", Toast.LENGTH_SHORT).show()
              }
              addOnFailureListener {
                  statusText.text = "ステータス: 登録失敗\nエラー: ${it.message}\n（設定で位置情報を「常に許可」にしてください）"
              }
          }
      }
  }
