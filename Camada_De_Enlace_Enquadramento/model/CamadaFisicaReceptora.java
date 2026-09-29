/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 29/09/2026
* Nome.............: CamadaFisicaReceptora.java
* Funcao...........: Simular a camada fisica receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaFisicaReceptora {

  /*********************************************************************
  * Metodo: camadaFisicaReceptora
  * Funcao: escolher a decodificacao e reconstruir o quadro recebido.
  * Parametros: fluxoBrutoDeBits = fluxo recebido do meio de comunicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits) {
    int tipoDeDecodificacao = ControllerInicial.getTipoDeCodificacao();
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

    CamadaEnlaceDadosReceptora camadaEnlaceDadosReceptora = new CamadaEnlaceDadosReceptora();
    camadaEnlaceDadosReceptora.camadaEnlaceDadosReceptora(quadro);
  } // Fim do metodo camadaFisicaReceptora

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoBinaria
  * Funcao: decodificar o fluxo utilizando codificacao binaria.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoBinaria(int[] fluxoBrutoDeBits) {
    return fluxoBrutoDeBits;
  } // Fim do metodo camadaFisicaReceptoraDecodificacaoBinaria

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoManchester
  * Funcao: decodificar o fluxo utilizando codificacao Manchester.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoManchester(int[] fluxoBrutoDeBits) {
    int quantidadeDeInteiros = (int) Math.ceil(fluxoBrutoDeBits.length / 2.0);
    int[] quadro = new int[quantidadeDeInteiros];

    int indiceDoFluxo = 0;
    int indiceDoQuadro = 0;
    int deslocamentoFluxo = 31;
    int deslocamentoQuadro = 31;

    for (int i = 0; i < fluxoBrutoDeBits.length * 16; i++) {
      if (i % 16 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamentoFluxo = 31;
      }

      if (i % 32 == 0 && i != 0) {
        indiceDoQuadro++;
        deslocamentoQuadro = 31;
      }

      int bit = (fluxoBrutoDeBits[indiceDoFluxo] >>> deslocamentoFluxo) & 1;

      quadro[indiceDoQuadro] |= bit << deslocamentoQuadro;

      deslocamentoFluxo -= 2;
      deslocamentoQuadro--;
    }

    return quadro;
  } // Fim do metodo camadaFisicaReceptoraDecodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoManchesterDiferencial
  * Funcao: decodificar o fluxo utilizando codificacao Manchester diferencial.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoManchesterDiferencial(int[] fluxoBrutoDeBits) {
    int quantidadeDeInteiros = (int) Math.ceil(fluxoBrutoDeBits.length / 2.0);

    int[] quadro = new int[quantidadeDeInteiros];

    int indiceDoFluxo = 0;
    int indiceDoQuadro = 0;
    int deslocamentoFluxo = 31;
    int deslocamentoQuadro = 31;
    int sinalAnterior = 1;

    for (int i = 0; i < fluxoBrutoDeBits.length * 16; i++) {
      if (i % 16 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamentoFluxo = 31;
      }

      if (i % 32 == 0 && i != 0) {
        indiceDoQuadro++;
        deslocamentoQuadro = 31;
      }

      if (i % 8 == 0 && i != 0) {
        int proximoCaractere = (fluxoBrutoDeBits[indiceDoFluxo] >>> (deslocamentoFluxo - 7)) & 255;

        if (proximoCaractere == 0) {
          break;
        }
      }

      int sinalAtual = (fluxoBrutoDeBits[indiceDoFluxo] >>> deslocamentoFluxo) & 1;

      if (sinalAtual == sinalAnterior) {
        quadro[indiceDoQuadro] |= 1 << deslocamentoQuadro;
        sinalAnterior = 1 - sinalAnterior;
      }

      deslocamentoFluxo -= 2;
      deslocamentoQuadro--;
    }

    return quadro;
  } // Fim do metodo camadaFisicaReceptoraDecodificacaoManchesterDiferencial

} // Fim da classe CamadaFisicaReceptora
