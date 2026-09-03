/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 31/08/2026
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Simular a camada fisica transmissora.
*********************************************************************/

package model;

import java.util.Arrays;

import controller.ControllerInicial;
import controller.ControllerPrincipal;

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

    String fluxoDeBitsEmTexto = converterFluxoDeBitsParaTexto(fluxoDeBits);
    ControllerPrincipal.atualizarFluxoDeBits(fluxoDeBitsEmTexto);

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
    int[] fluxoDeBits = new int[quadro.length * 2]; // A cod. Manchester possui o dobro de banda da binaria

    int indiceDoQuadro = 0;
    int indiceDoFluxo = 0;
    int deslocamentoQuadro = 31;
    int deslocamentoFluxo = 31;

    for (int i = 0; i < quadro.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoQuadro++;
        deslocamentoQuadro = 31;
      }

      if (i % 16 == 0 & i != 0) {
        indiceDoFluxo++;
        deslocamentoFluxo = 31;
      }

      if (i % 8 == 0 && i != 0) {
        // 255 é uma mascara para pegar exatamente 8 bits: 00000000 00000000 00000000 11111111
        int proximoCaractere = (quadro[indiceDoQuadro] >>> (deslocamentoQuadro - 7)) & 255; 

        if (proximoCaractere == 0) {
          break;
        }
      }

      int bit = (quadro[indiceDoQuadro] >>> deslocamentoQuadro) & 1;

      fluxoDeBits[indiceDoFluxo] |= bit << deslocamentoFluxo;
      fluxoDeBits[indiceDoFluxo] |= (1 - bit) << (deslocamentoFluxo - 1); // 0 -> 01; 1 -> 10

      deslocamentoQuadro--;
      deslocamentoFluxo -= 2;
    }

    int quantidadeDeInteiros = fluxoDeBits.length;

    while (quantidadeDeInteiros > 0 && fluxoDeBits[quantidadeDeInteiros - 1] == 0) {
      quantidadeDeInteiros--;
    }

    return Arrays.copyOf(fluxoDeBits, quantidadeDeInteiros);
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchesterDiferencial
  * Funcao: codificar o quadro utilizando codificacao Manchester diferencial.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchesterDiferencial(int[] quadro) {
    int[] fluxoDeBits = new int[quadro.length * 2];

    int indiceDoQuadro = 0;
    int indiceDoFluxo = 0;
    int deslocamentoQuadro = 31;
    int deslocamentoFluxo = 31;
    int sinalAnterior = 1; // Representa o nivel em que terminou o sinal anterior. Inicialmente 1

    for (int i = 0; i < quadro.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoQuadro++;
        deslocamentoQuadro = 31;
      }

      if (i % 16 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamentoFluxo = 31;
      }

      if (i % 8 == 0 && i != 0) {
        int proximoCaractere = (quadro[indiceDoQuadro] >>> (deslocamentoQuadro - 7)) & 255;

        if (proximoCaractere == 0) {
          break;
        }
      }

      int bit = (quadro[indiceDoQuadro] >>> deslocamentoQuadro) & 1;

      if (bit == 1) {
        fluxoDeBits[indiceDoFluxo] |= sinalAnterior << deslocamentoFluxo;
        fluxoDeBits[indiceDoFluxo] |= (1 - sinalAnterior) << (deslocamentoFluxo - 1);

        sinalAnterior = 1 - sinalAnterior;
      }
      else {
        fluxoDeBits[indiceDoFluxo] |= (1 - sinalAnterior) << (deslocamentoFluxo);
        fluxoDeBits[indiceDoFluxo] |= sinalAnterior << (deslocamentoFluxo - 1);
      }

      deslocamentoQuadro--;
      deslocamentoFluxo -= 2;
    }

    int quantidadeDeInteiros = fluxoDeBits.length;

    while (quantidadeDeInteiros > 0 && fluxoDeBits[quantidadeDeInteiros - 1] == 0) {
      quantidadeDeInteiros--;
    }

    return Arrays.copyOf(fluxoDeBits, quantidadeDeInteiros);
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchesterDiferencial

  /*********************************************************************
  * Metodo: converterFluxoDeBitsParaTexto
  * Funcao: converter o fluxo bruto de bits para texto exibido na interface.
  * Parametros: fluxoDeBits = fluxo codificado pela camada fisica.
  * Retorno: representacao textual dos bits do fluxo.
  *********************************************************************/
  private String converterFluxoDeBitsParaTexto(int[] fluxoDeBits) {
    StringBuilder textoFluxoDeBits = new StringBuilder();

    int indiceDoFluxo = 0;
    int deslocamento = 31;

    for (int i = 0; i < fluxoDeBits.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamento = 31;
      }

      if (i % 8 == 0) {
        int proximoGrupoDeBits = (fluxoDeBits[indiceDoFluxo] >>> (deslocamento - 7)) & 255;

        if (proximoGrupoDeBits == 0) {
          break;
        }
      }

      int bit = (fluxoDeBits[indiceDoFluxo] >>> deslocamento) & 1;

      textoFluxoDeBits.append(bit);
      deslocamento--;
    }

    return textoFluxoDeBits.toString();
  } // Fim do metodo converterFluxoDeBitsParaTexto

} // Fim da classe CamadaFisicaTransmissora
