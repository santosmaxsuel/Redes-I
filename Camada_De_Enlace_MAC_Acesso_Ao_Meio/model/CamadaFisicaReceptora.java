/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 08/12/2026
* Nome.............: CamadaFisicaReceptora.java
* Funcao...........: Simular a camada fisica receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaFisicaReceptora {

  private int quantidadeDeBitsRecebidos = -1;
  private boolean erroDetectado;
  private int quantidadeDeBitsSemViolacao;

  /*********************************************************************
  * Metodo: camadaFisicaReceptora
  * Funcao: escolher a decodificacao e reconstruir o quadro recebido.
  * Parametros: fluxoBrutoDeBits = fluxo recebido do meio de comunicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaReceptora(int[] fluxoBrutoDeBits) {
    erroDetectado = false;
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();
    int tipoDeDecodificacao = ControllerInicial.getTipoDeCodificacao();
    int[] quadro = null;
    boolean sinalFisicoInvalido = false;

    // Verifica os sinais recebidos antes de decodificar
    if (quantidadeDeBitsRecebidos >= 0) {
      if (quantidadeDeBitsRecebidos == 0 || quantidadeDeBitsRecebidos > fluxoBrutoDeBits.length * 32) {
        erroDetectado = true;
        return;
      }

      if (tipoDeDecodificacao != 0 && tipoDeEnquadramento != 3) {
        if (quantidadeDeBitsRecebidos % 2 != 0) {
          erroDetectado = true;
          return;
        }

        for (int i = 0; i < quantidadeDeBitsRecebidos; i += 2) {
          int primeiro = obterBitDoQuadro(fluxoBrutoDeBits, i);
          int segundo = obterBitDoQuadro(fluxoBrutoDeBits, i + 1);

          if (primeiro == segundo) {
            sinalFisicoInvalido = true;
          }
        }
      }
    }

    if (tipoDeEnquadramento == 3) {
      int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

      if (tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1) {
        fluxoBrutoDeBits = verificarParidadeViolacaoCamadaFisica(fluxoBrutoDeBits);
        if (erroDetectado) {
          return;
        }

        // A decodificacao deve considerar somente os sinais sem os delimitadores
        quantidadeDeBitsRecebidos = quantidadeDeBitsSemViolacao;
      }
      else if (tipoDeControleDeErro == 2) {
        fluxoBrutoDeBits = violacaoCamadaFisicaReceptoraControleDeErroCRC(fluxoBrutoDeBits);

        if (erroDetectado) {
          return;
        }

        quantidadeDeBitsRecebidos = quantidadeDeBitsSemViolacao;
      }
      else if (tipoDeControleDeErro == 3) {
        fluxoBrutoDeBits = verificarHammingViolacaoCamadaFisica(fluxoBrutoDeBits);

        if (erroDetectado) {
          return;
        }

        quantidadeDeBitsRecebidos = quantidadeDeBitsSemViolacao;
      }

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

    if (quadro == null || quadro.length == 0) {
      erroDetectado = true;
      return;
    }
    CamadaEnlaceDadosReceptora camadaEnlaceDadosReceptora = new CamadaEnlaceDadosReceptora();

    if (quantidadeDeBitsRecebidos >= 0 && tipoDeEnquadramento != 3) {
      int quantidadeDeBitsDeEnlace = tipoDeDecodificacao == 0 ? quantidadeDeBitsRecebidos : quantidadeDeBitsRecebidos / 2;

      camadaEnlaceDadosReceptora.definirQuantidadeDeBitsValidos(quantidadeDeBitsDeEnlace);
    }

    camadaEnlaceDadosReceptora.definirSinalFisicoInvalido(sinalFisicoInvalido);
    new CamadaAcessoAoMeioReceptora(true, camadaEnlaceDadosReceptora::camadaEnlaceDadosReceptora)
        .camadaAcessoAoMeioReceptora(quadro);

    erroDetectado = camadaEnlaceDadosReceptora.isErroDetectado() || sinalFisicoInvalido;
  } // Fim do metodo camadaFisicaReceptora

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar a quantidade de sinais fisicos recebidos.
  * Parametros: quantidadeDeBits = quantidade de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsRecebidos = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: isErroDetectado
  * Funcao: informar se a verificacao dos dados encontrou um erro.
  * Parametros: nenhum.
  * Retorno: true quando foi detectado um erro.
  *********************************************************************/
  public boolean isErroDetectado() {
    return erroDetectado;
  } // Fim do metodo isErroDetectado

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
    int quantidadeDeBitsRecebidos = this.quantidadeDeBitsRecebidos >= 0 ? this.quantidadeDeBitsRecebidos : calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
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
    int quantidadeDeBitsRecebidos = this.quantidadeDeBitsRecebidos >= 0 ? this.quantidadeDeBitsRecebidos : calcularQuantidadeDeBitsFisicosValidos(fluxoBrutoDeBits);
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
  * Metodo: verificarParidadeViolacaoCamadaFisica
  * Funcao: verificar a paridade de cada quadro fisico delimitado por 11,
  *         retirando o bit de paridade antes do desenquadramento.
  * Parametros: fluxo = fluxo fisico compactado.
  * Retorno: fluxo ainda enquadrado, sem os bits de paridade.
  *********************************************************************/
  private int[] verificarParidadeViolacaoCamadaFisica(int[] fluxo) {
    int total = quantidadeDeBitsRecebidos;
    int tipo = ControllerInicial.getTipoDeControleDeErro();
    int[] semParidade = new int[fluxo.length];
    int origem = 0;
    int destino = 0;
    quantidadeDeBitsSemViolacao = 0;

    if (total <= 0) {
      erroDetectado = true;
      return null;
    }

    while (origem < total) {
      // Todo quadro deve comecar com o delimitador 11
      if (origem + 2 > total || obterBitDoQuadro(fluxo, origem) != 1 ||
          obterBitDoQuadro(fluxo, origem + 1) != 1) {
        erroDetectado = true;
        return null;
      }

      inserirBitNoQuadro(semParidade, destino++, 1);
      inserirBitNoQuadro(semParidade, destino++, 1);
      origem += 2;

      int paridade = tipo == 1 ? 1 : 0;
      int sinaisDeDados = 0;
      boolean fechouQuadro = false;

      while (origem + 2 <= total) {
        int primeiro = obterBitDoQuadro(fluxo, origem);
        int segundo = obterBitDoQuadro(fluxo, origem + 1);

        if (primeiro == 1 && segundo == 1) {
          // Fecha o quadro com 11 e le o bit de paridade em seguida
          if (sinaisDeDados == 0 || origem + 2 >= total) {
            erroDetectado = true;
            return null;
          }

          inserirBitNoQuadro(semParidade, destino++, 1);
          inserirBitNoQuadro(semParidade, destino++, 1);
          origem += 2;

          int paridadeRecebida = obterBitDoQuadro(fluxo, origem++);
          if (paridade != paridadeRecebida) {
            erroDetectado = true;
            return null;
          }

          fechouQuadro = true;
          break;
        }

        // Dados Manchester validos somente nas combinacoes 01 e 10
        if (primeiro == segundo || sinaisDeDados >= 48) {
          erroDetectado = true;
          return null;
        }

        inserirBitNoQuadro(semParidade, destino++, primeiro);
        inserirBitNoQuadro(semParidade, destino++, segundo);
        paridade ^= primeiro ^ segundo;
        sinaisDeDados += 2;
        origem += 2;
      }

      if (!fechouQuadro) {
        erroDetectado = true;
        return null;
      }

      quantidadeDeBitsSemViolacao += sinaisDeDados;
    }

    return semParidade;
  } // Fim do metodo verificarParidadeViolacaoCamadaFisica

  /*********************************************************************
  * Metodo: violacaoCamadaFisicaReceptoraControleDeErroCRC
  * Funcao: verificar o CRC-32 dos quadros fisicos e retirar os 32 bits
  *         de controle, preservando os delimitadores para o metodo
  *         original de desenquadramento.
  * Parametros: fluxo = bits fisicos recebidos.
  * Retorno: fluxo sem os bits de CRC, ou null quando houver erro.
  *********************************************************************/
  private int[] violacaoCamadaFisicaReceptoraControleDeErroCRC(int[] fluxo) {
    final int POLINOMIO = 0x04C11DB7;
    int total = quantidadeDeBitsRecebidos;

    if (fluxo == null || total <= 0 || total > fluxo.length * 32) {
      erroDetectado = true;
      return null;
    }

    int[] semCRC = new int[fluxo.length];
    int origem = 0;
    int destino = 0;

    quantidadeDeBitsSemViolacao = 0;

    while (origem < total) {
      int inicioDoQuadro = origem;

      // Verifica o delimitador inicial 11
      if (origem + 2 > total || obterBitDoQuadro(fluxo, origem) != 1 || obterBitDoQuadro(fluxo, origem + 1) != 1) {
        erroDetectado = true;
        return null;
      }

      inserirBitNoQuadro(semCRC, destino++, 1);
      inserirBitNoQuadro(semCRC, destino++, 1);

      origem += 2;

      int sinaisDeDados = 0;
      boolean encontrouFim = false;

      while (origem + 2 <= total) {
        int primeiro = obterBitDoQuadro(fluxo, origem);
        int segundo = obterBitDoQuadro(fluxo, origem + 1);

        if (primeiro == 1 && segundo == 1) {
          // Confere o tamanho e a existencia dos 32 bits de CRC
          if (sinaisDeDados == 0 || sinaisDeDados > 48 || sinaisDeDados % 16 != 0 || origem + 2 + 32 > total) {
            erroDetectado = true;
            return null;
          }

          inserirBitNoQuadro(semCRC, destino++, 1);
          inserirBitNoQuadro(semCRC, destino++, 1);

          origem += 2;

          // Divide o quadro completo, incluindo os 32 bits de CRC
          int resto = 0;

          for (int i = inicioDoQuadro; i < origem + 32; i++) {
            int bit = obterBitDoQuadro(fluxo, i);
            int maisSignificativo = (resto >>> 31) & 1;

            resto = (resto << 1) | bit;

            if (maisSignificativo == 1) {
              resto ^= POLINOMIO;
            }
          }

          if (resto != 0) {
            erroDetectado = true;
            return null;
          }

          origem += 32;

          quantidadeDeBitsSemViolacao += sinaisDeDados;
          encontrouFim = true;
          break;
        }

        // Os dados Manchester devem conter apenas pares 01 ou 10
        if (primeiro == segundo || sinaisDeDados >= 48) {
          erroDetectado = true;
          return null;
        }

        inserirBitNoQuadro(semCRC, destino++, primeiro);
        inserirBitNoQuadro(semCRC, destino++, segundo);

        origem += 2;
        sinaisDeDados += 2;
      }

      if (!encontrouFim) {
        erroDetectado = true;
        return null;
      }
    }

    return semCRC;
  } // Fim do metodo violacaoCamadaFisicaReceptoraControleDeErroCRC

  /*********************************************************************
  * Metodo: verificarHammingViolacaoCamadaFisica
  * Funcao: verificar Hamming em cada quadro fisico e retirar os bits
  *         de paridade antes de remover os delimitadores 11.
  * Parametros: fluxo = sinais fisicos recebidos com Hamming.
  * Retorno: fluxo fisico sem Hamming, ou null se houver erro.
  *********************************************************************/
  private int[] verificarHammingViolacaoCamadaFisica(int[] fluxo) {
    int total = quantidadeDeBitsRecebidos;

    if (fluxo == null || total <= 0 || total > fluxo.length * 32) {
      erroDetectado = true;
      return null;
    }

    int[] semHamming = new int[fluxo.length];
    int origem = 0;
    int destino = 0;

    quantidadeDeBitsSemViolacao = 0;

    while (origem < total) {
      int restantes = total - origem;
      int tamanho = Math.min(58, restantes);

      if (tamanho != 25 && tamanho != 42 && tamanho != 58) {
        erroDetectado = true;
        return null;
      }

      int paridades = tamanho == 25 ? 5 : 6;
      int dados = tamanho - paridades;
      int sindrome = 0;

      for (int posicaoParidade = 1;
          posicaoParidade <= tamanho;
          posicaoParidade *= 2) {

        int paridade = 0;

        for (int posicao = 1; posicao <= tamanho; posicao++) {
          if ((posicao & posicaoParidade) != 0) {
            paridade ^= obterBitDoQuadro(fluxo, origem + posicao - 1);
          }
        }

        if (paridade != 0) {
          sindrome |= posicaoParidade;
        }
      }

      if (sindrome != 0) {
        erroDetectado = true;
        return null;
      }

      int inicioDoQuadro = destino;

      for (int posicao = 1; posicao <= tamanho; posicao++) {
        if ((posicao & (posicao - 1)) != 0) {
          int bit = obterBitDoQuadro(fluxo, origem + posicao - 1);

          inserirBitNoQuadro(semHamming, destino++, bit);
        }
      }

      if (obterBitDoQuadro(semHamming, inicioDoQuadro) != 1 || obterBitDoQuadro(semHamming, inicioDoQuadro + 1) != 1 || obterBitDoQuadro(semHamming, destino - 2) != 1 || obterBitDoQuadro(semHamming, destino - 1) != 1) {
        erroDetectado = true;
        return null;
      }

      for (int i = inicioDoQuadro + 2; i < destino - 2; i += 2) {
        if (obterBitDoQuadro(semHamming, i) == obterBitDoQuadro(semHamming, i + 1)) {
          erroDetectado = true;
          return null;
        }
      }

      quantidadeDeBitsSemViolacao += dados - 4;
      origem += tamanho;
    }

    int[] resultado = new int[(destino + 31) / 32];

    for (int i = 0; i < resultado.length; i++) {
      resultado[i] = semHamming[i];
    }

    return resultado;
  } // Fim do metodo verificarHammingViolacaoCamadaFisica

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


} // Fim da classe CamadaFisicaReceptora
