package jogo;


import jplay.URL;


public class Enemi extends Ator{

    int ataque = 1;
    private static final long INTERVALO_ATAQUE = 1000;
    private long ultimoAtaque = 0;

    public Enemi (int x, int y) {
        super(URL.sprite("Zumbi 02.png"), 16);
        this.x =x;
        this.y =y;
        this.setTotalDuration(2000);
        this.speed = 0.3;

    }

    public void follow(double    x , double y){
        if(this.x > x && this.y <= y + 50 && this.y >= y - 50){
            moveTo(x, y, speed);
            if (direcao != 1){
                setSequence(4,8);
                direcao = 1;
            }
            movendo = true;
        }
        else if(this.x < x && this.y <= y + 50 && this.y >= y - 50){
            moveTo(x, y, speed);
            if (direcao != 2){
                setSequence(8,12);
                direcao = 2;
            }
            movendo = true;
        }
        else if(this.y < y){
            moveTo(x, y, speed);
            if (direcao != 4){
                setSequence(0,4);
                direcao = 4;
            }
            movendo = true;
        }
        else if (this.y > y) {
            moveTo(x, y, speed);
            if (direcao != 5){
                setSequence(12,16);
                direcao = 5;
            }
            movendo = true;
        }
        if(movendo){
            update();
            movendo = false;
        }

    }

    public void morrer() {
        if(this.vida <=0){
            this.speed = 0;
            this.ataque = 0;
            this.direcao = 0;
            this.movendo = false;
            this.hide();
        }
    }

    public boolean estaVivo() {
        return this.vida > 0;
    }

    // Tira vida do jogador se estiver encostado nele, no máximo uma vez por segundo.
    // Devolve true se o ataque aconteceu. Som, textos e fim de jogo ficam com o Cenario.
    public boolean atacar(Player player) {
        long agora = System.currentTimeMillis();
        if (!estaVivo() || !this.collided(player) || agora - ultimoAtaque < INTERVALO_ATAQUE) {
            return false;
        }
        player.vida -= ataque;
        ultimoAtaque = agora;
        return true;
    }


}
