package jogo;

import jplay.Sound;
import jplay.URL;
import jplay.Window;

import java.util.LinkedList;
import java.util.List;

public class ControleTiros {
    private final List<Tiro> tiros = new LinkedList<>();

    public void adicionarTiro(double x, double y, int caminho) {
        tiros.add(new Tiro(x, y, caminho));
        bulletSound();
    }

    // Deve ser chamado uma única vez por quadro. O deslocamento é o da câmera.
    public void atualizar(Window janela, double deslocamentoX, double deslocamentoY) {
        for (Tiro tiro : tiros) {
            tiro.x += deslocamentoX;
            tiro.y += deslocamentoY;
            tiro.mover();
        }
        tiros.removeIf(tiro -> tiro.foraDaTela(janela));
    }

    public void desenhar() {
        for (Tiro tiro : tiros) {
            tiro.draw();
        }
    }

    // Mata o inimigo se algum tiro o atingiu. O tiro que acertou é removido.
    public void verificarAcerto(Enemi inimigo) {
        for (Tiro tiro : tiros) {
            if (tiro.collided(inimigo)) {
                inimigo.vida = 0;
                inimigo.morrer();
                tiros.remove(tiro);
                return;
            }
        }
    }

    private void bulletSound(){
        new Sound(URL.audio("tiro.WAV")).play();
    }
}
