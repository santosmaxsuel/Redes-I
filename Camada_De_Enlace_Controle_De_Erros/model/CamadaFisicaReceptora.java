/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/10/2026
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
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();
    int tipoDeDecodificacao = ControllerInicial.getTipoDeCodificacao();
    int[] quadro = null;

    if (tipoDeEnquadramento == 3) {
      fluxoBrutoDeBits = desenquadramentoViolacaoCamadaFisica(fluxoBrutoDeBits);
    }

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
    int quantidadeDeBitsRecebidos = calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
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
  public int[] camadaFisicaReceptoraDecodificacaoManchesterDiferencial(int[] fluxoBrutoDeBits) {
    int quantidadeDeBitsRecebidos = calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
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

  /*********************************************************************
  * Metodo: desenquadramentoViolacaoCamadaFisica
  * Funcao: remover os pares invalidos 11 utilizados para delimitar
  *         os quadros antes da decodificacao fisica.
  * Parametros: fluxoBrutoDeBits = fluxo recebido.
  * Retorno: fluxo fisico sem os delimitadores.
  *********************************************************************/
  private int[] desenquadramentoViolacaoCamadaFisica(int[] fluxoBrutoDeBits) {
    int quantidadeTotalDeBits = fluxoBrutoDeBits.length * 32;
    int[] fluxoDesenquadrado = new int[fluxoBrutoDeBits.length];
    int indiceDestino = 0;

    for (int indiceOrigem = 0; (indiceOrigem + 1) < quantidadeTotalDeBits; indiceOrigem+=2) {
      int primeiroBit = obterBitDoQuadro(fluxoBrutoDeBits, indiceOrigem);
      int segundoBit = obterBitDoQuadro(fluxoBrutoDeBits, indiceOrigem + 1);

      // 00 nao pertence ao fluxo valido
      if (primeiroBit == 0 & segundoBit == 0) {
        break;
      }

      // 11 violacao utilizada como delimitador (nao copia para a decodificacao)
      if (primeiroBit == 1 & segundoBit == 1) {
        continue;
      }

      // 01 ou 10 simbolos Manchester normal
      inserirBitNoQuadro(fluxoDesenquadrado, indiceDestino, primeiroBit);

      indiceDestino++;

      inserirBitNoQuadro(fluxoDesenquadrado, indiceDestino, segundoBit);

      indiceDestino++;
    }

    int quantidadeDeInteiros = indiceDestino / 32;

    if (indiceDestino % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] resultado = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeInteiros; i++) {
      resultado[i] = fluxoDesenquadrado[i];
    }

    return resultado;
  } // Fim do metodo desenquadramentoViolacaoCamadaFisica

  /*********************************************************************
  * Metodo: calcularQuantidadeDeBitsFisicosValidos
  * Funcao: descobrir quantos bits fisicos realmente fazem parte
  *         da transmissao, ignorando o preenchimento do ultimo int.
  * Parametros: fluxo = fluxo fisico recebido.
  * Retorno: quantidade de bits fisicos validos.
  *********************************************************************/
  private int calcularQuantidadeDeBitsFisicosValidos(int[] fluxo) {
    int quantidadeTotalDeBits = fluxo.length * 32;
    int quantidadeDeBitsValidos = 0;

    for (int i = 0; (i + 1) < quantidadeTotalDeBits; i += 2) {
      int primeiroBit = obterBitDoQuadro(fluxo, i);

      int segundoBit = obterBitDoQuadro(fluxo, i + 1);

      if (primeiroBit == 0 && segundoBit == 0) {
        break;
      }

      quantidadeDeBitsValidos += 2;
    }

    return quantidadeDeBitsValidos;
  } // Fim do metodo calcularQuantidadeDeBitsFisicosValidos

  /*********************************************************************
  * Metodo: camadaFisicaReceptoraComParidade
  * Funcao: encaminhar o fluxo binario para verificacao de paridade.
  * Parametros: fluxo = bits recebidos;
  * quantidadeDeBits = tamanho real do fluxo.
  * Retorno: true se houve erro de paridade.
  *********************************************************************/
  public boolean camadaFisicaReceptoraComParidade(int[] fluxo, int quantidadeDeBits) {
    CamadaEnlaceDadosReceptora enlace = new CamadaEnlaceDadosReceptora();

    enlace.camadaEnlaceDadosReceptoraComParidade(fluxo, quantidadeDeBits);

    return enlace.isErroDetectado();
  } // Fim do metodo camadaFisicaReceptoraComParidade

} // Fim da classe CamadaFisicaReceptora
