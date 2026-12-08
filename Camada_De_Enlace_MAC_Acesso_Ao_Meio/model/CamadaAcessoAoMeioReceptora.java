/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 27/11/2026
* Ultima alteracao.: 08/12/2026
* Nome.............: CamadaAcessoAoMeioReceptora.java
* Funcao...........: Encaminhar quadros que venceram a disputa MAC.
*********************************************************************/
package model;

import controller.ControllerInicial;
import java.util.function.Consumer;

public class CamadaAcessoAoMeioReceptora {
  private final Consumer<int[]> destino;
  private final boolean semColisao;

  /*********************************************************************
  * Metodo: CamadaAcessoAoMeioReceptora
  * Funcao: configurar a recepcao e o destino do quadro decodificado.
  * Parametros: semColisao = resultado da disputa MAC;
  *             destino = camada que recebe o quadro valido.
  * Retorno: construtor.
  *********************************************************************/
  public CamadaAcessoAoMeioReceptora(boolean semColisao, Consumer<int[]> destino) {
    this.semColisao = semColisao;
    this.destino = destino;
  }

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptora
  * Funcao: selecionar o protocolo MAC configurado.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptora(int[] quadro) {
    switch (ControllerInicial.getTipoDeControleDeAcessoAoMeio()) {
      case 0: 
        camadaAcessoAoMeioReceptoraAlohaPuro(quadro); 
        break;
      case 1: 
        camadaAcessoAoMeioReceptoraSlottedAloha(quadro); 
        break;
      case 2: 
        camadaAcessoAoMeioReceptoraCsmaNaoPersistente(quadro); 
        break;
      case 3: 
        camadaAcessoAoMeioReceptoraCsmaPersistente(quadro); 
        break;
      case 4: 
        camadaAcessoAoMeioReceptoraCsmaPPersistente(quadro); 
        break;
      case 5: 
        camadaAcessoAoMeioReceptoraCsmaCD(quadro); 
        break;
      default: 
        throw new IllegalStateException("Selecione um protocolo MAC");
    }
  } // Fim do metodo camadaAcessoAoMeioReceptora

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraAlohaPuro
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraAlohaPuro(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraAlohaPuro

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraSlottedAloha
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraSlottedAloha(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraSlottedAloha

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraCsmaNaoPersistente
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraCsmaNaoPersistente(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraCsmaNaoPersistente

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraCsmaPersistente
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraCsmaPersistente(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraCsmaPersistente

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraCsmaPPersistente
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraCsmaPPersistente(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraCsmaPPersistente

  /*********************************************************************
  * Metodo: camadaAcessoAoMeioReceptoraCsmaCD
  * Funcao: encaminhar apenas o quadro recebido sem colisao.
  * Parametros: quadro = quadro a processar.
  * Retorno: void.
  *********************************************************************/
  public void camadaAcessoAoMeioReceptoraCsmaCD(int[] quadro) {
    entregar(quadro);
  } // Fim do metodo camadaAcessoAoMeioReceptoraCsmaCD

  /*********************************************************************
  * Metodo: entregar
  * Funcao: descartar quadros colididos ou encaminhar os demais.
  * Parametros: quadro = quadro recebido.
  * Retorno: void.
  *********************************************************************/
  private void entregar(int[] quadro) {
    if (semColisao && quadro != null && quadro.length > 0) destino.accept(quadro);
  } // Fim do metodo entregar
} // Fim da classe CamadaAcessoAoMeioReceptora
