# NexLive AI — Beta 0.1

Aplicativo Android nativo em Kotlin: estúdio virtual de demonstração com avatar textual, voz TTS e chat local.

## Recursos
- Interface escura com detalhes verdes.
- Avatar textual provisório.
- Voz em português pelo Android Text-to-Speech.
- Controle de velocidade da fala.
- Chat local com respostas demonstrativas.
- Tela de provedores: OpenAI, Claude, Gemini, Groq, OpenRouter, DeepSeek, Mistral, Ollama e outro compatível.
- Simulação local; não inicia nem transmite LIVE.

## Limitações desta beta
- Os campos de provedor/API são apenas uma prévia; nenhuma chamada real é feita.
- Chaves digitadas não são salvas nem enviadas.
- Avatar ainda não é uma animação anime real.
- Não há integração com chat real ou transmissão TikTok.

## Gerar APK
1. Abra a aba Actions deste repositório.
2. Execute Build NexLive AI APK com Run workflow (ou envie um commit para iniciar o build).
3. Quando terminar, abra a execução e baixe o artefato NexLiveAI-Beta-0.1-debug.
4. Extraia o artefato e instale app-debug.apk no Android.

## Requisitos locais
JDK 17, Android SDK Platform 35, Gradle 8.9 e Android Gradle Plugin 8.7.3.

## Segurança
Não publique chaves de API no GitHub nem as embuta no APK. A integração real deve usar um backend seguro ou armazenamento protegido apropriado.
