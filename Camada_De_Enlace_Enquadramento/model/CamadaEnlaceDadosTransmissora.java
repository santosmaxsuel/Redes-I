/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 29/09/2026
* Nome.............: CamadaEnlaceDadosTransmissora.java
* Funcao...........: Simular a camada de enlace de dados transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosTransmissora {
    
  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: executar as funcoes da camada de enlace transmissora
  *         e encaminhar o quadro para a camada fisica.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissora(int[] quadro) {

    int[] quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramento(quadro);

    camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadrado);

    camadaEnlaceDadosTransmissoraControleDeFluxo(quadroEnquadrado);

    CamadaFisicaTransmissora camadaFisicaTransmissora = new CamadaFisicaTransmissora();

    camadaFisicaTransmissora.camadaFisicaTransmissora(quadroEnquadrado);

  } // Fim do metodo camadaEnlaceDadosTransmissora

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramento
  * Funcao: escolher o algoritmo de enquadramento.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  public int[] camadaEnlaceDadosTransmissoraEnquadramento(int[] quadro) {

    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    int[] quadroEnquadrado = null;

    switch (tipoDeEnquadramento) {

      case 0:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroEnquadrado = quadro;
        break;

    }

    return quadroEnquadrado;

  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramento

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres
  * Funcao: realizar enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    // TO-DO
    return quadro;
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes
  * Funcao: realizar enquadramento por insercao de bytes.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    // TO-DO
    return quadro;
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits
  * Funcao: realizar enquadramento por insercao de bits.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(int[] quadro) {
    // TO-DO
    return quadro;
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: realizar enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    // TO-DO
    return quadro;
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErro(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeFluxo(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

}
