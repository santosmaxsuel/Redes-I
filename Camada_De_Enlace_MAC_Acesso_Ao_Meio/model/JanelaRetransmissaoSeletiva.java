
/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 19/11/2026
* Ultima alteracao.: 27/11/2026
* Nome.............: JanelaRetransmissaoSeletiva.java
* Funcao...........: Controlar a janela transmissora do protocolo de
*                    retransmissao seletiva, utilizando ACKs individuais,
*                    numeros de sequencia de 3 bits e janela de tamanho 4.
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

  /*********************************************************************
  * Metodo: reiniciar
  * Funcao: reiniciar a janela de transmissao, restaurando a base,
  *         o indice do proximo quadro e limpando as confirmacoes.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public synchronized void reiniciar() {
    base = 0;
    proximo = 0;
    confirmados.clear();
  } // Fim do metodo reiniciar

  /*********************************************************************
  * Metodo: podeEnviar
  * Funcao: verificar se existe espaco disponivel na janela de
  *         transmissao para o envio de um novo quadro.
  * Parametros: nenhum.
  * Retorno: true se houver espaco na janela e false caso contrario.
  *********************************************************************/
  public synchronized boolean podeEnviar() {
    return proximo - base < TAMANHO;
  } // Fim do metodo podeEnviar

  /*********************************************************************
  * Metodo: reservarQuadro
  * Funcao: reservar uma posicao na janela para um novo quadro e
  *         incrementar o indice do proximo quadro.
  * Parametros: nenhum.
  * Retorno: indice absoluto do quadro reservado.
  *********************************************************************/
  public synchronized int reservarQuadro() {
    if (!podeEnviar()) {
      throw new IllegalStateException("Janela de retransmissao seletiva cheia");
    }

    return proximo++;
  } // Fim do metodo reservarQuadro

  /*********************************************************************
  * Metodo: estaPendente
  * Funcao: verificar se um quadro pertence a janela de transmissao
  *         atual e ainda nao recebeu confirmacao.
  * Parametros: indice = indice absoluto do quadro.
  * Retorno: true se o quadro estiver pendente e false caso contrario.
  *********************************************************************/
  public synchronized boolean estaPendente(int indice) {
    return indice >= base && indice < proximo && !confirmados.contains(indice);
  } // Fim do metodo estaPendente

  /*********************************************************************
  * Metodo: confirmarIndividual
  * Funcao: registrar a confirmacao individual de um quadro e avancar
  *         a base da janela enquanto os quadros consecutivos estiverem
  *         confirmados.
  * Parametros: indice = indice absoluto do quadro confirmado.
  * Retorno: true se a confirmacao for aceita e false caso contrario.
  *********************************************************************/
  public synchronized boolean confirmarIndividual(int indice) {
    if (!estaPendente(indice)) {
      return false;
    }

    confirmados.add(indice);

    while (confirmados.remove(base)) {
      base++;
    }

    return true;
  } // Fim do metodo confirmarIndividual

  /*********************************************************************
  * Metodo: naoConfirmados
  * Funcao: identificar os quadros da janela de transmissao que ainda
  *         nao receberam seus respectivos ACKs.
  * Parametros: nenhum.
  * Retorno: vetor contendo os indices absolutos dos quadros pendentes.
  *********************************************************************/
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
  } // Fim do metodo naoConfirmados

  /*********************************************************************
  * Metodo: getBase
  * Funcao: retornar a posicao inicial da janela de transmissao.
  * Parametros: nenhum.
  * Retorno: indice absoluto da base da janela.
  *********************************************************************/
  public synchronized int getBase() {
    return base;
  } // Fim do metodo getBase

  /*********************************************************************
  * Metodo: getProximo
  * Funcao: retornar o indice do proximo quadro a ser reservado
  *         na janela de transmissao.
  * Parametros: nenhum.
  * Retorno: indice absoluto do proximo quadro.
  *********************************************************************/
  public synchronized int getProximo() {
    return proximo;
  } // Fim do metodo getProximo

  /*********************************************************************
  * Metodo: getPendentes
  * Funcao: obter a quantidade de quadros que ainda aguardam
  *         confirmacao na janela de transmissao.
  * Parametros: nenhum.
  * Retorno: quantidade de quadros pendentes.
  *********************************************************************/
  public synchronized int getPendentes() {
    return naoConfirmados().length;
  } // Fim do metodo getPendentes

  /*********************************************************************
  * Metodo: getTamanho
  * Funcao: retornar a capacidade maxima da janela de transmissao.
  * Parametros: nenhum.
  * Retorno: tamanho da janela de transmissao.
  *********************************************************************/
  public int getTamanho() {
    return TAMANHO;
  } // Fim do metodo getTamanho

  /*********************************************************************
  * Metodo: getModulo
  * Funcao: retornar a quantidade de numeros de sequencia distintos
  *         utilizados na numeracao circular dos quadros.
  * Parametros: nenhum.
  * Retorno: modulo da numeracao de sequencia.
  *********************************************************************/
  public int getModulo() {
    return MODULO;
  } // Fim do metodo getModulo

} // Fim da classe JanelaRetransmissaoSeletiva
