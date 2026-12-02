# Kaelo — Roteiro de apresentação (UPDATE ADS 2026)

Tempo alvo: **3 minutos**. Uma pessoa fala, outra segura o celular espelhado na tela.

## Antes de subir no palco

1. Instale o APK de release (`kaelo-v2.0.apk`).
2. Abra **Perfil → engrenagem → Carregar dados de demonstração** e confirme.
3. Confira: o botão de chama em Hoje tem a bolinha vermelha; o hábito "Ler 20 páginas" está parado há 4 dias.
4. Deixe o celular em modo não perturbe, brilho alto e na tela **Hoje**.

> Os dados de demonstração são recriados com a data do dia em que forem carregados. Carregue-os no próprio dia.

## Roteiro

**1. O problema (30 s)**
> "Levanta a mão quem já abandonou um hábito depois de falhar alguns dias. Os apps de hábito tratam esse momento como fracasso: zeram a sequência e mostram o vermelho. Só que uma pesquisa da University College London mostrou que perder um dia não atrapalha de forma relevante a formação de um hábito. O que derruba a gente é desistir depois da falha."

**2. A ideia (20 s)**
> "O Kaelo foi feito para esse momento. Em vez de cobrar os dias perdidos, ele propõe uma retomada: uma versão menor do hábito para voltar hoje."

**3. Demonstração ao vivo (90 s)**
1. Em **Hoje**, toque no botão da chama (com a bolinha). → "O Kaelo percebeu que eu parei de ler há 4 dias."
2. Na tela de Sequência, mostre o card **Vamos retomar?** → "Ele não manda compensar. Sugere 10 minutos em vez de 20."
3. Toque em **Começar retomada** e mostre o plano em 3 passos.
4. Toque em **Fiz meus 10 minutos hoje** → animação **"Você voltou. Isso é o que importa."**
5. Volte e mostre o card **Elos recuperados**. → "Nenhum app mede isso. O Kaelo mede a volta, não a perfeição."
6. Se sobrar tempo: Progresso (gráfico da semana) e Hábitos (últimos 7 dias).

**4. Fechamento (30 s)**
> "100% offline, sem conta e sem anúncios: seus dados ficam no seu celular. Kotlin, Jetpack Compose, Room e regras de negócio testadas. Kaelo: o tempo oportuno para o seu próximo elo."

Se a equipe tiver colegas usando o app desde hoje, cite o número e um depoimento antes do fechamento.

## Perguntas prováveis

- **"Isso não é igual ao Duolingo?"** O Duolingo protege a sequência com itens. O Kaelo muda o hábito: reduz a meta para facilitar a volta e conta essa volta como conquista (elos recuperados).
- **"Usa IA?"** Não. As regras são determinísticas e explicáveis: pausa de 3 a 14 dias, meta pela metade, mínimo de 5 minutos.
- **"E se eu marcar dias passados?"** Não é possível. Só o dia de hoje pode ser marcado, para o histórico ser honesto.
- **"Onde ficam os dados?"** No aparelho (Room/SQLite). Dá para exportar em CSV ou apagar tudo em Configurações.
