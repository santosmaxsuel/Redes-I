
/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 14/11/2026
* Ultima alteracao.: 27/11/2026
* Nome.............: JanelaDeslizante.java
* Funcao...........: Controlar a janela transmissora do protocolo
*                    Go-Back-N, utilizando ACKs acumulativos, numeros
*                    de sequencia de 3 bits e janela de tamanho 4.
*********************************************************************/

package model;

public class JanelaDeslizante {

  private static final int MODULO = 8; // 3 bits: 0 a 7
  private static final int TAMANHO = 4; // menor que MODULO

  private int base;
  private int proximo;

  /*********************************************************************
  * Metodo: reiniciar
  * Funcao: reiniciar a janela de transmissao, restaurando a base
  *         e o indice do proximo quadro.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public synchronized void reiniciar() {
    base = 0;
    proximo = 0;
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
      throw new IllegalStateException("Janela Go-Back-N cheia");
    }

    return proximo++;
  } // Fim do metodo reservarQuadro

  /*********************************************************************
  * Metodo: confirmarAcumulado
  * Funcao: processar um ACK acumulativo, confirmando o quadro
  *         correspondente e todos os quadros anteriores pendentes,
  *         avancando a base da janela de transmissao.
  * Parametros: numeroDeSequencia = numero de sequencia do ACK recebido.
  * Retorno: quantidade de quadros confirmados ou 0 caso o ACK
  *          nao corresponda a um quadro pendente da janela.
  *********************************************************************/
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
  } // Fim do metodo confirmarAcumulado

  /*********************************************************************
  * Metodo: voltarAoPrimeiroNaoConfirmado
  * Funcao: retornar o indice do proximo quadro a base da janela,
  *         permitindo a retransmissao a partir do primeiro quadro
  *         que ainda nao recebeu confirmacao.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public synchronized void voltarAoPrimeiroNaoConfirmado() {
    proximo = base;
  } // Fim do metodo voltarAoPrimeiroNaoConfirmado

  /*********************************************************************
  * Metodo: getBase
  * Funcao: retornar a posicao inicial da janela de transmissao,
  *         correspondente ao primeiro quadro ainda nao confirmado.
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
  * Funcao: calcular a quantidade de quadros reservados na janela
  *         de transmissao que ainda aguardam confirmacao.
  * Parametros: nenhum.
  * Retorno: quantidade de quadros pendentes.
  *********************************************************************/
  public synchronized int getPendentes() {
    return proximo - base;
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

} // Fim da classe JanelaDeslizante
