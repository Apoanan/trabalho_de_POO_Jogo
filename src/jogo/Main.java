package jogo;

import jplay.GameImage;
import jplay.Keyboard;
import jplay.URL;
import jplay.Window;

import java.awt.event.KeyEvent;


public class Main {

    private static final long DURACAO_GAME_OVER = 5000;
    private static final long DURACAO_VITORIA = 3000;

    public static void main(String[] args) {

        Window janela = new Window(800, 600);
        GameImage plano = new GameImage(URL.sprite("menu.png"));
        Keyboard teclado = janela.getKeyboard();

        EstadoJogo estado = EstadoJogo.MENU;
        Cenario cenario = null;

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
        }
    }

    // O JPlay guarda o toque até alguém consultar a tecla. Sem isto, um ENTER ou A
    // apertado em outra tela só faria efeito depois da troca de estado.
    private static void descartarTeclas(Keyboard teclado) {
        teclado.keyDown(Keyboard.ENTER_KEY);
        teclado.keyDown(KeyEvent.VK_A);
    }
}
