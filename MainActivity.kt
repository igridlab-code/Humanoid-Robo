package com.robot.voice

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.UUID
import kotlin.concurrent.thread

data class Step(val kind: Char, val code: Char, val ms: Long = 0)
data class RobotTask(val name: String, val steps: List<Step>)

class MainActivity : Activity() {
    private val spp=UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private val bt by lazy { BluetoothAdapter.getDefaultAdapter() }
    private var motor:BluetoothSocket?=null; private var servo:BluetoothSocket?=null
    private lateinit var status:TextView; private lateinit var apiKey:EditText
    private val voice=501
    private fun m(c:Char,t:Long)=Step('M',c,t); private fun v(c:Char,t:Long)=Step('V',c,t)
    private val tasks=listOf(
      RobotTask("Welcome everyone",listOf(v('2',1900),v('1',1400),v('5',5000))), RobotTask("Greet with a handshake",listOf(v('2',1900),v('5',5000))), RobotTask("Wave hello",listOf(v('1',1400),v('5',5000))), RobotTask("Bow and greet",listOf(v('1',1400),v('2',1900))), RobotTask("Look left and right",listOf(v('2',1900))), RobotTask("Look around the room",listOf(v('2',1900),v('2',1900))), RobotTask("Nod and greet",listOf(v('2',1900),v('1',1400))), RobotTask("Show both arms",listOf(v('1',1400))), RobotTask("Introduce yourself",listOf(v('2',1900),v('5',5000))), RobotTask("Celebrate success",listOf(v('A',9000))),
      RobotTask("Return to home pose",listOf(v('0',2600))), RobotTask("Stretch shoulders",listOf(v('1',1400),v('0',2600))), RobotTask("Move left arm",listOf(v('3',1200))), RobotTask("Move right arm",listOf(v('4',1200))), RobotTask("Shake hands twice",listOf(v('5',5000),v('5',5000))), RobotTask("Robot dance",listOf(v('A',9000))), RobotTask("Say hello then rest",listOf(v('5',5000),v('0',2600))), RobotTask("Look left then wave",listOf(v('2',1900),v('5',5000))), RobotTask("Look right then wave",listOf(v('2',1900),v('5',5000))), RobotTask("Raise arms to greet",listOf(v('1',1400),v('5',5000))),
      RobotTask("Drive forward briefly",listOf(m('F',900))), RobotTask("Drive forward",listOf(m('F',1400))), RobotTask("Reverse briefly",listOf(m('B',900))), RobotTask("Reverse",listOf(m('B',1300))), RobotTask("Turn left",listOf(m('L',900))), RobotTask("Turn right",listOf(m('R',900))), RobotTask("Make a U-turn left",listOf(m('L',1800))), RobotTask("Make a U-turn right",listOf(m('R',1800))), RobotTask("Move forward and stop",listOf(m('F',1000),m('S',0))), RobotTask("Back up and stop",listOf(m('B',1000),m('S',0))),
      RobotTask("Turn left and stop",listOf(m('L',800),m('S',0))), RobotTask("Turn right and stop",listOf(m('R',800),m('S',0))), RobotTask("Move forward then reverse",listOf(m('F',900),m('B',900),m('S',0))), RobotTask("Drive in a small square",listOf(m('F',650),m('R',600),m('F',650),m('R',600),m('F',650),m('R',600),m('F',650),m('S',0))), RobotTask("Zigzag drive",listOf(m('F',700),m('L',600),m('F',700),m('R',600),m('S',0))), RobotTask("Approach and greet",listOf(m('F',750),m('S',0),v('5',5000))), RobotTask("Back away after greeting",listOf(v('5',5000),m('B',750),m('S',0))), RobotTask("Turn then greet",listOf(m('L',650),m('S',0),v('5',5000))), RobotTask("Drive up and look around",listOf(m('F',750),m('S',0),v('2',1900))), RobotTask("Come forward and wave",listOf(m('F',750),m('S',0),v('1',1400),v('5',5000))),
      RobotTask("Spin and celebrate",listOf(m('L',1200),m('S',0),v('A',9000))), RobotTask("Start up routine",listOf(v('0',2600),m('F',650),m('S',0))), RobotTask("Stop and reset robot",listOf(m('S',0),v('0',2600))), RobotTask("Make space by reversing",listOf(m('B',950),m('S',0))), RobotTask("Turn around and return",listOf(m('L',1400),m('S',0),m('F',750),m('S',0))), RobotTask("Patrol forward and turn",listOf(m('F',900),m('R',650),m('F',900),m('S',0))), RobotTask("Show arms then handshake",listOf(v('1',1400),v('5',5000))), RobotTask("Look around then handshake",listOf(v('2',1900),v('5',5000))), RobotTask("Welcome, then return home",listOf(v('2',1900),v('1',1400),v('5',5000),v('0',2600))), RobotTask("All servo actions routine",listOf(v('A',9000)))
    )
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);buildUi();if(bt==null)say("This phone has no Bluetooth")else requestPerms()}
    private fun buildUi(){
      val root=LinearLayout(this).apply{orientation=1;setPadding(18,18,18,18);setBackgroundColor(0xff101820.toInt())};val scroll=ScrollView(this);val body=LinearLayout(this).apply{orientation=1};scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
      fun title(s:String){body.addView(TextView(this).apply{text=s;textSize=22f;setTextColor(-1);setPadding(0,12,0,8)})}
      fun btn(s:String,a:()->Unit){body.addView(Button(this).apply{text=s;setOnClickListener{a()}})}
      title("🤖 Robot Voice Remote")
      body.addView(TextView(this).apply{text="Pair ESP32_Motor and ESP32_Robot in Android Bluetooth settings, then connect them here.";setTextColor(0xffbccbd3.toInt());textSize=15f})
      btn("Connect motor ESP32"){choose(true)};btn("Connect servo ESP32"){choose(false)}
      title("Gear motors"); btn("▲ Forward"){sendMotor('F')};btn("◀ Left"){sendMotor('L')};btn("■ STOP"){sendMotor('S')};btn("Right ▶"){sendMotor('R')};btn("▼ Backward"){sendMotor('B')}
      title("Servo controls"); listOf("Shoulders" to '1',"Turn head" to '2',"Left elbow" to '3',"Right elbow" to '4',"Handshake" to '5',"Home" to '0',"Full servo routine" to 'A').forEach{(n,c)->btn(n){sendServo(c)}}
      title("Voice and AI tasks");btn("🎙 Speak a robot command"){listen()};btn("Browse 50 robot tasks"){showTasks()}
      apiKey=EditText(this).apply{hint="Paste Gemini API key";inputType=129};body.addView(apiKey)
      status=TextView(this).apply{text="Ready. Connect both boards.";setTextColor(0xff71e1b1.toInt());textSize=15f;setPadding(10,14,10,14)};root.addView(status);setContentView(root)
    }
    private fun requestPerms(){if(android.os.Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),99)}
    private fun choose(isMotor:Boolean){try{val ds=bt.bondedDevices.toList();if(ds.isEmpty()){say("Pair both boards in Android Settings → Bluetooth first");return};AlertDialog.Builder(this).setTitle(if(isMotor)"Select motor board" else "Select servo board").setItems(ds.map{"${it.name} (${it.address})"}.toTypedArray()){_,i->connect(ds[i],isMotor)}.show()}catch(e:Exception){say("Bluetooth permission: ${e.message}")}}
    private fun connect(d:BluetoothDevice,isMotor:Boolean){say("Connecting to ${d.name}…");thread{try{bt.cancelDiscovery();val s=d.createRfcommSocketToServiceRecord(spp);s.connect();if(isMotor)motor=s else servo=s;runOnUiThread{say("Connected: ${d.name}")}}catch(e:Exception){runOnUiThread{say("Could not connect. Pair the ESP32 first. ${e.message}")}}}}
    private fun sendMotor(c:Char){write(motor,c.toString(),"Motor $c")};private fun sendServo(c:Char){write(servo,c.toString(),"Servo $c")}
    private fun write(s:BluetoothSocket?,v:String,msg:String){if(s==null||!s.isConnected){say("Connect the required ESP32 first");return};thread{try{s.outputStream.write(v.toByteArray());s.outputStream.flush();runOnUiThread{say(msg)}}catch(e:Exception){runOnUiThread{say("Send failed: ${e.message}")}}}}
    private fun listen(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),99);return};try{startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault());putExtra(RecognizerIntent.EXTRA_PROMPT,"Say a robot task")},voice)}catch(e:Exception){say("Speech recognition unavailable: ${e.message}")}}
    @Deprecated("legacy callback") override fun onActivityResult(req:Int,res:Int,data:Intent?){super.onActivityResult(req,res,data);if(req==voice&&res==RESULT_OK){val q=data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty();say("Heard: $q");interpret(q)}}
    private fun interpret(q:String){val key=apiKey.text.toString().trim();if(key.isEmpty()){val i=tasks.indexOfFirst{q.contains(it.name, true)};if(i>=0){runTask(i);return};routeBasic(q);return};say("Gemini is matching your request to a safe built-in task…");thread{try{val labels=tasks.mapIndexed{i,t->"${i+1}: ${t.name}"}.joinToString("\n");val prompt="Select the single closest task from this list for the robot. Return only JSON {\"task_id\": integer}; use 0 if unsafe or no match. Never invent commands. Tasks:\n$labels";val payload=JSONObject().put("system_instruction",JSONObject().put("parts",JSONArray().put(JSONObject().put("text",prompt)))).put("contents",JSONArray().put(JSONObject().put("parts",JSONArray().put(JSONObject().put("text",q))))).put("generationConfig",JSONObject().put("temperature",0).put("responseMimeType","application/json").put("maxOutputTokens",40));val c=URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent").openConnection() as HttpURLConnection;c.requestMethod="POST";c.connectTimeout=15000;c.readTimeout=20000;c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("x-goog-api-key",key);c.doOutput=true;c.outputStream.use{it.write(payload.toString().toByteArray())};val stream=if(c.responseCode in 200..299)c.inputStream else c.errorStream;val result=stream.bufferedReader().readText();if(c.responseCode !in 200..299)throw Exception("Gemini HTTP ${c.responseCode}: $result");val text=JSONObject(result).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");val id=JSONObject(text).optInt("task_id",0);runOnUiThread{if(id in 1..tasks.size)runTask(id-1) else say("Gemini found no safe matching task")};c.disconnect()}catch(e:Exception){runOnUiThread{say("AI error: ${e.message}")}}}}
    private fun routeBasic(q:String){val s=q.lowercase();when{ "stop" in s->sendMotor('S');"forward" in s->sendMotor('F');"back" in s||"reverse" in s->sendMotor('B');"left" in s->sendMotor('L');"right" in s->sendMotor('R');"handshake" in s||"shake hands" in s->sendServo('5');"home" in s||"reset" in s->sendServo('0');"head" in s||"look" in s->sendServo('2');"wave" in s||"welcome" in s||"hello" in s->sendServo('1');"dance" in s||"routine" in s->sendServo('A');else->say("Add Gemini API key to understand custom phrases, or choose a task")}}
    private fun runTask(i:Int){val t=tasks[i];if(t.steps.any{it.kind=='M'}&&(motor==null||motor?.isConnected!=true)){say("Connect motor board to run this task");return};if(t.steps.any{it.kind=='V'}&&(servo==null||servo?.isConnected!=true)){say("Connect servo board to run this task");return};say("Running ${i+1}. ${t.name}");thread{try{for(st in t.steps){val s=if(st.kind=='M')motor else servo;if(s==null||!s.isConnected)throw Exception("Bluetooth disconnected");s.outputStream.write(st.code.code);s.outputStream.flush();if(st.ms>0)Thread.sleep(st.ms)};motor?.takeIf{it.isConnected}?.outputStream?.apply{write('S'.code);flush()};runOnUiThread{say("Finished: ${t.name}")}}catch(e:Exception){motor?.let{try{it.outputStream.write('S'.code)}catch(_:Exception){}};runOnUiThread{say("Task stopped: ${e.message}")}}}}
    private fun showTasks(){AlertDialog.Builder(this).setTitle("50 robot tasks").setItems(tasks.mapIndexed{i,t->"${i+1}. ${t.name}"}.toTypedArray()){_,i->runTask(i)}.show()}
    private fun say(s:String){if(::status.isInitialized)status.text=s}
    override fun onDestroy(){super.onDestroy();try{motor?.close();servo?.close()}catch(_:Exception){}}
}
