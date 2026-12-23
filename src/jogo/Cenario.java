package jogo;

import jplay.Keyboard;
import jplay.Scene;
import jplay.Sound;
import jplay.URL;
import jplay.Window;

import java.awt.*;
import java.util.Random;

public class Cenario {
    // Declaração de variáveis da classe Cenário
    private Window janela;
    private Scene cena;
    private Player player;
    private Keyboard teclado;
    private Enemi[] zumbis;  // Array de zumbis
    private Random random;
    private long tempoInicial = System.currentTimeMillis();
    private long duracao = 40 * 1000;
    private long ultimoSpawn;
    private long intervaloGeracao = 5000;
    private int maxZumbi = 20;
    private static final int DISTANCIA_MINIMA_SPAWN = 200;
    private static final int TENTATIVAS_SPAWN = 100;
    private int numZumbis = 0; // Controle do número de zumbis gerados

    // Método Construtor
    public Cenario(Window window) {
        // Instância dos objetos
        janela = window;
        random = new Random();
        cena = new Scene();
        cena.loadFromFile(URL.scenario("Cenario.scn"));
        player = new Player(640, 350);
        teclado = janela.getKeyboard();
        zumbis = new Enemi[maxZumbi];  // Array fixo para armazenar os inimigos
        ultimoSpawn = System.currentTimeMillis();

        Som.play("gwyn_theme.mid");
    }

    // Executa um quadro do jogo e devolve o estado em que o jogo ficou
    public EstadoJogo atualizar() {
        long tempoAtual = System.currentTimeMillis();
        long tempoRestante = (duracao - (tempoAtual - tempoInicial)) / 1000;

        // O jogo não limita os quadros por segundo: a velocidade depende dos dois
        // janela.update() deste método. Remover um deles muda o ritmo do jogo.
        Graphics g = janela.getGameGraphics();
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Tempo: " + tempoRestante + "s", 50, 100);
        janela.update();

        if (tempoRestante <= 0) {
            return EstadoJogo.VITORIA;
        }

        // Movimenta o jogador e verifica as teclas pressionadas
        player.controle(janela, teclado);
        player.caminho(cena);
        cena.moveScene(player);
        player.x += cena.getXOffset();
        player.y += cena.getYOffset();

        player.atirar(teclado);
        player.tiros.atualizar(janela, cena.getXOffset(), cena.getYOffset());
        player.tiros.desenhar();
        player.draw();

        // Atualiza e desenha os zumbis
        for (int i = 0; i < numZumbis; i++) {
            Enemi zumbi = zumbis[i];
            if (!zumbi.estaVivo()) {
                continue;
            }
            zumbi.caminho(cena);
            zumbi.follow(player.x, player.y);
            zumbi.x += cena.getXOffset();
            zumbi.y += cena.getYOffset();
            zumbi.draw();
            player.tiros.verificarAcerto(zumbi);
            if (zumbi.atacar(player)) {
                new Sound(URL.audio("hit.wav")).play();  // Som do ataque
            }
        }

        player.life(janela);

        // Gera novos zumbis periodicamente (a cada intervalo)
        if (tempoAtual - ultimoSpawn >= intervaloGeracao) {
            gerarZumbis();
            ultimoSpawn = tempoAtual;
        }

        if (player.vida <= 0) {
            return EstadoJogo.GAME_OVER;
        }

        janela.update();
        return EstadoJogo.JOGANDO;
    }

    // Escreve a mensagem de fim de jogo sobre o último quadro
    public void mostrarFim(EstadoJogo estado) {
        if (estado == EstadoJogo.VITORIA) {
            janela.drawText("Tempo esgotado! VITÓRIA", 400, 300, Color.RED, new Font("Arial", Font.BOLD, 20));
        } else {
            janela.drawText("GAME OVER", 400, 300, Color.WHITE, new Font("Arial", Font.BOLD, 30));
            new Sound(URL.audio("GAME_OVER.wav")).play();  // Som de game over
        }
        janela.update();
    }

    // Gera até 2 zumbis por vez, sem passar do limite total
    private void gerarZumbis() {
        for (int i = 0; i < 2 && numZumbis < maxZumbi; i++) {
            Enemi zumbi = criarZumbiEmPosicaoLivre();
            if (zumbi == null) {
                return;  // Sem lugar agora: tenta de novo no próximo ciclo
            }
            zumbis[numZumbis] = zumbi;
            numZumbis++;  // Incrementa o contador de zumbis
        }
    }

    // Sorteia posições visíveis até achar uma longe do jogador e fora das paredes
    private Enemi criarZumbiEmPosicaoLivre() {
        Enemi zumbi = new Enemi(0, 0);
        for (int i = 0; i < TENTATIVAS_SPAWN; i++) {
            zumbi.x = random.nextInt(janela.getWidth() - zumbi.width);
            zumbi.y = random.nextInt(janela.getHeight() - zumbi.height);

            double distancia = Math.hypot(zumbi.x - player.x, zumbi.y - player.y);
            if (distancia >= DISTANCIA_MINIMA_SPAWN && !zumbi.encostaEmParede(cena)) {
                return zumbi;
            }
        }
        return null;
    }
}
