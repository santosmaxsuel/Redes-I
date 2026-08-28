/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/08/2026
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Simular a camada fisica transmissora.
*********************************************************************/

package Camada_Fisica.model;

public class CamadaFisicaTransmissora {

  /*********************************************************************
  * Metodo: camadaFisicaTransmissora
  * Funcao: escolher a codificacao e gerar o fluxo bruto de bits.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaTransmissora(int[] quadro) {
    // TODO: escolher a codificacao e chamar o meio de comunicacao.
  }//fim do metodo camadaFisicaTransmissora

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoBinaria
  * Funcao: codificar o quadro utilizando codificacao binaria.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoBinaria(int[] quadro) {
    // TODO: implementar a codificacao binaria.
    return null;
  }//fim do metodo camadaFisicaTransmissoraCodificacaoBinaria

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchester
  * Funcao: codificar o quadro utilizando codificacao Manchester.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchester(int[] quadro) {
    // TODO: implementar a codificacao Manchester.
    return null;
  }//fim do metodo camadaFisicaTransmissoraCodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchesterDiferencial
  * Funcao: codificar o quadro utilizando codificacao Manchester diferencial.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchesterDiferencial(int[] quadro) {
    // TODO: implementar a codificacao Manchester diferencial.
    return null;
  }//fim do metodo camadaFisicaTransmissoraCodificacaoManchesterDiferencial

}//fim da classe CamadaFisicaTransmissora
