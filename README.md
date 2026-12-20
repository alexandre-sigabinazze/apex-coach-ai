# ApexCoach AI — Aplicativo Android de Treino, Nutrição, Vôlei e Coach IA

Aplicativo Android nativo em **Kotlin + Jetpack Compose** com identidade visual em **branco, roxo, laranja e cinza**.

## Funcionalidades Implementadas

1. **Dieta com IA por Foto** (`DietScreen` + botão flutuante laranja em todas as abas):
   - Botão rápido para fotografar a refeição e lançar calorias, proteínas, carboidratos e gorduras automaticamente via **Gemini Vision (`gemini-2.5-flash`)**.
   - Metas calculadas automaticamente com **Katch-McArdle / Mifflin-St Jeor** e diretrizes **ISSN**.

2. **Treino de Hipertrofia + Análise de Movimento em Vídeo** (`HypertrophyScreen` + `MovementAnalysisScreen`):
   - Definição de objetivo (*Hipertrofia Limpa, Recomposição, Cutting, Performance no Vôlei*) e divisão (*Upper/Lower, PPL, Full Body, ABC*).
   - Registro de séries, cargas, repetições e RIR com sugestão automática de sobrecarga progressiva.
   - Botão **Gravar Vídeo** em cada exercício para filmar a execução (ou enviar da galeria) e receber nota técnica (0–100), pontos positivos e correções biomecânicas via extração de quadros + Gemini multimodal.

3. **Treinos Específicos — Vôlei e Abdômen** (`SpecificTrainingScreen`):
   - **Vôlei — Impulsão Vertical:** complexo PAP, pliometria reativa (*Depth Jump*, *Pogo Jumps*) e *Approach Jump*.
   - **Vôlei — Força de Ataque:** potência rotacional (*Medicine Ball*, *Landmine Punch*) e blindagem de manguito rotador.
   - **Abdômen e Core:** 4 padrões funcionais (flexão de tronco, anti-extensão, anti-rotação e anti-flexão lateral).

4. **Acompanhamento com Coach IA + Health Connect** (`CoachDashboardScreen` + `MeasurementsAndSettingsDialogs`):
   - Integração via **Android Health Connect** centralizando **Samsung Health**, **Fitbit** e **Xiaomi (Mi Fitness)** (passos, calorias ativas, FC média, sono e sessões de vôlei).
   - Registro completo de **Balança de Bioimpedância**, **Adipômetro** (cálculo automático **Jackson-Pollock 3 dobras + Siri**), **Fita Métrica** e **Foto Diária de Evolução**.
   - Coach IA que cruza todos esses indicadores e gera ajustes diários de dieta, hipertrofia, vôlei e recuperação.

5. **Cadastro de Academias e Aparelhos** (`GymsScreen` + `EquipmentCatalog`):
   - Cadastre múltiplas academias marcando os aparelhos existentes por categoria.
   - Ao trocar a academia ativa, os treinos de hipertrofia, vôlei e abdômen substituem automaticamente exercícios que dependem de máquinas ausentes por equivalentes biomecânicos.

---

## Como Abrir e Compilar no Android Studio

1. Instale o **Android Studio** (versão Ladybug / 2024.2+ com JDK 17 e Android SDK 35).
2. Abra a pasta `C:\automacoes\android-apps\apex-coach-ai` no Android Studio e aguarde o *Gradle Sync*.
3. Conecte seu celular Android (Android 9+ / API 28+) com depuração USB ativada ou crie um emulador.
4. Clique em **Run (`app`)**.

## Configuração da IA (Gemini API) e Wearables

- **Gemini API Key:** toque no ícone de engrenagem (Configurações) no topo da aba **Coach IA** e cole sua chave da Gemini API (ou defina `GEMINI_API_KEY=...` no `local.properties`). Sem a chave, o app funciona em modo demonstração local.
- **Samsung Health / Fitbit / Xiaomi:** instale/ative o **Health Connect** no Android e habilite a sincronização nas configurações de cada app (*Samsung Health*, *Fitbit* e *Mi Fitness*). Depois toque em **Conectar / Sincronizar** na aba **Coach IA**.
