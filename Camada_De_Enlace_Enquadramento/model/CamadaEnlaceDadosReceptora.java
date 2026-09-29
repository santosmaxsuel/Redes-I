/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 29/09/2026
* Nome.............: CamadaEnlaceDadosReceptora.java
* Funcao...........: Simular a camada de enlace de dados receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosReceptora {
 
  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: executar as funcoes da camada de enlace receptora
  *         e encaminhar o quadro para a camada de aplicacao.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptora(int[] quadro) {
    int[] quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramento(quadro);

    camadaEnlaceDadosReceptoraControleDeErro(quadroDesenquadrado);
    camadaEnlaceDadosReceptoraControleDeFluxo(quadroDesenquadrado);

    CamadaAplicacaoReceptora camadaAplicacaoReceptora = new CamadaAplicacaoReceptora();
    camadaAplicacaoReceptora.camadaAplicacaoReceptora(quadroDesenquadrado);
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramento
  * Funcao: escolher o algoritmo de desenquadramento.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  public int[] camadaEnlaceDadosReceptoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    int[] quadroDesenquadrado = null;

    switch (tipoDeEnquadramento) {
      case 0:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroDesenquadrado = quadro;
        break;
    }

    return quadroDesenquadrado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramento

   /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres
  * Funcao: remover o enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    // TO-DO
    return quadro;
  }


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes
  * Funcao: remover o enquadramento por insercao de bytes.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    // TO-DO
    return quadro;
  }


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: remover o enquadramento por insercao de bits.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int[] quadro) {
    // TO-DO
    return quadro;
  }


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: remover o enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    // TO-DO
    return quadro;
  }


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErro(int[] quadro) {

  }


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeFluxo(int[] quadro) {

  }

}
