package com.example.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private val requestCode = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(5, 12, 25))

        val title = TextView(this)
        title.text = "J.A.R.V.I.S"
        title.textSize = 36f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.CYAN)

        status = TextView(this)
        status.text = "WELCOME, SIR"
        status.textSize = 20f
        status.gravity = Gravity.CENTER
        status.setTextColor(Color.WHITE)

        val button = Button(this)
        button.text = "TALK TO JARVIS"
        button.setOnClickListener {
            listen()
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(button)

        setContentView(layout)
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
            speak("नमस्ते सर, मैं आपका जार्विस हूँ।")
        }
    }

    private fun speak(message: String) {
        status.text = message
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलिए सर")

        try {
            startActivityForResult(intent, requestCode)
        } catch (e: Exception) {
            speak("सर, आवाज पहचानने की सुविधा उपलब्ध नहीं है।")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == this.requestCode &&
            resultCode == RESULT_OK
        ) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val command = results?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""

            when {
                command.contains("समय") || command.contains("time") -> {
                    val time = java.text.SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(java.util.Date())
                    speak("सर, अभी समय है $time")
                }

                command.contains("नमस्ते") || command.contains("hello") -> {
                    speak("नमस्ते सर, आपकी सेवा में हाजिर हूँ।")
                }

                command.contains("तुम कौन") || command.contains("who are you") -> {
                    speak("सर, मैं आपका जार्विस असिस्टेंट हूँ।")
                }

                else -> {
                    speak("सर, मैंने सुना: $command. मैं अभी सीख रहा हूँ।")
                }
            }
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
