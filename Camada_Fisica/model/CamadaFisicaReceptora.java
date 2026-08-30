/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/08/2026
* Nome.............: CamadaFisicaReceptora.java
* Funcao...........: Simular a camada fisica receptora.
*********************************************************************/

package model;

public class CamadaFisicaReceptora {

  /*********************************************************************
  * Metodo: camadaFisicaReceptora
  * Funcao: escolher a decodificacao e reconstruir o quadro recebido.
  * Parametros: fluxoBrutoDeBits = fluxo recebido do meio de comunicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits) {
    int tipoDeDecodificacao = 0;
    int[] quadro = null;

    switch (tipoDeDecodificacao) {
      case 0:
        quadro = camadaFisicaReceptoraDecodificacaoBinaria(fluxoBrutoDeBits);
        break;
      case 1:
        quadro = camadaFisicaReceptoraDecodificacaoManchester(fluxoBrutoDeBits);
        break;
      case 2:
        quadro = camadaFisicaReceptoraDecodificacaoManchesterDiferencial(fluxoBrutoDeBits);
        break;
    }

    CamadaAplicacaoReceptora camadaAplicacaoReceptora = new CamadaAplicacaoReceptora();
    camadaAplicacaoReceptora.camadaAplicacaoReceptora(quadro);
  } // Fim do metodo camadaFisicaReceptora

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoBinaria
  * Funcao: decodificar o fluxo utilizando codificacao binaria.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoBinaria(int[] fluxoBrutoDeBits) {
    // TODO: implementar a decodificacao binaria.
    return null;
  }//fim do metodo camadaFisicaReceptoraDecodificacaoBinaria

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoManchester
  * Funcao: decodificar o fluxo utilizando codificacao Manchester.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoManchester(int[] fluxoBrutoDeBits) {
    // TODO: implementar a decodificacao Manchester.
    return null;
  }//fim do metodo camadaFisicaReceptoraDecodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoManchesterDiferencial
  * Funcao: decodificar o fluxo utilizando codificacao Manchester diferencial.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoManchesterDiferencial(int[] fluxoBrutoDeBits) {
    // TODO: implementar a decodificacao Manchester diferencial.
    return null;
  }//fim do metodo camadaFisicaReceptoraDecodificacaoManchesterDiferencial

}//fim da classe CamadaFisicaReceptora
