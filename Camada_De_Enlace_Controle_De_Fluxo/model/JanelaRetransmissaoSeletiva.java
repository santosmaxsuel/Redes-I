/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 19/11/2026
* Ultima alteracao.: 19/11/2026
* Nome.............: JanelaRetransmissaoSeletiva.java
* Funcao...........: Controlar a janela transmissora com ACKs individuais.
                     Sequencia circular de 3 bits, janela de tamanho 4.
*********************************************************************/
package model;

import java.util.HashSet;
import java.util.Set;

public class JanelaRetransmissaoSeletiva {
  private static final int MODULO = 8;
  private static final int TAMANHO = 4; // No maximo metade de 2^3.

  private int base;
  private int proximo;
  private final Set<Integer> confirmados = new HashSet<>();

  public synchronized void reiniciar() {
    base = 0;
    proximo = 0;
    confirmados.clear();
  }

  public synchronized boolean podeEnviar() {
    return proximo - base < TAMANHO;
  }

  public synchronized int reservarQuadro() {
    if (!podeEnviar()) {
      throw new IllegalStateException("Janela de retransmissao seletiva cheia");
    }

    return proximo++;
  }

  public synchronized boolean estaPendente(int indice) {
    return indice >= base && indice < proximo && !confirmados.contains(indice);
  }

  // ACK individual: a base so avanca atraves de quadros consecutivos confirmados.
  public synchronized boolean confirmarIndividual(int indice) {
    if (!estaPendente(indice)) {
      return false;
    }

    confirmados.add(indice);

    while (confirmados.remove(base)) {
      base++;
    }

    return true;
  }

  public synchronized int[] naoConfirmados() {
    int quantidade = 0;

    for (int i = base; i < proximo; i++) {
      if (!confirmados.contains(i)) quantidade++;
    }

    int[] pendentes = new int[quantidade];
    int destino = 0;
    
    for (int i = base; i < proximo; i++) {
      if (!confirmados.contains(i)) pendentes[destino++] = i;
    }
    
    return pendentes;
  }

  public synchronized int getBase() { 
    return base; 
  }
  
  public synchronized int getProximo() { 
    return proximo; 
  }
  
  public synchronized int getPendentes() { 
    return naoConfirmados().length; 
  }
  
  public int getTamanho() { 
    return TAMANHO;
  }
  
  public int getModulo() { 
    return MODULO; 
  }

} // Fim da classe JanelaRetransmissaoSeletiva
