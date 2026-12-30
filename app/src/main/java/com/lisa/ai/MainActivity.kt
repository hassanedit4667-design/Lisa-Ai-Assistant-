package com.lisa.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var text: TextView
    private lateinit var tts: TextToSpeech
    private var torchOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA), 1)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(60, 120, 60, 60)
        text = TextView(this)
        text.text = "Lisa AI\n\nButton dabao aur bolo"
        text.textSize = 24f
        val button = Button(this)
        button.text = "🎤 BOLO"
        button.textSize = 24f
        button.setOnClickListener { listen() }
        layout.addView(text)
        layout.addView(button)
        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts.language = Locale("ur", "PK")
    }

    private fun speak(s: String) {
        text.text = s
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "lisa")
    }

    private fun listen() {
        val recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle) {
                val list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!list.isNullOrEmpty()) handle(list[0].lowercase())
            }
            override fun onError(error: Int) { speak("Samajh nahi aya, dobara bolo") }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
        recognizer.startListening(intent)
        text.text = "Sun rahi hoon..."
    }

    private fun handle(cmd: String) {
        when {
            cmd.contains("torch") || cmd.contains("ٹارچ") || cmd.contains("flash") -> {
                torchOn = !torchOn
                try {
                    val cm = getSystemService(CAMERA_SERVICE) as CameraManager
                    cm.setTorchMode(cm.cameraIdList[0], torchOn)
                    speak(if (torchOn) "Torch on kar di" else "Torch off kar di")
                } catch (e: Exception) { speak("Torch nahi chali") }
            }
            cmd.contains("time") || cmd.contains("وقت") || cmd.contains("ٹائم") -> {
                val time = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
                speak("Abhi time hai $time")
            }
            cmd.contains("youtube") || cmd.contains("یوٹیوب") -> openApp("com.google.android.youtube", "YouTube khol diya")
            cmd.contains("whatsapp") || cmd.contains("واٹس") -> openApp("com.whatsapp", "WhatsApp khol diya")
            cmd.contains("camera") || cmd.contains("کیمرہ") -> {
                startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
                speak("Camera khol diya")
            }
            cmd.contains("vibrate") || cmd.contains("وائبریٹ") -> {
                val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
                v.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                speak("Vibrate kar diya")
            }
            cmd.contains("salam") || cmd.contains("سلام") || cmd.contains("hello") -> speak("Wa alaikum assalam, main Lisa hoon")
            cmd.contains("naam") || cmd.contains("نام") -> speak("Mera naam Lisa hai")
            else -> speak("Tum ne kaha: $cmd")
        }
    }

    private fun openApp(pkg: String, msg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) { startActivity(intent); speak(msg) }
        else speak("Ye app mobile mein nahi hai")
    }
}
