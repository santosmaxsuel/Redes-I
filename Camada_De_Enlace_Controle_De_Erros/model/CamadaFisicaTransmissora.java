/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 04/10/2026
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Simular a camada fisica transmissora.
*********************************************************************/

package model;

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
    int quantidadeDeBits = calcularQuantidadeDeBitsValidos(quadro);
    int tipoDeCodificacao = ControllerInicial.getTipoDeCodificacao();
    int[] fluxoBrutoDeBits = null;
    int quantidadeDeBitsCodificados = 0;

    switch (tipoDeCodificacao) {
      case 0:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoBinaria(quadro);
        quantidadeDeBitsCodificados = quantidadeDeBits;
        break;

      case 1:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchester(quadro);
        quantidadeDeBitsCodificados = quantidadeDeBits * 2;
        break;

      case 2:
        fluxoBrutoDeBits = camadaFisicaTransmissoraCodificacaoManchesterDiferencial(quadro);
        quantidadeDeBitsCodificados = quantidadeDeBits * 2;
        break;
    }

    if (ControllerInicial.getTipoDeEnquadramento() == 3) {
      fluxoBrutoDeBits = enquadramentoViolacaoCamadaFisica(fluxoBrutoDeBits);
      quantidadeDeBitsCodificados = calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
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
  * Metodo: camadaFisicaTransmissora (sobrecarga)
  * Funcao: transmitir os bits validos utilizando codificacao binaria.
  * Parametros: quadro = fluxo compactado;
  * quantidadeDeBits = quantidade de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaTransmissora(int[] quadro, int quantidadeDeBits) {
    int[] fluxoDeBits = converterFluxoBrutoParaArrayDeBits(quadro, quantidadeDeBits);

    char[] fluxoDeSinais = converterBitsParaSinais(fluxoDeBits);

    ControllerPrincipal.atualizarFluxoDeBits(converterFluxoDeBitsParaTexto(fluxoDeBits));
    MeioDeComunicacao meio = new MeioDeComunicacao();

    meio.meioDeComunicacao(quadro, fluxoDeBits, fluxoDeSinais);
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
  public int[] camadaFisicaTransmissoraCodificacaoManchester(int[] quadro) {
    int quantidadeDeBits = calcularQuantidadeDeBitsValidos(quadro);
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
  public int[] camadaFisicaTransmissoraCodificacaoManchesterDiferencial(int[] quadro) {
    int quantidadeDeBits = calcularQuantidadeDeBitsValidos(quadro);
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

  /*********************************************************************
  * Metodo: calcularQuantidadeDeBitsValidos
  * Funcao: descobrir quantos bits validos existem no quadro.
  *********************************************************************/
  private int calcularQuantidadeDeBitsValidos(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    if (tipoDeEnquadramento == 2) {
      final int FLAG = 0x7E;

      int quantidadeTotalDeBits = quadro.length * 32;
      int fimDaUltimaFlag = 0;

      for (int i = 0; i <= quantidadeTotalDeBits - 8; i++) {
        boolean encontrouFlag = true;

        for (int j = 0; j < 8; j++) {
          int bitDoQuadro = obterBitDoQuadro(quadro, i + j);
          int bitDaFlag = (FLAG >>> (7 - j)) & 1;

          if (bitDoQuadro != bitDaFlag) {
            encontrouFlag = false;
            break;
          }
        }

        if (encontrouFlag) {
          fimDaUltimaFlag =
          i + 8;
        }
      }

      return fimDaUltimaFlag;
    }

    int quantidadeDeBits = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = 0; j < 4; j++) {
        int deslocamento = 24 - (j * 8);
        int valor = (quadro[i] >>> deslocamento) & 255;

        if (valor == 0) {
          return quantidadeDeBits;
        }

        quantidadeDeBits += 8;
      }
    }

    return quantidadeDeBits;
  } // Fim do metodo calcularQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: enquadramentoViolacaoCamadaFisica
  * Funcao: inserir o par invalido 11 no inicio e no fim de cada
  *         quadro fisico.
  *         Cada quadro possui ate 48 bits fisicos, correspondentes
  *         a 24 bits originais codificados em Manchester.
  * Parametros: fluxoBrutoDeBits = fluxo ja codificado fisicamente.
  * Retorno: fluxo enquadrado com as violacoes.
  *********************************************************************/
  private int[] enquadramentoViolacaoCamadaFisica(int[] fluxoBrutoDeBits) {
    final int BITS_FISICOS_POR_QUADRO = 48;
    
    int quantidadeDeBits = calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
    int quantidadeDeQuadros = quantidadeDeBits / BITS_FISICOS_POR_QUADRO;

    if (quantidadeDeBits % BITS_FISICOS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int quantidadeDeBitsEnquadrados = quantidadeDeBits + (quantidadeDeQuadros * 4);
    int quantidadeDeInteiros = quantidadeDeBitsEnquadrados / 32;

    if (quantidadeDeBitsEnquadrados % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] fluxoEnquadrado = new int[quantidadeDeInteiros];
    int indiceOrigem = 0;
    int indiceDestino = 0;

    // Violacao de inicio - 11
    for (int numeroDoQuadro = 0; numeroDoQuadro < quantidadeDeQuadros; numeroDoQuadro++) {
      inserirBitNoQuadro(fluxoEnquadrado, indiceDestino, 1);

      indiceDestino++;

      inserirBitNoQuadro(fluxoEnquadrado, indiceDestino, 1);

      indiceDestino++;

      int bitsRestantes = quantidadeDeBits - indiceOrigem;
      int bitsNesteQuadro = Math.min(BITS_FISICOS_POR_QUADRO, bitsRestantes);

      for (int i = 0; i < bitsNesteQuadro; i++) {
        int bit = obterBitDoQuadro(fluxoBrutoDeBits, indiceOrigem);

        inserirBitNoQuadro(fluxoEnquadrado, indiceDestino, bit);

        indiceOrigem++;
        indiceDestino++;
      }

      // Violacao de fim - 11
      inserirBitNoQuadro(fluxoEnquadrado, indiceDestino, 1);

      indiceDestino++;

      inserirBitNoQuadro(fluxoEnquadrado, indiceDestino, 1);

      indiceDestino++;
    }

    return fluxoEnquadrado;
  } // Fim do metodo enquadramentoViolacaoCamadaFisica

  /*********************************************************************
  * Metodo: calcularQuantidadeDeBitsFisicosValidos
  * Funcao: descobrir quantos bits validos existem em um fluxo
  *         Manchester ou Manchester Diferencial.
  * Parametros: fluxo = fluxo fisico.
  * Retorno: quantidade de bits validos.
  *********************************************************************/
  private int calcularQuantidadeDeBitsFisicosValidos(int[] fluxo) {
    int quantidadeTotalDeBits = fluxo.length * 32;
    int quantidadeDeBitsValidos = 0;

    for (int i = 0; (i + 1) < quantidadeTotalDeBits; i+=2) {
      int primeiroBit = obterBitDoQuadro(fluxo, i);
      int segundoBit = obterBitDoQuadro(fluxo, i + 1);

      /*
       * 01 = valido
       * 10 = valido
       * 11 = valido como delimitador (violacao)
       * 00 = fim dos dados validos (preenchimento)
      */
      if (primeiroBit == 0 & segundoBit == 0) {
        break;
      }

      quantidadeDeBitsValidos += 2;
    }

    return quantidadeDeBitsValidos;
  } // Fim do metodo calcularQuantidadeDeBitsFisicosValidos

} // Fim da classe CamadaFisicaTransmissora
