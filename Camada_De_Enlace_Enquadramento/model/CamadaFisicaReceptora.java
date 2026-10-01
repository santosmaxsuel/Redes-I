/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 01/10/2026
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
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits, int quantidadeDeBitsRecebidos) {
    int tipoDeDecodificacao = ControllerInicial.getTipoDeCodificacao();
    int[] quadro = null;

    switch (tipoDeDecodificacao) {
      case 0:
        quadro = camadaFisicaReceptoraDecodificacaoBinaria(fluxoBrutoDeBits);
        break;
      case 1:
        quadro = camadaFisicaReceptoraDecodificacaoManchester(fluxoBrutoDeBits, quantidadeDeBitsRecebidos);
        break;
      case 2:
        quadro = camadaFisicaReceptoraDecodificacaoManchesterDiferencial(fluxoBrutoDeBits, quantidadeDeBitsRecebidos);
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
  public int[] camadaFisicaReceptoraDecodificacaoManchester(int[] fluxoBrutoDeBits, int quantidadeDeBitsRecebidos) {
    int quantidadeDeBitsOriginais = quantidadeDeBitsRecebidos / 2;
    int quantidadeDeInteiros = quantidadeDeBitsOriginais / 32;

    if (quantidadeDeBitsOriginais % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadro = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeBitsOriginais; i++) {
      int bit = obterBitDoQuadro(fluxoBrutoDeBits, i * 2);

      inserirBitNoQuadro(quadro, i, bit);
    }

    return quadro;
  } // Fim do metodo camadaFisicaReceptoraDecodificacaoManchester

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraDecodificacaoManchesterDiferencial
  * Funcao: decodificar o fluxo utilizando codificacao Manchester diferencial.
  * Parametros: fluxoBrutoDeBits = fluxo de bits recebido.
  * Retorno: quadro decodificado.
  *********************************************************************/
  public int[] camadaFisicaReceptoraDecodificacaoManchesterDiferencial(int[] fluxoBrutoDeBits, int quantidadeDeBitsRecebidos) {
    int quantidadeDeBitsOriginais = quantidadeDeBitsRecebidos / 2;
    int quantidadeDeInteiros = quantidadeDeBitsOriginais / 32;

    if (quantidadeDeBitsOriginais % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadro = new int[quantidadeDeInteiros];

    int sinalAnterior = 1;

    for (int i = 0; i < quantidadeDeBitsOriginais; i++) {
      int primeiroSinal = obterBitDoQuadro(fluxoBrutoDeBits, i * 2);
      int bit;

      if (primeiroSinal == sinalAnterior) {
        bit = 1;
        sinalAnterior = 1 - sinalAnterior;
      }
      else {
        bit = 0;
      }

      inserirBitNoQuadro(quadro, i, bit);
    }

    return quadro;
  } // Fim do metodo camadaFisicaReceptoraDecodificacaoManchesterDiferencial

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

} // Fim da classe CamadaFisicaReceptora
