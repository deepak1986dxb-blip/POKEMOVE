package com.pokemove.gps
import android.app.*
import android.os.*
import android.content.*
import android.net.Uri
import android.provider.Settings
import android.widget.*
import org.osmdroid.views.MapView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.*
import org.osmdroid.events.MapEventsReceiver
class MainActivity: Activity() {
 lateinit var map:MapView; lateinit var status:TextView; lateinit var lat:EditText; lateinit var lon:EditText
 val route=mutableListOf<GeoPoint>(); lateinit var line:Polyline; lateinit var marker:Marker
 val handler=Handler(Looper.getMainLooper())
 val refresh=object:Runnable{override fun run(){status.text=Simulator.message+if(Simulator.active) " • ${((Simulator.limitMinutes*60000L-(SystemClock.elapsedRealtime()-Simulator.startedAt)).coerceAtLeast(0)/1000)}s remaining" else ""; marker.position=GeoPoint(Simulator.lat,Simulator.lon); map.invalidate();handler.postDelayed(this,1000)}}
 override fun onCreate(b:Bundle?){super.onCreate(b)
 org.osmdroid.config.Configuration.getInstance().userAgentValue=packageName
 val root=LinearLayout(this).apply{orientation=1;setPadding(12,12,12,12)};setContentView(root)
 status=TextView(this);root.addView(status)
 map=MapView(this);map.setMultiTouchControls(true);map.controller.setZoom(14.0);map.controller.setCenter(GeoPoint(Simulator.lat,Simulator.lon));root.addView(map,LinearLayout.LayoutParams(-1,0,1f))
 line=Polyline();map.overlays.add(line);marker=Marker(map);map.overlays.add(marker)
 lat=EditText(this).apply{hint="Latitude";setSingleLine();setText(Simulator.lat.toString())};lon=EditText(this).apply{hint="Longitude";setSingleLine();setText(Simulator.lon.toString())};val coords=LinearLayout(this);coords.addView(lat,LinearLayout.LayoutParams(0,-2,1f));coords.addView(lon,LinearLayout.LayoutParams(0,-2,1f));root.addView(coords)
 map.overlays.add(0,MapEventsOverlay(object:MapEventsReceiver{override fun singleTapConfirmedHelper(p:GeoPoint):Boolean{lat.setText(p.latitude.toString());lon.setText(p.longitude.toString());return true};override fun longPressHelper(p:GeoPoint):Boolean{route.add(p);line.setPoints(route.toList());map.invalidate();return true}}))
 fun button(row:LinearLayout,label:String,action:()->Unit){row.addView(Button(this).apply{text=label;setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f))}
 fun row()=LinearLayout(this).also{root.addView(it)}
 val a=row();button(a,"Start"){if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),1)}else AlertDialog.Builder(this).setTitle("Start mock GPS?").setMessage("Other apps may receive simulated locations. Games may suspend accounts. Use only for authorized testing.").setNegativeButton("Cancel",null).setPositiveButton("Start"){_,_->startForegroundService(Intent(this,Simulator::class.java))}.show()};button(a,"Teleport"){val x=lat.text.toString().toDoubleOrNull();val y=lon.text.toString().toDoubleOrNull();if(x!=null&&y!=null&&x in -90.0..90.0&&y in -180.0..180.0){Simulator.teleport(x,y);map.controller.setCenter(GeoPoint(x,y))}else Toast.makeText(this,"Invalid coordinates",0).show()};button(a,"GPS reset"){stopService(Intent(this,Simulator::class.java))}
 val c=row();button(c,"Joystick"){if(!Settings.canDrawOverlays(this))startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))else if(Simulator.active) startService(Intent(this,Simulator::class.java).setAction("overlay")) else Toast.makeText(this,"Start simulation first",0).show()};button(c,"Walk route"){Simulator.walk(route.map{it.latitude to it.longitude})};button(c,"Pause"){Simulator.pause()}
 val d=row();button(d,"Add point"){val x=lat.text.toString().toDoubleOrNull();val y=lon.text.toString().toDoubleOrNull();if(x!=null&&y!=null&&x in -90.0..90.0&&y in -180.0..180.0){route.add(GeoPoint(x,y));line.setPoints(route.toList());map.invalidate()}};button(d,"Clear route"){route.clear();line.setPoints(emptyList());map.invalidate();Simulator.pause()}
 val safety=row();button(safety,"Session limit"){val choices=arrayOf("5 minutes","15 minutes","30 minutes","60 minutes");AlertDialog.Builder(this).setTitle("Maximum session duration").setItems(choices){_,i->Simulator.limitMinutes=listOf(5,15,30,60)[i]}.show()};button(safety,"Safety / history"){AlertDialog.Builder(this).setTitle("Safety dashboard").setMessage("Mock GPS: ${Simulator.active}\nLimit: ${Simulator.limitMinutes} min\nNo anti-cheat bypass.\n\n"+Simulator.history.joinToString("\n")).setPositiveButton("Close",null).show()};val speed=TextView(this);root.addView(speed);root.addView(SeekBar(this).apply{max=29;progress=4;speed.text="Speed: 5 km/h";setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean){Simulator.speed=(p+1).toDouble();speed.text="Speed: ${p+1} km/h"};override fun onStartTrackingTouch(s:SeekBar?){};override fun onStopTrackingTouch(s:SeekBar?){} })});handler.post(refresh)
 }
 override fun onResume(){super.onResume();map.onResume()};override fun onPause(){map.onPause();super.onPause()};override fun onDestroy(){handler.removeCallbacks(refresh);map.onDetach();super.onDestroy()}
}
