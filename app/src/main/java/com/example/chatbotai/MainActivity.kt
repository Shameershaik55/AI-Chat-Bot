package com.example.chatbotai

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: Button
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()
    private val replyGenerator = ReplyGenerator()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer ${Config.OPENROUTER_API_KEY}")
                .header("Referer", "https://your-app.com")
                .header("HTTP-Referer", "https://your-app.com")
                .header("X-Title", "Android AI Chatbot")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        )
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(Config.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val aiService = retrofit.create(AiService::class.java)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Initialize views
        chatRecyclerView = findViewById(R.id.chatRecyclerView)
        messageEditText = findViewById(R.id.messageEditText)
        sendButton = findViewById(R.id.sendButton)

        // Handle edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup RecyclerView
        chatAdapter = ChatAdapter(messages)
        chatRecyclerView.adapter = chatAdapter
        chatRecyclerView.layoutManager = LinearLayoutManager(this)

        // Set click listener
        sendButton.setOnClickListener {
            val text = messageEditText.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text)
                messageEditText.text.clear()
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun sendMessage(text: String) {
        // 1. Add user message to UI
        val userMessage = ChatMessage(text, "User")
        messages.add(userMessage)
        chatAdapter.notifyItemInserted(messages.size - 1)
        chatRecyclerView.scrollToPosition(messages.size - 1)

        // 2. Build an OpenRouter request with the current chat history
        val openRouterMessages = messages.map { msg ->
            OpenRouterMessage(
                role = if (msg.sender == "User") "user" else "assistant",
                content = msg.text
            )
        }
        val request = OpenRouterRequest(
            model = Config.MODEL,
            messages = openRouterMessages
        )

        // 3. Call OpenRouter API and handle response or failure explicitly
        aiService.getCompletion(request).enqueue(object : Callback<OpenRouterResponse> {
            override fun onResponse(call: Call<OpenRouterResponse>, response: Response<OpenRouterResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    val aiReply = body?.choices?.firstOrNull()?.message?.content
                    if (!aiReply.isNullOrBlank()) {
                        addAiMessage(aiReply)
                    } else {
                        android.util.Log.e("MainActivity", "OpenRouter responded successfully but returned empty content")
                        addAiMessage(replyGenerator.generateReply(text))
                    }
                } else {
                    val errorBody = response.errorBody()?.string().orEmpty()
                    val errorMessage = "OpenRouter error ${response.code()}: ${response.message()} - $errorBody"
                    android.util.Log.e("MainActivity", errorMessage)
                    addAiMessage("OpenRouter service error: ${response.code()} - ${response.message()}\n$errorBody")
                }
            }

            override fun onFailure(call: Call<OpenRouterResponse>, t: Throwable) {
                android.util.Log.e("MainActivity", "OpenRouter request failed", t)
                addAiMessage("OpenRouter request failed: ${t.message ?: "unknown error"}")
            }
        })
    }

    private fun addAiMessage(text: String) {
        val aiMessage = ChatMessage(text, "AI")
        messages.add(aiMessage)
        chatAdapter.notifyItemInserted(messages.size - 1)
        chatRecyclerView.scrollToPosition(messages.size - 1)
    }
}
