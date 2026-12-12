package com.nexlive.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var chat: LinearLayout
    private lateinit var status: TextView
    private lateinit var voiceRate: SeekBar
    private lateinit var providerSpinner: Spinner
    private lateinit var apiKey: EditText
    private lateinit var modelInput: EditText
    private lateinit var messageInput: EditText
    private var speakingReady = false
    private var demoRunning = false

    private val bg = Color.rgb(9, 15, 19)
    private val surface = Color.rgb(18, 28, 34)
    private val surface2 = Color.rgb(24, 38, 44)
    private val green = Color.rgb(74, 222, 150)
    private val mint = Color.rgb(151, 245, 207)
    private val white = Color.rgb(241, 247, 245)
    private val muted = Color.rgb(159, 179, 179)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        tts = TextToSpeech(this, this)
        buildUi()
        addMessage("NexLive", "Opa! Sou seu apresentador virtual. Este é o estúdio beta!", true)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(18), dp(20), dp(14))
        }
        header.addView(TextView(this).apply {
            text = "NEXLIVE"
            textSize = 27f
            letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(green)
            gravity = Gravity.CENTER
        })
        header.addView(TextView(this).apply {
            text = "AI  •  ESTÚDIO VIRTUAL  •  BETA 0.1"
            textSize = 11f
            letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(3), 0, 0)
        })
        root.addView(header)

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(12))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(20))
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val avatarCard = card()
        avatarCard.orientation = LinearLayout.VERTICAL
        avatarCard.gravity = Gravity.CENTER
        avatarCard.setPadding(dp(16), dp(20), dp(16), dp(20))
        avatarCard.addView(TextView(this).apply {
            text = "✦   ( •̀ᴗ•́ )و   ✦"
            textSize = 27f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setTextColor(white)
        })
        avatarCard.addView(TextView(this).apply {
            text = "NEX  /  APRESENTADOR VIRTUAL"
            textSize = 10f
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            setTextColor(mint)
            setPadding(0, dp(8), 0, 0)
        })
        content.addView(avatarCard, matchWrap())

        status = TextView(this).apply {
            text = "●  Pronto para simular"
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(green)
            setPadding(dp(3), dp(16), dp(3), dp(9))
        }
        content.addView(status)

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(actionButton("INICIAR TESTE", true) {
            demoRunning = !demoRunning
            status.text = if (demoRunning) "●  Simulação ativa — sem transmissão" else "●  Simulação pausada"
            (it as Button).text = if (demoRunning) "PAUSAR TESTE" else "INICIAR TESTE"
            if (demoRunning) addMessage("NexLive", "A simulação começou! Pode conversar comigo.", true)
        }, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(6) })
        actions.addView(actionButton("FALAR", false) {
            speak("Olá! Eu sou o NexLive AI. Bem-vindos ao nosso estúdio beta!")
        }, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) })
        content.addView(actions)

        section(content, "PROVEDOR DE IA", "Escolha o serviço e conecte sua própria chave")
        val aiCard = card()
        aiCard.orientation = LinearLayout.VERTICAL
        aiCard.setPadding(dp(14), dp(12), dp(14), dp(14))

        providerSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Escolha um provedor", "OpenAI", "Claude (Anthropic)", "Google Gemini", "Groq", "OpenRouter", "DeepSeek", "Mistral"))
        }
        aiCard.addView(fieldLabel("PROVEDOR"))
        aiCard.addView(providerSpinner, matchWrap())

        aiCard.addView(fieldLabel("CHAVE DE API"))
        apiKey = edit("Cole sua chave de API", true)
        aiCard.addView(apiKey, matchWrap())

        aiCard.addView(fieldLabel("MODELO (OPCIONAL)"))
        modelInput = edit("Vazio = usar modelo padrão", false)
        aiCard.addView(modelInput, matchWrap())

        aiCard.addView(actionButton("TESTAR CONEXÃO COM A IA", true) {
            val selected = providerSpinner.selectedItem.toString()
            val key = apiKey.text.toString().trim()
            if (selected == "Escolha um provedor") toast("Escolha um provedor primeiro.")
            else if (key.isBlank()) toast("Informe sua chave de API.")
            else requestAi("Responda apenas: conexão funcionando!", true)
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(12) })

        aiCard.addView(TextView(this).apply {
            text = "Conexão direta com a API oficial. A chave fica somente na memória enquanto o app estiver aberto; não a publique nem compartilhe."
            textSize = 11f
            setTextColor(muted)
            setLineSpacing(dp(2).toFloat(), 1f)
            setPadding(0, dp(10), 0, 0)
        })
        content.addView(aiCard, matchWrap())

        section(content, "VOZ DO APRESENTADOR", "Ajuste a velocidade da fala")
        val voiceCard = card()
        voiceCard.orientation = LinearLayout.VERTICAL
        voiceCard.setPadding(dp(14), dp(12), dp(14), dp(12))
        voiceCard.addView(TextView(this).apply {
            text = "Velocidade da voz"
            textSize = 13f
            setTextColor(white)
        })
        voiceRate = SeekBar(this).apply { max = 150; progress = 50 }
        voiceCard.addView(voiceRate, matchWrap())
        content.addView(voiceCard, matchWrap())

        section(content, "CHAT COM IA", "As mensagens serão respondidas pelo provedor selecionado")
        val chatCard = card()
        chatCard.orientation = LinearLayout.VERTICAL
        chatCard.setPadding(dp(12), dp(8), dp(12), dp(12))
        chat = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        chatCard.addView(chat, matchWrap())
        content.addView(chatCard, matchWrap())

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        messageInput = edit("Escreva um comentário...", false)
        messageInput.imeOptions = EditorInfo.IME_ACTION_SEND
        composer.addView(messageInput, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(8) })
        composer.addView(actionButton("ENVIAR", true) { sendMessage() }, LinearLayout.LayoutParams(dp(96), dp(52)))
        messageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) { sendMessage(); true } else false
        }
        content.addView(composer)

        content.addView(TextView(this).apply {
            text = "CHAT COM IA • NÃO INICIA NEM TRANSMITE LIVE NO TIKTOK"
            setTextColor(muted)
            textSize = 10f
            letterSpacing = 0.03f
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(14), dp(4), dp(4))
        })
        setContentView(root)
    }

    private fun section(parent: LinearLayout, title: String, subtitle: String) {
        parent.addView(TextView(this).apply {
            text = title
            textSize = 15f
            letterSpacing = 0.06f
            typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
            setTextColor(green)
            setPadding(dp(2), dp(20), dp(2), dp(3))
        })
        parent.addView(TextView(this).apply {
            text = subtitle
            textSize = 11f
            setTextColor(muted)
            setPadding(dp(2), 0, dp(2), dp(9))
        })
    }

    private fun fieldLabel(value: String) = TextView(this).apply {
        text = value
        textSize = 10f
        letterSpacing = 0.08f
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        setTextColor(mint)
        setPadding(dp(2), dp(10), 0, dp(4))
    }

    private fun edit(hintText: String, password: Boolean): EditText = EditText(this).apply {
        hint = hintText
        setHintTextColor(muted)
        setTextColor(white)
        textSize = 14f
        setSingleLine(true)
        minHeight = dp(48)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), dp(8), dp(12), dp(8))
        background = rounded(surface2, 10)
        if (password) inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
    }

    private fun card() = LinearLayout(this).apply {
        setBackground(rounded(surface, 16, Color.rgb(35, 54, 60)))
        elevation = dp(2).toFloat()
    }

    private fun actionButton(label: String, primary: Boolean, action: (View) -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        letterSpacing = 0.04f
        typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
        isAllCaps = false
        setTextColor(if (primary) Color.rgb(7, 28, 21) else white)
        background = rounded(if (primary) green else surface2, 12,
            if (primary) green else Color.rgb(59, 88, 91))
        stateListAnimator = null
        setPadding(dp(10), 0, dp(10), 0)
        setOnClickListener(action)
    }

    private fun rounded(color: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroke != null) setStroke(dp(1), stroke)
    }

    private fun addMessage(who: String, message: String, bot: Boolean) {
        chat.addView(TextView(this).apply {
            text = "$who\n$message"
            textSize = 13f
            setTextColor(if (bot) mint else white)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(10), dp(9), dp(10), dp(9))
            background = rounded(if (bot) surface2 else Color.rgb(29, 52, 48), 10)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(5); bottomMargin = dp(5) })
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()
        if (message.isNotEmpty()) {
            addMessage("Você", message, false)
            messageInput.setText("")
            val selected = providerSpinner.selectedItem.toString()
            if (selected == "Escolha um provedor") {
                val reply = offlineReply(message)
                addMessage("NexLive", reply, true)
                speak(reply)
            } else if (apiKey.text.isBlank()) {
                addMessage("NexLive", "Informe a chave de API para eu responder usando $selected.", true)
            } else {
                requestAi(message, false)
            }
        }
    }

    private fun requestAi(prompt: String, isTest: Boolean) {
        val provider = providerSpinner.selectedItem.toString()
        val key = apiKey.text.toString().trim()
        val model = modelInput.text.toString().trim()
        status.text = "●  Conectando com $provider..."
        Thread {
            try {
                val answer = AiClient.ask(provider, key, model, prompt)
                runOnUiThread {
                    status.text = "●  IA conectada: $provider"
                    addMessage("NexLive • $provider", answer, true)
                    if (!isTest) speak(answer)
                    else toast("Conexão funcionando! A IA respondeu no chat.")
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "●  Falha na conexão"
                    val reason = e.message ?: "Erro desconhecido"
                    addMessage("NexLive • erro", reason, true)
                    toast(reason.take(180))
                }
            }
        }.start()
    }

    private fun offlineReply(message: String): String {
        val m = message.lowercase(Locale.ROOT)
        return when {
            "oi" in m || "olá" in m || "ola" in m -> "Opa! Tudo certo? Bem-vindo ao estúdio!"
            "nome" in m -> "Eu sou o NexLive, seu apresentador virtual!"
            "jogo" in m || "game" in m -> "Boa! Qual jogo você curte acompanhar?"
            "tchau" in m -> "Valeu por colar! Até a próxima!"
            else -> "Boa pergunta! Ainda estou aprendendo. Manda mais uma!"
        }
    }

    private fun speak(text: String) {
        if (!speakingReady) return
        tts.setSpeechRate((0.75f + voiceRate.progress / 100f).coerceIn(0.5f, 2f))
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nexlive")
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("pt", "BR"))
            speakingReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
