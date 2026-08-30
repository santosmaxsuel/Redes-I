/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 30/08/2026
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Simular a camada fisica transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaFisicaTransmissora {

  /*********************************************************************
  * Metodo: camadaFisicaTransmissora
  * Funcao: escolher a codificacao e gerar o fluxo bruto de bits.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaTransmissora(int[] quadro) {
    int tipoDeCodificacao = ControllerInicial.getTipoDeCodificacao();
    int[] fluxoDeBits = null;

    switch (tipoDeCodificacao) {
      case 0:
        fluxoDeBits = camadaFisicaTransmissoraCodificacaoBinaria(quadro);
        break;

      case 1:
        fluxoDeBits = camadaFisicaTransmissoraCodificacaoManchester(quadro);
        break;

      case 2:
        fluxoDeBits = camadaFisicaTransmissoraCodificacaoManchesterDiferencial(quadro);
        break;
    }

    MeioDeComunicacao meioDeComunicacao = new MeioDeComunicacao();
    meioDeComunicacao.meioDeComunicacao(fluxoDeBits);
  } // Fim do metodo camadaFisicaTransmissora

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoBinaria
  * Funcao: codificar o quadro utilizando codificacao binaria.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoBinaria(int[] quadro) {
    return quadro;
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoBinaria

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchester
  * Funcao: codificar o quadro utilizando codificacao Manchester.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchester(int[] quadro) {
    // TODO: implementar a codificacao Manchester.
    return null;
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchesterDiferencial
  * Funcao: codificar o quadro utilizando codificacao Manchester diferencial.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchesterDiferencial(int[] quadro) {
    // TODO: implementar a codificacao Manchester diferencial.
    return null;
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchesterDiferencial

} // Fim da classe CamadaFisicaTransmissora
