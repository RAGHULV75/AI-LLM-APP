package com.example.llmai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var importButton: Button
    private lateinit var filePathView: TextView
    private lateinit var userInput: EditText
    private lateinit var sendButton: Button
    private lateinit var chatView: TextView

    private var modelFile: File? = null

    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                val dest = File(filesDir, "model.gguf")
                contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                modelFile = dest
                filePathView.text = "Model Imported: ${dest.name}"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        importButton = findViewById(R.id.importButton)
        filePathView = findViewById(R.id.filePathView)
        userInput = findViewById(R.id.userInput)
        sendButton = findViewById(R.id.sendButton)
        chatView = findViewById(R.id.chatView)

        importButton.setOnClickListener { pickFile() }

        sendButton.setOnClickListener {
            val text = userInput.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            if (modelFile == null) {
                chatView.append("\n⚠ Please import model first.")
                return@setOnClickListener
            }

            chatView.append("\nYou: $text")
            runFakeLLM(text)
            userInput.setText("")
        }
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*" }
        pickFileLauncher.launch(intent)
    }

    private fun runFakeLLM(prompt: String) {
        lifecycleScope.launch {
            val reply = withContext(Dispatchers.IO) { "Fake LLM: $prompt" }
            chatView.append("\nLLM: $reply")
        }
    }
}
