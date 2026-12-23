# Jogo de zumbi (trabalho de POO)

Handoff do jogo original: o que ele é, como está organizado, como se comportava e o que já foi corrigido.

## O que é

Jogo 2D de sobrevivência visto de cima, feito para a terceira nota da disciplina de Programação Orientada a Objetos. O jogador precisa ficar vivo por 40 segundos em um mapa urbano enquanto zumbis surgem e o perseguem. Sobreviver ao tempo é vitória; perder as 3 vidas é game over.

Controles: setas movem, `A` atira (um tiro por toque), `ENTER` inicia a partida no menu.

## Stack

- Java puro, sem Maven ou Gradle. O projeto IntelliJ está configurado para JDK 22; o código também compila no JDK 21.
- [JPlay](lib/JPlay.jar), biblioteca didática sobre Swing/AWT. É a única dependência e está versionada em `lib/`.
- Projeto IntelliJ (`.idea/`, `trabalho_de_POO_Jogo.iml`). A pasta `out/` também está versionada e só muda quando alguém recompila pela IDE.
- Não há testes automatizados.

## Como rodar

No IntelliJ: abrir a pasta e executar `jogo.Main`, com o diretório de trabalho na raiz do projeto.

Pelo terminal, sempre a partir da raiz, porque o JPlay lê os assets do caminho relativo `src/recursos/`:

```bash
javac -encoding UTF-8 -cp lib/JPlay.jar -d build src/jogo/*.java
java -cp "build:lib/JPlay.jar" jogo.Main     # Linux e macOS
java -cp "build;lib/JPlay.jar" jogo.Main     # Windows
```

`build/` é saída de compilação: não versionar.

O JPlay tenta mudar a tela para 800x600. Se o monitor não aceitar, ele abre um aviso antes do jogo.

## Classes (`src/jogo/`)

| Classe | Papel |
|---|---|
| `Main` | Janela de 800x600, laço principal e troca de estados |
| `EstadoJogo` | Enum: `MENU`, `JOGANDO`, `GAME_OVER`, `VITORIA` |
| `Cenario` | Uma partida: mapa, jogador, zumbis, tempo e geração de zumbis. `atualizar()` executa um quadro e devolve o próximo estado; `mostrarFim()` escreve a mensagem final |
| `Ator` | Base de `Player` e `Enemi` (herda de `Sprite`): vida, velocidade, direção e colisão com paredes |
| `Player` | Teclado, tiro e texto de vida |
| `Enemi` | Zumbi: persegue, ataca e morre. Não conhece janela nem fim de jogo |
| `Tiro` | Projétil: movimento e teste de saída da tela |
| `ControleTiros` | Lista de tiros do jogador: criar, mover, desenhar e verificar acerto |
| `Controle` | Diz se um ator colide com um tile de parede (id 6 ou maior) |
| `Som` | Música de fundo em repetição |

Fluxo: `MENU` → `ENTER` → `JOGANDO` → `GAME_OVER` (5 s) ou `VITORIA` (3 s) → `MENU`. Cada partida cria um `Cenario` novo.

## Assets (`src/recursos/`)

- `sprites/`: folhas de personagem com 16 quadros (`0-3` baixo, `4-7` esquerda, `8-11` direita, `12-15` cima).
  - `player.png`: jogador. Derivado do `Zumbi_03.png`, sem o sangue.
  - `Zumbi 02.png`: inimigo.
  - `Zumbi_03.png` e `player_alter.png`: zumbis sem uso no momento.
  - `tiro.png`, `menu.png`: tiro e tela inicial. `Fire.png` está vazio.
- `scn/Cenario.scn`: mapa em texto. Primeiro a lista de tiles, depois a grade de ids (tiles de 32x32). Ids de 6 em diante são parede.
- `tiles/`: imagens do mapa.
- `audio/`: música (`gwyn_theme.mid`), tiro, dano e game over.
- `spritesheets/`, `cenarios/`: efeitos e fundo que o código não usa.

## Regras do jogo

- 40 s de partida, 3 vidas.
- O jogo roda a 60 quadros por segundo (`QUADROS_POR_SEGUNDO` em `Main`). As velocidades são em pixels por quadro: jogador 1, zumbi 0,3, tiro 20.
- A cada 5 s surgem 2 zumbis, até 20 por partida. Os mortos contam no limite.
- Zumbi encostado tira 1 vida, no máximo uma vez por segundo cada um.
- Um tiro mata um zumbi. Tiros atravessam paredes.
- A câmera segue o jogador. As posições são da tela, então tudo que se move no mapa precisa somar `cena.getXOffset()` e `cena.getYOffset()` a cada quadro.

## O que foi corrigido em relação ao original

| Antes | Agora |
|---|---|
| Os tiros andavam 20 px para cada zumbi já criado, nunca eram removidos, não acompanhavam a câmera e só funcionavam depois do primeiro zumbi | Andam 20 px por quadro e somem ao acertar ou sair da tela |
| Zumbis nasciam em qualquer ponto da tela, até sobre o jogador ou paredes | Nascem em piso livre, a pelo menos 200 px do jogador |
| `Enemi.atacar` desenhava o game over, criava threads e chamava `System.exit` | Só tira vida e avisa se atacou; `Cenario` e `Main` cuidam do resto |
| Zumbi morto ficava invisível, mas ainda tocava o som de dano | Zumbi morto é ignorado |
| `while(true)` no construtor de `Cenario`; o fim da partida fechava o programa | Estados em `Main`; o fim da partida volta ao menu |
| O jogador usava `Zumbi_03.png` | Usa `player.png` |
| Import sem uso de `org.jetbrains.annotations.NotNull` impedia compilar fora do IntelliJ | Import e dependência no `.iml` removidos |
| O código pedia `GAME_OVER.WAV`, mas o arquivo é `GAME_OVER.wav` (falha no Linux) | Nome corrigido |
| Sem limite de quadros: a velocidade dependia da máquina, e o texto do tempo piscava | 60 quadros por segundo e uma única troca de tela por quadro |

## Limitações conhecidas

- `Player.changeSprite` não é usado e quebraria se fosse, porque `spriteOriginal` nunca recebe valor.
