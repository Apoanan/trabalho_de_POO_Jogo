package jogo;

import jplay.GameImage;
import jplay.Keyboard;
import jplay.URL;
import jplay.Window;

import java.awt.event.KeyEvent;
import java.util.concurrent.locks.LockSupport;


public class Main {

    // As velocidades dos personagens e dos tiros são em pixels por quadro, então
    // este limite define o ritmo do jogo e o mantém igual em qualquer máquina.
    private static final int QUADROS_POR_SEGUNDO = 60;
    private static final long DURACAO_QUADRO = 1_000_000_000L / QUADROS_POR_SEGUNDO;

    private static final long DURACAO_GAME_OVER = 5000;
    private static final long DURACAO_VITORIA = 3000;

    public static void main(String[] args) {

        Window janela = new Window(800, 600);
        GameImage plano = new GameImage(URL.sprite("menu.png"));
        Keyboard teclado = janela.getKeyboard();

        EstadoJogo estado = EstadoJogo.MENU;
        Cenario cenario = null;
        long proximoQuadro = System.nanoTime();

        while(true) {
            switch (estado) {
                case MENU:
                    plano.draw();
                    janela.update();

                    if(teclado.keyDown(Keyboard.ENTER_KEY)){
                        descartarTeclas(teclado);
                        cenario = new Cenario(janela);
                        estado = EstadoJogo.JOGANDO;
                    }
                    break;

                case JOGANDO:
                    estado = cenario.atualizar();
                    break;

                case GAME_OVER:
                case VITORIA:
                    cenario.mostrarFim(estado);
                    janela.delay(estado == EstadoJogo.VITORIA ? DURACAO_VITORIA : DURACAO_GAME_OVER);

                    Som.stop();
                    descartarTeclas(teclado);
                    estado = EstadoJogo.MENU;
                    break;
            }

            proximoQuadro = esperarQuadro(proximoQuadro);
        }
    }

    // Dorme até a hora do próximo quadro e devolve a hora do quadro seguinte
    private static long esperarQuadro(long proximoQuadro) {
        long agora = System.nanoTime();
        if (agora > proximoQuadro + DURACAO_QUADRO) {
            return agora + DURACAO_QUADRO;  // Atrasou: recomeça a contagem sem acelerar para compensar
        }
        LockSupport.parkNanos(proximoQuadro - agora);
        return proximoQuadro + DURACAO_QUADRO;
    }

    // O JPlay guarda o toque até alguém consultar a tecla. Sem isto, um ENTER ou A
    // apertado em outra tela só faria efeito depois da troca de estado.
    private static void descartarTeclas(Keyboard teclado) {
        teclado.keyDown(Keyboard.ENTER_KEY);
        teclado.keyDown(KeyEvent.VK_A);
    }
}
