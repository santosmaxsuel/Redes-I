/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 04/09/2026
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
    int[] fluxoBrutoDeBits = null;

    switch (tipoDeCodificacao) {
      case 0:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoBinaria(quadro);
        break;

      case 1:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchester(quadro);
        break;

      case 2:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchesterDiferencial(quadro);
        break;
    }

    // Array com um bit em cada posicao: 0 ou 1.
    int[] fluxoDeBits = converterFluxoBrutoParaArrayDeBits(fluxoBrutoDeBits);

    // Array com a representacao fisica do sinal: A = alto e B = baixo.
    char[] fluxoDeSinais = converterBitsParaSinais(fluxoDeBits);

    ControllerPrincipal.atualizarFluxoDeBits(converterFluxoDeBitsParaTexto(fluxoDeBits));

    MeioDeComunicacao meioDeComunicacao = new MeioDeComunicacao();
    meioDeComunicacao.meioDeComunicacao(fluxoBrutoDeBits, fluxoDeBits, fluxoDeSinais);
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

      if (i % 16 == 0 && i != 0) {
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
        fluxoDeBits[indiceDoFluxo] |= (1 - sinalAnterior) << deslocamentoFluxo;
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
  * Metodo: converterFluxoBrutoParaArrayDeBits
  * Funcao: criar um array contendo um bit em cada posicao.
  * Parametros: fluxoBrutoDeBits = fluxo codificado em inteiros de 32 bits.
  * Retorno: array contendo somente os bits validos da mensagem.
  *********************************************************************/
  private int[] converterFluxoBrutoParaArrayDeBits(int[] fluxoBrutoDeBits) {
    int[] bits = new int[fluxoBrutoDeBits.length * 32];

    int indiceDoFluxo = 0;
    int deslocamento = 31;
    int quantidadeDeBits = 0;

    for (int i = 0; i < fluxoBrutoDeBits.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamento = 31;
      }

      if (i % 8 == 0) {
        int proximoGrupoDeBits = (fluxoBrutoDeBits[indiceDoFluxo] >>> (deslocamento - 7)) & 255;

        if (proximoGrupoDeBits == 0) {
          break;
        }
      }
      
      bits[quantidadeDeBits] = (fluxoBrutoDeBits[indiceDoFluxo] >>> deslocamento) & 1;

      quantidadeDeBits++;
      deslocamento--;
    }
    return Arrays.copyOf(bits, quantidadeDeBits);
  } // Fim do metodo converterFluxoBrutoParaArrayDeBits

  /*********************************************************************
  * Metodo: converterBitsParaSinais
  * Funcao: representar cada bit por um nivel fisico A ou B.
  * Parametros: fluxoDeBits = array contendo bits 0 e 1.
  * Retorno: array de sinais, sendo A = alto e B = baixo.
  *********************************************************************/
  private char[] converterBitsParaSinais(int[] fluxoDeBits) {
    char[] fluxoDeSinais = new char[fluxoDeBits.length];

    for (int i = 0; i < fluxoDeBits.length; i++) {
      if (fluxoDeBits[i] == 1) {
        fluxoDeSinais[i] = 'A';
      } 
      else {
        fluxoDeSinais[i] = 'B';
      }
    } 

    return fluxoDeSinais;
  } // Fim do metodo converterBitsParaSinais

  /*********************************************************************
  * Metodo: converterFluxoDeBitsParaTexto
  * Funcao: converter o array de bits para o texto exibido na interface.
  * Parametros: fluxoDeBits = array contendo bits 0 e 1.
  * Retorno: representacao textual dos bits do fluxo.
  *********************************************************************/
  private String converterFluxoDeBitsParaTexto(int[] fluxoDeBits) {
    StringBuilder textoFluxoDeBits = new StringBuilder();

    for (int bit : fluxoDeBits) {
      textoFluxoDeBits.append(bit);
    } 

    return textoFluxoDeBits.toString();
  } // Fim do metodo converterFluxoDeBitsParaTexto

} // Fim da classe CamadaFisicaTransmissora
