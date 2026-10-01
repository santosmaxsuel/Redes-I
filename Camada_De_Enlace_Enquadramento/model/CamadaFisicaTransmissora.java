/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 01/10/2026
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
    int quantidadeDeBits = CamadaEnlaceDadosTransmissora.getQuantidadeDeBitsEnquadrados();
    int[] fluxoBrutoDeBits = null;
    int quantidadeDeBitsCodificados = 0;

    switch (tipoDeCodificacao) {
      case 0:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoBinaria(quadro);
        quantidadeDeBitsCodificados = quantidadeDeBits;
        break;

      case 1:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchester(quadro, quantidadeDeBits);
        quantidadeDeBitsCodificados = quantidadeDeBits * 2;
        break;

      case 2:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchesterDiferencial(quadro, quantidadeDeBits);
        quantidadeDeBitsCodificados = quantidadeDeBits * 2;
        break;
    }

    // Array com um bit em cada posicao: 0 ou 1.
    int[] fluxoDeBits = converterFluxoBrutoParaArrayDeBits(fluxoBrutoDeBits, quantidadeDeBitsCodificados);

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
  * Metodo: camadaFisicaTransmissoraCodificacaoManchesterDiferencial
  * Funcao: codificar os bits utilizando Manchester Diferencial.
  * Parametros: quadro = quadro recebido da camada de enlace;
  * quantidadeDeBits = quantidade de bits validos.
  * Retorno: fluxo codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchester(int[] quadro, int quantidadeDeBits) {
    int quantidadeDeBitsCodificados = quantidadeDeBits * 2;
    int quantidadeDeInteiros = quantidadeDeBitsCodificados / 32;

    if (quantidadeDeBitsCodificados % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] fluxoDeBits = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeBits; i++) {
      int bit = obterBitDoQuadro(quadro, i);  
      int indiceBitSaida = i * 2;

      inserirBitNoQuadro(fluxoDeBits, indiceBitSaida, bit);
      inserirBitNoQuadro(fluxoDeBits, indiceBitSaida + 1, 1 - bit);
    }

    return fluxoDeBits;
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaTransmissoraCodificacaoManchesterDiferencial
  * Funcao: codificar o quadro utilizando codificacao Manchester diferencial.
  * Parametros: quadro = quadro de bits a ser codificado.
  * Retorno: fluxo bruto de bits codificado.
  *********************************************************************/
  public int[] camadaFisicaTransmissoraCodificacaoManchesterDiferencial(int[] quadro, int quantidadeDeBits) {
    int quantidadeDeBitsCodificados = quantidadeDeBits * 2;
    int quantidadeDeInteiros = quantidadeDeBitsCodificados / 32;

    if (quantidadeDeBitsCodificados % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] fluxoDeBits = new int[quantidadeDeInteiros];
    int sinalAnterior = 1;

    for (int i = 0; i < quantidadeDeBits; i++) {
      int bit = obterBitDoQuadro(quadro, i);

      int primeiroSinal;
      int segundoSinal;

      if (bit == 1) {
        primeiroSinal = sinalAnterior;
        segundoSinal = 1 - sinalAnterior;

        sinalAnterior = segundoSinal;
      }
      else {
        primeiroSinal = 1 - sinalAnterior;
        segundoSinal = sinalAnterior;
      }

      int indiceBitSaida = i * 2;

      inserirBitNoQuadro(fluxoDeBits, indiceBitSaida, primeiroSinal);
      inserirBitNoQuadro(fluxoDeBits, indiceBitSaida + 1, segundoSinal);
    }

    return fluxoDeBits;
  } // Fim do metodo camadaFisicaTransmissoraCodificacaoManchesterDiferencial

  /*********************************************************************
  * Metodo: converterFluxoBrutoParaArrayDeBits
  * Funcao: criar um array contendo um bit em cada posicao.
  * Parametros: fluxoBrutoDeBits = fluxo codificado em inteiros de 32 bits.
  * Retorno: array contendo somente os bits validos da mensagem.
  *********************************************************************/
  private int[] converterFluxoBrutoParaArrayDeBits(int[] fluxoBrutoDeBits, int quantidadeDeBits) {
    int[] bits = new int[quantidadeDeBits];

    for (int i = 0; i < quantidadeDeBits; i++) {
      bits[i] = obterBitDoQuadro(fluxoBrutoDeBits, i);
    }

    return bits;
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

  /*********************************************************************
  * Metodo: obterBitDoQuadro
  * Funcao: obter um bit de uma determinada posicao.
  *********************************************************************/
  private int obterBitDoQuadro(int[] quadro, int indiceBit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    return (quadro[indiceDoInteiro] >>> deslocamento) & 1;
  } // Fim do metodo obterBitDoQuadro

  /*********************************************************************
  * Metodo: inserirBitNoQuadro
  * Funcao: inserir um bit em uma determinada posicao.
  *********************************************************************/
  private void inserirBitNoQuadro(int[] quadro, int indiceBit, int bit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    quadro[indiceDoInteiro] |= (bit & 1) << deslocamento;
  } // Fim do metodo inserirBitNoQuadro

} // Fim da classe CamadaFisicaTransmissora
