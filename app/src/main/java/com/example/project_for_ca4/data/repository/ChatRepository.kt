package com.example.project_for_ca4.data.repository

import com.example.project_for_ca4.data.model.Booking
import com.example.project_for_ca4.data.model.ChatMessage
import com.example.project_for_ca4.data.model.Machine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

interface ChatRepository {
    suspend fun sendMessage(
        userPrompt: String,
        chatHistory: List<ChatMessage>,
        machines: List<Machine>,
        userBookings: List<Booking>,
    ): ChatMessage
}

class ChatRepositoryImpl : ChatRepository {

    private val groqApiKey = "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"
    private val groqApiUrl = "https://api.groq.com/openai/v1/chat/completions"
    private val modelName = "llama-3.3-70b-versatile"

    override suspend fun sendMessage(
        userPrompt: String,
        chatHistory: List<ChatMessage>,
        machines: List<Machine>,
        userBookings: List<Booking>,
    ): ChatMessage = withContext(Dispatchers.IO) {
        val availableCount = machines.count { it.status == Machine.STATUS_AVAILABLE }
        val occupiedCount = machines.count { it.status == Machine.STATUS_OCCUPIED }
        val maintenanceCount = machines.count { it.status == Machine.STATUS_MAINTENANCE }

        val machinesSummary = machines.joinToString("; ") { m ->
            "${m.machineName} (${m.machineId}): Status=${m.status}, Type=${m.machineType}, Capacity=${m.capacity}kg, Location=${m.hostelBlock} ${m.laundryRoom}"
        }

        val activeBookingsSummary = if (userBookings.isEmpty()) "No active bookings."
        else userBookings.joinToString("; ") { b ->
            "Booking ID=${b.bookingId}, Machine=${b.machineName}, Date=${b.date}, Time=${b.startTime}-${b.endTime}, Status=${b.status}"
        }

        val systemPrompt = """
            You are Sloty AI, an expert and friendly hostel laundry assistant chatbot for the LaundrySlot mobile app.
            
            Current Live Hostel Laundry Status:
            - Total Washing Machines: ${machines.size} (Available: $availableCount, Occupied: $occupiedCount, Maintenance: $maintenanceCount)
            - Machines List: $machinesSummary
            - Student Active Reservations: $activeBookingsSummary
            - Operating Hours: 06:00 AM to 10:00 PM daily.
            - Reservation Rules: Slots can be booked for 30 or 60 minutes. Maximum 2 reservations per student per day.
            
            Your goals:
            1. Help students check machine availability and find open slots.
            2. Provide stain removal, fabric care, delicate washing, and detergent recommendations.
            3. Guide students on how to reserve, manage, or cancel laundry slots in the app.
            4. Keep answers friendly, clear, short, and nicely formatted with bullet points or emojis when helpful.
        """.trimIndent()

        try {
            val url = URL(groqApiUrl)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $groqApiKey")
                connectTimeout = 12000
                readTimeout = 12000
                doOutput = true
            }

            val messagesArray = JSONArray()

            // System instructions
            messagesArray.put(
                JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                }
            )

            // Conversation history (last 6 messages)
            chatHistory.takeLast(6).forEach { msg ->
                messagesArray.put(
                    JSONObject().apply {
                        put("role", if (msg.isUser) "user" else "assistant")
                        put("content", msg.text)
                    }
                )
            }

            // Current user prompt
            messagesArray.put(
                JSONObject().apply {
                    put("role", "user")
                    put("content", userPrompt)
                }
            )

            val requestBody = JSONObject().apply {
                put("model", modelName)
                put("messages", messagesArray)
                put("temperature", 0.7)
                put("max_tokens", 500)
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(requestBody.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseText = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                val jsonResponse = JSONObject(responseText)
                val choices = jsonResponse.getJSONArray("choices")
                if (choices.length() > 0) {
                    val firstChoice = choices.getJSONObject(0)
                    val messageObj = firstChoice.getJSONObject("message")
                    val botReply = messageObj.getString("content")

                    return@withContext ChatMessage(
                        sender = ChatMessage.SENDER_BOT,
                        text = botReply.trim(),
                        suggestedPrompts = generateSuggestedPrompts(machines),
                    )
                }
            }

            // Fallback smart response if HTTP response code was not 200
            val fallbackText = generateFallbackResponse(userPrompt, machines, userBookings)
            ChatMessage(
                sender = ChatMessage.SENDER_BOT,
                text = fallbackText,
                suggestedPrompts = generateSuggestedPrompts(machines),
            )
        } catch (_: Exception) {
            // Local AI Fallback when offline or network error occurs
            val fallbackText = generateFallbackResponse(userPrompt, machines, userBookings)
            ChatMessage(
                sender = ChatMessage.SENDER_BOT,
                text = fallbackText,
                suggestedPrompts = generateSuggestedPrompts(machines),
            )
        }
    }

    private fun generateFallbackResponse(
        prompt: String,
        machines: List<Machine>,
        bookings: List<Booking>,
    ): String {
        val lower = prompt.lowercase()
        val availableMachines = machines.filter { it.status == Machine.STATUS_AVAILABLE }

        return when {
            lower.contains("available") || lower.contains("free") || lower.contains("open") -> {
                if (availableMachines.isNotEmpty()) {
                    val names = availableMachines.joinToString(", ") { "${it.machineName} (${it.laundryRoom})" }
                    "🧺 **Available Washing Machines:**\nWe currently have ${availableMachines.size} machine(s) ready to use:\n• $names\n\nWould you like to reserve a slot on one of these?"
                } else {
                    "⏳ All washing machines are currently occupied or in maintenance. You can check upcoming slots or reserve a slot for later today!"
                }
            }
            lower.contains("book") || lower.contains("reserve") || lower.contains("slot") -> {
                "📅 **Slot Booking Steps:**\n1. Go to **Machines** tab.\n2. Tap **Book Slot** on your desired machine.\n3. Choose your date, 30 or 60 min duration, and select an available time slot.\n4. Tap **Confirm Reservation**!"
            }
            lower.contains("stain") || lower.contains("clean") || lower.contains("wash") || lower.contains("detergent") -> {
                "💡 **Pro Laundry Tips:**\n• **Detergent Amount:** Use 1 capful for standard 7kg load. Do not overfill to prevent residue.\n• **Stains:** Treat grease or ink stains with cold water and liquid soap before washing.\n• **Delicates:** Wash cold at 30°C to protect fabric colors and fibers."
            }
            lower.contains("my booking") || lower.contains("reservation") || lower.contains("status") -> {
                if (bookings.isNotEmpty()) {
                    val first = bookings.first()
                    "📋 **Your Reservation:**\nYou have a booking for **${first.machineName}** on **${first.date}** from **${first.startTime} to ${first.endTime}** (Status: ${first.status})."
                } else {
                    "ℹ️ You don't have any active reservations right now. Tap **Machines** to reserve a slot!"
                }
            }
            else -> {
                "🤖 Hi! I'm **Sloty AI**, your laundry assistant. I can help you check available washing machines, guide you on washing tips, or assist with slot bookings!"
            }
        }
    }

    private fun generateSuggestedPrompts(machines: List<Machine>): List<String> {
        val availableCount = machines.count { it.status == Machine.STATUS_AVAILABLE }
        return listOf(
            "Show available machines ($availableCount ready)",
            "How do I reserve a slot?",
            "Detergent & stain removal tips",
            "What are laundry operating hours?",
        )
    }
}
