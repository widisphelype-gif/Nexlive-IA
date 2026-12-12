package com.nexlive.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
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
    private var speakingReady = false
    private var demoRunning = false
    private val green = Color.rgb(80, 220, 140)
    private val bg = Color.rgb(12, 17, 20)
    private val panel = Color.rgb(24, 33, 37)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        addMessage("NexLive", "Opa! Sou seu apresentador virtual. Este é o estúdio beta!", true)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 20, 18, 16); setBackgroundColor(bg) }
        root.addView(TextView(this).apply { text = "NEXLIVE AI"; textSize = 25f; setTextColor(green); gravity = Gravity.CENTER }, lp(-1, -2))
        root.addView(TextView(this).apply { text = "BETA 0.1 • ESTÚDIO VIRTUAL"; textSize = 11f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER }, lp(-1, -2))
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        content.addView(TextView(this).apply { text = "✦  ( •̀ᴗ•́ )و  ✦\nNEX — APRESENTADOR"; textSize = 23f; gravity = Gravity.CENTER; setTextColor(white); setBackgroundColor(panel); setPadding(12, 22, 12, 22) }, lp(-1, 118))
        status = TextView(this).apply { text = "● Pronto para simular"; setTextColor(green); textSize = 13f; setPadding(4, 12, 4, 8) }
        content.addView(status)
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(makeButton("INICIAR TESTE") {
            demoRunning = !demoRunning
            status.text = if (demoRunning) "● Simulação ativa — sem transmissão" else "● Simulação pausada"
            (it as Button).text = if (demoRunning) "PAUSAR TESTE" else "INICIAR TESTE"
            if (demoRunning) addMessage("NexLive", "A simulação começou! Pode conversar comigo.", true)
        }, weightLp())
        buttons.addView(makeButton("FALAR") { speak("Olá! Eu sou o NexLive AI. Bem-vindos ao nosso estúdio beta!") }, weightLp())
        content.addView(buttons)
        section(content, "CÉREBRO / PROVEDOR DE IA")
        providerSpinner = Spinner(this)
        val providers = listOf("Escolha um provedor", "OpenAI", "Claude (Anthropic)", "Google Gemini", "Groq", "OpenRouter", "DeepSeek", "Mistral", "Ollama (local)", "Outro compatível")
        providerSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, providers)
        content.addView(providerSpinner, lp(-1, 48))
        apiKey = edit("Chave de API (não é salva nesta beta)")
        content.addView(apiKey, lp(-1, 52))
        val model = edit("Modelo (opcional)")
        content.addView(model, lp(-1, 52))
        content.addView(makeButton("TESTAR CONFIGURAÇÃO") {
            val selected = providerSpinner.selectedItem.toString()
            when {
                selected == "Escolha um provedor" -> toast("Escolha um provedor primeiro.")
                selected != "Ollama (local)" && apiKey.text.isBlank() -> toast("Informe a chave de API.")
                else -> toast("Prévia de configuração: a conexão real será adicionada em outra versão.")
            }
        }, lp(-1, 48))
        content.addView(TextView(this).apply { text = "Esta tela é demonstrativa: não chama provedores. A chave digitada não é salva nem enviada."; setTextColor(Color.LTGRAY); textSize = 11f; setPadding(4, 5, 4, 12) })
        section(content, "VOZ DO APRESENTADOR")
        content.addView(TextView(this).apply { text = "Velocidade da voz"; setTextColor(white); textSize = 13f })
        voiceRate = SeekBar(this).apply { max = 150; progress = 50 }
        content.addView(voiceRate, lp(-1, -2))
        section(content, "CHAT DE DEMONSTRAÇÃO")
        chat = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(10, 10, 10, 10) }
        content.addView(LinearLayout(this).apply { setBackgroundColor(panel); addView(chat) }, lp(-1, -2))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val input = edit("Escreva um comentário...")
        row.addView(input, LinearLayout.LayoutParams(0, dp(52), 1f))
        row.addView(makeButton("ENVIAR") {
            val message = input.text.toString().trim()
            if (message.isNotEmpty()) { addMessage("Você", message, false); input.setText(""); val reply = offlineReply(message); addMessage("NexLive", reply, true); speak(reply) }
        }, lp(dp(92), dp(52)))
        content.addView(row)
        content.addView(TextView(this).apply { text = "Estúdio local de teste. Não inicia nem transmite LIVE no TikTok."; setTextColor(Color.GRAY); textSize = 10f; gravity = Gravity.CENTER; setPadding(0, 12, 0, 4) })
        setContentView(root)
    }
    private fun section(parent: LinearLayout, label: String) { parent.addView(TextView(this).apply { text = label; setTextColor(green); textSize = 14f; setPadding(0, 14, 0, 7) }) }
    private fun edit(hintText: String) = EditText(this).apply { hint = hintText; setHintTextColor(Color.GRAY); setTextColor(white); textSize = 13f; setSingleLine(true) }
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
    private fun addMessage(who: String, message: String, bot: Boolean) { chat.addView(TextView(this).apply { text = "$who: $message"; textSize = 14f; setTextColor(if (bot) green else white); setPadding(4, 7, 4, 7) }) }
    private fun speak(text: String) { if (!speakingReady) return; tts.setSpeechRate((0.75f + voiceRate.progress / 100f).coerceIn(0.5f, 2f)); tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nexlive") }
    override fun onInit(code: Int) { if (code == TextToSpeech.SUCCESS) { val result = tts.setLanguage(Locale("pt", "BR")); speakingReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED } }
    override fun onDestroy() { if (::tts.isInitialized) { tts.stop(); tts.shutdown() }; super.onDestroy() }
    private fun makeButton(label: String, action: (View) -> Unit) = Button(this).apply { text = label; textSize = 10f; setTextColor(Color.BLACK); setBackgroundColor(green); setOnClickListener(action) }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun lp(w: Int, h: Int) = LinearLayout.LayoutParams(w, h)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun weightLp() = LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(6) }
}
