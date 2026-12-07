<img width="610" height="1356" alt="6" src="https://github.com/user-attachments/assets/b189e4be-d0fc-41a0-ac3a-144034302859" />
<img width="610" height="1356" alt="5" src="https://github.com/user-attachments/assets/1abe1840-3d2c-4665-beb9-e8810c1df081" />
<img width="610" height="1356" alt="4" src="https://github.com/user-attachments/assets/9b2e6431-3a9d-4f8b-a998-5e5321d8c4b3" />
<img width="610" height="1356" alt="3" src="https://github.com/user-attachments/assets/10ded218-6942-4d45-ae8e-7b581c63a8a9" />
<img width="610" height="1356" alt="2" src="https://github.com/user-attachments/assets/7c10f6ce-c482-4b60-9937-671f81d27be5" />
<img width="610" height="1356" alt="WhatsApp Image 2026-12-06 at 22 48 54" src="https://github.com/user-attachments/assets/e31b87b5-a725-48db-9bd0-a9f2aeaa32ea" />
# Em dia

Aplicativo Android para organizar pendências por contexto, com **limite diário de vagas ativas** em cada um. Feito em **Kotlin + Jetpack Compose**, arquitetura **MVVM** e **Firebase** (Authentication + Cloud Firestore).

> "Tudo em dia, um passo de cada vez."

## Telas

| Tela | Descrição |
|---|---|
| **Boas-vindas / Login** | E-mail e senha, com mostrar/ocultar senha e mensagens de erro. |
| **Crie sua conta** | Cadastro com confirmação de senha (mínimo de 6 caracteres). |
| **Visão geral** | Resumo da semana (em aberto, concluídas na semana, taxa de resolução), carga por contexto e prazos em destaque. |
| **Pendências** | Lista ordenada por prazo, com filtros de status e prioridade. Toque em um cartão para editar. |
| **Nova pendência / Editar** | Título, contexto, prioridade, prazo (com máscara e seletor de data/hora) e status. Validação com banner e erros por campo. |
| **Capacidade diária** | Ajuste do limite de vagas por contexto e logout. |

## Regras de negócio

- Pendências **pendentes** e **em andamento** ocupam vaga no contexto; **concluídas** liberam espaço.
- Não é possível salvar uma pendência ativa em um contexto que já atingiu o limite (o formulário mostra "N de L vagas ocupadas").
- Limites padrão: Estudos/Trabalho = 3, Casa/Pessoal = 4, Urgências = 2 (ajustáveis de 1 a 10).
- **Taxa de resolução** = concluídas nos últimos 7 dias ÷ (em aberto + concluídas nos últimos 7 dias).
- Selo de prazo: **Ontem** (vermelho), **Hoje** e **Amanhã** (âmbar), demais datas como "20 mai" (verde).
- Validação do prazo: data real e hora entre 00:00 e 23:59.

## Arquitetura (MVVM)

```
app/src/main/java/com/emdia/app
├── EmDiaApp.kt / AppContainer.kt   # Application + injeção de dependência manual
├── MainActivity.kt
├── data
│   ├── model/Modelos.kt            # Pendencia, Limites, enums (Contexto, Prioridade, Status)
│   └── repository/                 # Interfaces + implementações Firebase
│       ├── AuthRepository.kt       # FirebaseAuth
│       ├── PendenciaRepository.kt  # Firestore: users/{uid}/pendencias
│       ├── LimitesRepository.kt    # Firestore: users/{uid}/config/limites
│       └── Comuns.kt               # chamadaSegura, mensagens de erro em PT-BR
└── ui
    ├── theme/                      # Cores e tipografia (Material 3)
    ├── components/                 # Componentes reutilizáveis (campos, selos, chips, progresso…)
    ├── util/Datas.kt               # Formatação e interpretação de datas
    ├── viewmodel/                  # Um ViewModel por tela + fábrica (AppViewModelProvider)
    ├── screens/                    # Telas Compose (sem lógica de negócio)
    └── navigation/AppNavHost.kt    # Navigation Compose + barra inferior
```

Fluxo de dados: **Firestore → Repository (Flow) → ViewModel (StateFlow de UiState) → Composable**. As telas só enviam eventos ao ViewModel. A sessão é observada por um `AuthStateListener`; login e logout apenas mudam o estado e a navegação reage.

## Estrutura no Firestore

```
users/{uid}
 ├── pendencias/{id}
 │     titulo: string
 │     contexto: "ESTUDOS_TRABALHO" | "CASA_PESSOAL" | "URGENCIAS"
 │     prioridade: "ALTA" | "MEDIA" | "BAIXA"
 │     status: "PENDENTE" | "EM_ANDAMENTO" | "CONCLUIDA"
 │     prazo: number (epoch ms)
 │     criadoEm: number (epoch ms)
 │     concluidaEm: number | null (epoch ms)
 └── config/limites
       ESTUDOS_TRABALHO: number
       CASA_PESSOAL: number
       URGENCIAS: number
```

## Como executar

**Requisitos:** Android Studio (Ladybug ou mais recente), JDK 17, um aparelho/emulador com Android 8.0+ (API 26).

1. **Crie um projeto no [Firebase Console](https://console.firebase.google.com/).**
2. Adicione um app **Android** com o pacote `com.emdia.app`.
3. Baixe o `google-services.json` e salve em `app/google-services.json` (apague o `google-services.json.EXEMPLO`).
4. No Firebase, ative:
   - **Authentication → Método de login → E-mail/senha**
   - **Firestore Database** (crie o banco em modo produção)
5. Publique as regras de segurança do arquivo [`firestore.rules`](firestore.rules) (aba *Regras* do Firestore, ou `firebase deploy --only firestore:rules`).
6. Abra a pasta no Android Studio, aguarde o *Gradle Sync* e execute o app (`Run ▶`).

> O repositório não inclui o `gradlew`/`gradle-wrapper.jar`. O Android Studio usa a versão definida em `gradle/wrapper/gradle-wrapper.properties` (Gradle 8.9) e gera o wrapper na primeira sincronização. Se preferir pela linha de comando, rode `gradle wrapper` uma vez.

## Tecnologias

- Kotlin 2.0, Jetpack Compose (BOM 2024.12), Material 3
- Navigation Compose, Lifecycle ViewModel + StateFlow
- Firebase Authentication e Cloud Firestore (BOM 33.7)
- Coroutines + Flow

## Observações

- **Offline:** o Firestore mantém cache local. Escritas feitas offline entram na fila e sincronizam depois; o app espera até 4 s pela confirmação do servidor e então segue normalmente.
- **Limite de vagas:** a checagem é feita no cliente, com base nos dados em tempo real. Para garantir a regra também no servidor (ex.: vários dispositivos ao mesmo tempo), seria necessário usar uma Cloud Function.
- **Fonte:** o app usa a fonte padrão do sistema. Para usar a Inter do design, adicione-a em `res/font` e troque `FontFamily.SansSerif` em `ui/theme/Tema.kt`.
- **Ícone do app:** é um placeholder simples (check sobre fundo verde).

## Licença

Defina a licença do seu projeto.
