/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 01/11/2026
* Nome.............: CamadaFisicaTransmissora.java
* Funcao...........: Simular a camada fisica transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;
import controller.ControllerPrincipal;

public class CamadaFisicaTransmissora {

  private int quantidadeDeBitsInformada = -1;
  private int quantidadeDeBitsAntesDaViolacao;
  private int quantidadeDeBitsAposAViolacao;
  private int[] tamanhosDosQuadros;

  /*********************************************************************
  * Metodo: camadaFisicaTransmissora
  * Funcao: escolher a codificacao e gerar o fluxo bruto de bits.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaFisicaTransmissora(int[] quadro) {
    int quantidadeDeBits = quantidadeDeBitsInformada >= 0 ? quantidadeDeBitsInformada : calcularQuantidadeDeBitsValidos(quadro);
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
      // A violacao e colocada apos a codificacao Manchester
      quantidadeDeBitsAntesDaViolacao = quantidadeDeBitsCodificados;
      fluxoBrutoDeBits = enquadramentoViolacaoCamadaFisica(fluxoBrutoDeBits);
      quantidadeDeBitsCodificados = quantidadeDeBitsAposAViolacao;
    }

    // Array com um bit em cada posicao: 0 ou 1.
    int[] fluxoDeBits = converterFluxoBrutoParaArrayDeBits(fluxoBrutoDeBits, quantidadeDeBitsCodificados);

    // A transmissao Stop-and-Wait ocorre em uma thread separada
    String textoDoFluxo = converterFluxoDeBitsParaTexto(fluxoDeBits);
    javafx.application.Platform.runLater(() ->  ControllerPrincipal.atualizarFluxoDeBits(textoDoFluxo));

    MeioDeComunicacao meioDeComunicacao = new MeioDeComunicacao();
    meioDeComunicacao.definirQuantidadeDeBitsValidos(quantidadeDeBitsCodificados);

    if (ControllerInicial.getTipoDeEnquadramento() == 3) {
      meioDeComunicacao.definirTamanhosDosQuadros(calcularTamanhosDaViolacao());
    }
    else if (tamanhosDosQuadros != null) {
      int multiplicador = tipoDeCodificacao == 0 ? 1 : 2;
      int[] tamanhosFisicos = new int[tamanhosDosQuadros.length];

      for (int i = 0; i < tamanhosFisicos.length; i++) {
        tamanhosFisicos[i] = tamanhosDosQuadros[i] * multiplicador;
      }
      
      meioDeComunicacao.definirTamanhosDosQuadros(tamanhosFisicos);
    }
    
    meioDeComunicacao.meioDeComunicacao(fluxoBrutoDeBits);
  } // Fim do metodo camadaFisicaTransmissora

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar quantos bits foram fornecidos pela camada de enlace.
  * Parametros: quantidadeDeBits = quantidade de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsInformada = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: definirTamanhosDosQuadros
  * Funcao: receber os limites dos quadros da camada de enlace.
  * Parametros: tamanhos = quantidade de bits validos de cada quadro.
  * Retorno: void.
  *********************************************************************/
  public void definirTamanhosDosQuadros(int[] tamanhos) {
    tamanhosDosQuadros = tamanhos;
  } // Fim do metodo definirTamanhosDosQuadros

  /*********************************************************************
  * Metodo: calcularTamanhosDaViolacao
  * Funcao: calcular os tamanhos dos quadros fisicos ja protegidos.
  * Parametros: nenhum.
  * Retorno: tamanhos dos quadros em bits.
  *********************************************************************/
  private int[] calcularTamanhosDaViolacao() {
    int quadros = (quantidadeDeBitsAntesDaViolacao + 47) / 48;
    int[] tamanhos = new int[quadros];
    int tipo = ControllerInicial.getTipoDeControleDeErro();

    for (int i = 0; i < quadros; i++) {
      int dados = Math.min(48, quantidadeDeBitsAntesDaViolacao - i * 48) + 4;

      if (tipo == 0 || tipo == 1) {
        tamanhos[i] = dados + 1;
      }
      else if (tipo == 2) {
        tamanhos[i] = dados + 32;
      }
      else {
        int paridades = 0;
      
        while ((1L << paridades) < dados + paridades + 1) {
          paridades++;
        }
      
        tamanhos[i] = dados + paridades;
      }
    }

    return tamanhos;
  } // Fim do metodo calcularTamanhosDaViolacao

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
    int quantidadeDeBits = quantidadeDeBitsInformada >= 0 ? quantidadeDeBitsInformada : calcularQuantidadeDeBitsValidos(quadro);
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
    int quantidadeDeBits = quantidadeDeBitsInformada >= 0 ? quantidadeDeBitsInformada : calcularQuantidadeDeBitsValidos(quadro);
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
  * Funcao: inserir os delimitadores 11 e o controle de erro escolhido
  *         ao final de cada quadro fisico.
  * Parametros: fluxoBrutoDeBits = sinais ja codificados em Manchester.
  * Retorno: fluxo fisico enquadrado e protegido.
  *********************************************************************/
  private int[] enquadramentoViolacaoCamadaFisica(int[] fluxoBrutoDeBits) {
    final int BITS_FISICOS_POR_QUADRO = 48;

    int quantidadeDeBits = quantidadeDeBitsAntesDaViolacao;
    int quantidadeDeQuadros = (quantidadeDeBits + 47) / BITS_FISICOS_POR_QUADRO;
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

    boolean usarParidade = tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1;
    boolean usarCRC = tipoDeControleDeErro == 2;
    boolean usarHamming = tipoDeControleDeErro == 3;

    int bitsAdicionaisPorQuadro = usarCRC ? 36 : (usarParidade ? 5 : 4);

    quantidadeDeBitsAposAViolacao = quantidadeDeBits + quantidadeDeQuadros * bitsAdicionaisPorQuadro;

    int[] fluxoEnquadrado = new int[(quantidadeDeBitsAposAViolacao + 31) / 32];
    int origem = 0;
    int destino = 0;

    for (int numeroDoQuadro = 0; numeroDoQuadro < quantidadeDeQuadros; numeroDoQuadro++) {
      int inicioDoQuadro = destino;
      int paridade = tipoDeControleDeErro == 1 ? 1 : 0;

      // Inicio do quadro: violacao 11
      inserirBitNoQuadro(fluxoEnquadrado, destino++, 1);
      inserirBitNoQuadro(fluxoEnquadrado, destino++, 1);

      int bitsNesteQuadro = Math.min(BITS_FISICOS_POR_QUADRO, quantidadeDeBits - origem);

      for (int i = 0; i < bitsNesteQuadro; i++) {
        int bit = obterBitDoQuadro(fluxoBrutoDeBits, origem++);

        inserirBitNoQuadro(fluxoEnquadrado, destino++, bit);
        paridade ^= bit;
      }

      // Fim do quadro: violacao 11
      inserirBitNoQuadro(fluxoEnquadrado, destino++, 1);
      inserirBitNoQuadro(fluxoEnquadrado, destino++, 1);

      if (usarParidade) {
        inserirBitNoQuadro(fluxoEnquadrado, destino++, paridade);
      }
      else if (usarCRC) {
        int resto = calcularRestoCRC32Fisico(fluxoEnquadrado, inicioDoQuadro, destino);

        for (int deslocamento = 31; deslocamento >= 0; deslocamento--) {
          int bit = (resto >>> deslocamento) & 1;

          inserirBitNoQuadro(fluxoEnquadrado, destino++, bit);
        }
      }
    }

    if (usarHamming) {
      return adicionarHammingAosQuadrosFisicos(fluxoEnquadrado, quantidadeDeBits);
    }

    return fluxoEnquadrado;
  } // Fim do metodo enquadramentoViolacaoCamadaFisica

  /*********************************************************************
  * Metodo: adicionarHammingAosQuadrosFisicos
  * Funcao: inserir paridades de Hamming em cada quadro fisico com 11.
  * Parametros: fluxo = quadros fisicos com delimitadores;
  * quantidadeDeSinais = total de bits Manchester sem delimitadores.
  * Retorno: fluxo fisico com os bits de Hamming intercalados.
  *********************************************************************/
  private int[] adicionarHammingAosQuadrosFisicos(int[] fluxo, int quantidadeDeSinais) {
    final int SINAIS_POR_QUADRO = 48;

    int quantidadeDeQuadros = (quantidadeDeSinais + 47) / SINAIS_POR_QUADRO;
    int totalDeBits = quantidadeDeBitsAposAViolacao;

    // Calcula o espaco adicional para os bits de paridade
    for (int i = 0; i < quantidadeDeQuadros; i++) {
      int dados = Math.min(SINAIS_POR_QUADRO, quantidadeDeSinais - i * 48) + 4;
      int paridades = 0;

      while ((1L << paridades) < dados + paridades + 1) {
        paridades++;
      }

      totalDeBits += paridades;
    }

    int[] protegido = new int[(totalDeBits + 31) / 32];

    int origem = 0;
    int destino = 0;

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      int dados = Math.min(SINAIS_POR_QUADRO, quantidadeDeSinais - i * 48) + 4;
      int paridades = 0;

      while ((1L << paridades) < dados + paridades + 1) {
        paridades++;
      }

      int tamanho = dados + paridades;
      int inicio = destino;

      // Reserva as potencias de 2 para as paridades
      for (int posicao = 1; posicao <= tamanho; posicao++) {
        if ((posicao & (posicao - 1)) != 0) {
          int bit = obterBitDoQuadro(fluxo, origem++);
          inserirBitNoQuadro(protegido, destino, bit);
        }

        destino++;
      }

      // Calcula as paridades por XOR
      for (int posicaoParidade = 1; posicaoParidade <= tamanho; posicaoParidade *= 2) {
        int paridade = 0;

        for (int posicao = 1; posicao <= tamanho; posicao++) {
          if ((posicao & posicaoParidade) != 0) {
            paridade ^= obterBitDoQuadro(protegido, inicio + posicao - 1);
          }
        }

        inserirBitNoQuadro(
            protegido, inicio + posicaoParidade - 1, paridade);
      }
    }

    quantidadeDeBitsAposAViolacao = totalDeBits;

    return protegido;
  } // Fim do metodo adicionarHammingAosQuadrosFisicos

  /*********************************************************************
  * Metodo: calcularRestoCRC32Fisico
  * Funcao: calcular o CRC-32 IEEE 802 por divisao binaria modulo 2.
  * Parametros: fluxo = bits fisicos; inicio = inicio do quadro;
  * fim = primeira posicao apos o delimitador final.
  * Retorno: resto CRC de 32 bits.
  *********************************************************************/
  private int calcularRestoCRC32Fisico(int[] fluxo, int inicio, int fim) {
    final int POLINOMIO = 0x04C11DB7; // 100000100110000010001110110110111
    int resto = 0;

    // Processa os bits do quadro fisico delimitado
    for (int i = inicio; i < fim; i++) {
      int bit = obterBitDoQuadro(fluxo, i);
      int maisSignificativo = (resto >>> 31) & 1;

      resto = (resto << 1) | bit;

      if (maisSignificativo == 1) {
        resto ^= POLINOMIO;
      }
    }

    // Acrescenta 32 zeros somente no calculo
    for (int i = 0; i < 32; i++) {
      int maisSignificativo = (resto >>> 31) & 1;

      resto <<= 1;

      if (maisSignificativo == 1) {
        resto ^= POLINOMIO;
      }
    }

    return resto;
  } // Fim do metodo calcularRestoCRC32Fisico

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
