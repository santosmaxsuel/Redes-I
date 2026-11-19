/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 14/11/2026
* Ultima alteracao.: 14/11/2026
* Nome.............: JanelaDeslizante.java
* Funcao...........: Manter os limites da janela transmissora Go-Back-N,
                     o numero de sequencia e circular (3 bits).
*********************************************************************/

package model;

public class JanelaDeslizante {
  private static final int MODULO = 8; // 3 bits: 0 a 7
  private static final int TAMANHO = 4; // menor que MODULO

  private int base;
  private int proximo;

  public synchronized void reiniciar() {
    base = 0;
    proximo = 0;
  }

  public synchronized boolean podeEnviar() {
    return proximo - base < TAMANHO;
  }

  public synchronized int reservarQuadro() {
    if (!podeEnviar()) {
      throw new IllegalStateException("Janela Go-Back-N cheia");
    }
    return proximo++;
  }

  public synchronized int confirmarAcumulado(int numeroDeSequencia) {
    if (numeroDeSequencia < 0 || numeroDeSequencia >= MODULO) {
      return 0;
    }

    int distancia = (numeroDeSequencia - (base % MODULO) + MODULO) % MODULO;
    int pendentes = proximo - base;

    if (distancia >= pendentes) {
      return 0; // ACK antigo, futuro ou duplicado
    }

    int confirmados = distancia + 1;

    base += confirmados;

    return confirmados;
  }

  public synchronized void voltarAoPrimeiroNaoConfirmado() {
    proximo = base;
  }

  public synchronized int getBase() { 
    return base; 
  }

  public synchronized int getProximo() { 
    return proximo;
  }
  
  public synchronized int getPendentes() { 
    return proximo - base; 
  }
  
  public int getTamanho() { 
    return TAMANHO; 
  }
  
  public int getModulo() { 
    return MODULO; 
  }
  
} // Fim da classe JanelaDeslizante
