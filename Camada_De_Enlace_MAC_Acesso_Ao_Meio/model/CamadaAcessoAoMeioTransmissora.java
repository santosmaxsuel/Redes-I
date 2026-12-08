/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 27/11/2026
* Ultima alteracao.: 08/12/2026
* Nome.............: CamadaAcessoAoMeioTransmissora.java
* Funcao...........: Controlar a disputa pelo canal compartilhado.
*********************************************************************/
package model;

import controller.ControllerInicial;
import java.util.Random;

public class CamadaAcessoAoMeioTransmissora {
  private final String origem;
  private final Random random = new Random();
  private CanalCompartilhado.Resultado resultado;

  /*********************************************************************
  * Metodo: CamadaAcessoAoMeioTransmissora
  * Funcao: identificar a origem do quadro para a disputa MAC.
  * Parametros: origem = host e tipo do quadro.
  * Retorno: construtor.
  *********************************************************************/
  public CamadaAcessoAoMeioTransmissora(String origem) { this.origem = origem; }

  /*********************************************************************
  * Metodo: getResultado
  * Funcao: disponibilizar o resultado da disputa pelo canal.
  * Parametros: nenhum.
  * Retorno: resultado MAC.
  *********************************************************************/
  public CanalCompartilhado.Resultado getResultado() { return resultado; }

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioTransmissora
  * Funcao: selecionar o protocolo MAC configurado.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioTransmissora(int[] quadro) {
    switch (ControllerInicial.getTipoDeControleDeAcessoAoMeio()) {
      case 0: 
        camadaAcessoAoMeioTransmissoraAlohaPuro(quadro); 
        break;
      case 1: 
        camadaAcessoAoMeioTransmissoraSlottedAloha(quadro); 
        break;
      case 2: 
        camadaAcessoAoMeioTransmissoraCsmaNaoPersistente(quadro); 
        break;
      case 3: 
        camadaAcessoAoMeioTransmissoraCsmaPersistente(quadro); 
        break;
      case 4: 
        camadaDeAcessoAoMeioTransmissoraCsmaPPersistente(quadro); 
        break;
      case 5: 
        camadaDeAcessoAoMeioTransmissoraCsmaCD(quadro); 
        break;
      default: 
        throw new IllegalStateException("Selecione um protocolo MAC");
    }
  } // Fim do metodo camadaAcessoAoMeioTransmissora

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioTransmissoraAlohaPuro
  * Funcao: transmitir sem escutar o canal.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioTransmissoraAlohaPuro(int[] quadro) {
    disputar(quadro, CanalCompartilhado.ALOHA);
  } // Fim do metodo camadaAcessoAoMeioTransmissoraAlohaPuro

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioTransmissoraSlottedAloha
  * Funcao: transmitir somente no inicio de um slot.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioTransmissoraSlottedAloha(int[] quadro) {
    disputar(quadro, CanalCompartilhado.SLOTTED);
  } // Fim do metodo camadaAcessoAoMeioTransmissoraSlottedAloha

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioTransmissoraCsmaNaoPersistente
  * Funcao: sortear nova escuta quando o canal estiver ocupado.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioTransmissoraCsmaNaoPersistente(int[] quadro) {
    disputar(quadro, CanalCompartilhado.NAO_PERSISTENTE);
  } // Fim do metodo camadaAcessoAoMeioTransmissoraCsmaNaoPersistente

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioTransmissoraCsmaPersistente
  * Funcao: escutar continuamente e transmitir quando livre.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioTransmissoraCsmaPersistente(int[] quadro) {
    disputar(quadro, CanalCompartilhado.PERSISTENTE);
  } // Fim do metodo camadaAcessoAoMeioTransmissoraCsmaPersistente

  /*********************************************************************
  * Metodo: camadaDeAcessoAoMeioTransmissoraCsmaPPersistente
  * Funcao: transmitir com probabilidade p = 0.5 em slots livres.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaDeAcessoAoMeioTransmissoraCsmaPPersistente(int[] quadro) {
    disputar(quadro, CanalCompartilhado.P_PERSISTENTE);
  } // Fim do metodo camadaDeAcessoAoMeioTransmissoraCsmaPPersistente

  /*********************************************************************
  * Metodo: camadaDeAcessoAoMeioTransmissoraCsmaCD
  * Funcao: detectar colisoes, emitir JAM e aplicar backoff exponencial.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaDeAcessoAoMeioTransmissoraCsmaCD(int[] quadro) {
    disputar(quadro, CanalCompartilhado.CSMA_CD);
  } // Fim do metodo camadaDeAcessoAoMeioTransmissoraCsmaCD

  /*********************************************************************
  * Metodo: disputar
  * Funcao: simular trafego concorrente e aplicar o algoritmo MAC.
  * Parametros: quadro = sinais preparados; protocolo = algoritmo MAC.
  * Retorno: void.
  *********************************************************************/
  private void disputar(int[] quadro, int protocolo) {
    if (quadro == null || quadro.length == 0) throw new IllegalArgumentException("Quadro vazio");
    int[] chegadas = new int[ControllerInicial.getEstacoesConcorrentes()];
    for (int i = 0; i < chegadas.length; i++) chegadas[i] = random.nextInt(5);
    resultado = new CanalCompartilhado(random).disputar(protocolo, origem, chegadas);
  } // Fim do metodo disputar
} // Fim da classe CamadaAcessoAoMeioTransmissora
