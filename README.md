<p align="center">
  <img src="imagens/banner_competicao_900x400.png" alt="Kaelo — O tempo oportuno para o seu próximo elo" width="720">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-B125EA?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=android&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Room_Database-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room SQLite">
</p>

## Sobre o Kaelo

Todo mundo já abandonou um hábito depois de falhar alguns dias. A maioria dos apps de hábitos pune esse momento: zera a sequência e mostra o fracasso. Pesquisas sobre formação de hábitos (Lally et al., University College London, 2010) indicam que perder um dia não prejudica de forma relevante a formação de um hábito. O que derruba as pessoas é desistir depois da falha.

O **Kaelo** foi feito para esse momento. O nome junta **Kairós** (o tempo oportuno) e **Elo** (a corrente da constância diária). Em vez de cobrar os dias perdidos, o Kaelo propõe uma **retomada**: uma versão menor do hábito para voltar hoje, sem culpa.

## Download

[**Baixar o Kaelo 2.0 (APK)**](https://github.com/JPedrogrc/Kaelo/releases/latest/download/kaelo-v2.0.apk) · [todas as versões](https://github.com/JPedrogrc/Kaelo/releases)

1. Baixe o arquivo `.apk` no celular Android e abra.
2. Se o Android pedir, permita instalar de fontes desconhecidas.
3. Quem tem a v1.0.0 instalada precisa desinstalá-la antes, porque a v2.0 usa uma nova assinatura.

## Funcionalidades

- **Retomada:** quando um hábito fica parado de 3 a 14 dias, o Kaelo sugere uma meta menor (metade do tempo, no mínimo 5 minutos) e um plano curto: hoje, os próximos 3 dias e a volta à meta normal. Concluir a retomada fecha o elo de novo, com uma animação de comemoração.
- **Elos recuperados:** métrica própria do Kaelo que conta quantas vezes você voltou a um hábito depois de uma pausa. O app mede a volta, não a perfeição.
- **Sequência:** dias seguidos em que você fechou pelo menos um elo. Dias sem nenhum hábito programado não quebram a sequência. A tela mostra calendário mensal, próximo marco e a sugestão de retomada.
- **Hoje:** faixa de datas, lista de hábitos programados para o dia e conclusão com um toque. Dias passados ficam somente leitura.
- **Hábitos:** cada hábito mostra os últimos 7 dias, a sequência e a taxa de conclusão em 30 dias. O detalhe traz score, sequência atual e melhor, e um calendário mensal.
- **Progresso:** resumo do dia, gráfico da semana comparado com a semana anterior, conclusão por dia da semana e desempenho por hábito.
- **Conquistas:** insígnias mensais baseadas em constância.
- **Perfil e configurações:** nome e foto, tema claro/escuro/sistema, lembretes por hábito com a meta em minutos, exportação dos dados em CSV e opção de apagar tudo.
- **Privacidade:** 100% offline. Sem conta, sem nuvem, sem anúncios. Os dados ficam no aparelho.

## Tecnologias e arquitetura

- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose + Material Design 3, com paleta própria (VerdeKairos, VerdeFolha, AmareloAurora)
- **Arquitetura:** MVVM + fluxo de dados unidirecional; regras de negócio isoladas em `domain/` e cobertas por testes unitários
- **Injeção de dependência:** Dagger Hilt
- **Banco de dados:** Room (SQLite) com migrações versionadas
- **Assincronismo:** Kotlin Coroutines e StateFlow
- **Navegação:** Navigation Compose com rotas tipadas
- **Preferências:** DataStore
- **Notificações:** AlarmManager com reagendamento após reinicialização
- **Gráficos:** Canvas nativo do Compose

## Como compilar

Requer JDK 21 e Android SDK (plataforma 37).

```bash
./gradlew testDebugUnitTest assembleDebug
```

A versão de debug cria hábitos de demonstração na primeira abertura. Em qualquer versão, também é possível carregá-los em **Perfil → Configurações → Carregar dados de demonstração**.

## Equipe

- **Carlos Felipe Souza Carvalho** — Desenvolvedor
- **João Pedro Garcia** — Desenvolvedor
- **Sávio José Mouzinho Monteiro** — Desenvolvedor
- **Bianka Rocha da Silva** — Documentação
