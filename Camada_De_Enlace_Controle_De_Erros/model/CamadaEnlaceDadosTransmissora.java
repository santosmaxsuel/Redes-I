/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 28
/10/2026
* Nome.............: CamadaEnlaceDadosTransmissora.java
* Funcao...........: Simular a camada de enlace de dados transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosTransmissora {

  private int[] quadroComControleDeErro;
  private int quantidadeDeBitsComControleDeErro;

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: executar as funcoes da camada de enlace transmissora
  *         e encaminhar o quadro para a camada fisica.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissora(int[] quadro) {
    int[] quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramento(quadro);

    camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadrado);
    camadaEnlaceDadosTransmissoraControleDeFluxo(quadroEnquadrado);

    CamadaFisicaTransmissora camadaFisicaTransmissora = new CamadaFisicaTransmissora();

    int tipo = ControllerInicial.getTipoDeControleDeErro();

    if (ControllerInicial.getTipoDeEnquadramento() == 0 && ControllerInicial.getTipoDeCodificacao() == 0 && (tipo == 0 || tipo == 1)) {
      camadaFisicaTransmissora.camadaFisicaTransmissora(quadroComControleDeErro, quantidadeDeBitsComControleDeErro);
    }
    else {
      camadaFisicaTransmissora.camadaFisicaTransmissora(quadroEnquadrado);
    }
  } // Fim do metodo camadaEnlaceDadosTransmissora

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramento
  * Funcao: escolher o algoritmo de enquadramento.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  public int[] camadaEnlaceDadosTransmissoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();
    int[] quadroEnquadrado = null;

    switch (tipoDeEnquadramento) {

      case 0:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroEnquadrado = quadro;
        break;

    }

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramento

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres
  * Funcao: realizar enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    final int MAXIMO_DADOS_POR_QUADRO = 3;
    int quantidadeDeCaracteres = contarCaracteres(quadro);
    int quantidadeDeQuadros = quantidadeDeCaracteres / MAXIMO_DADOS_POR_QUADRO;

    if (quantidadeDeCaracteres % MAXIMO_DADOS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int[] quadroEnquadrado = new int[quantidadeDeQuadros];
    int indiceCaractere = 0;

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      int caracteresRestantes = quantidadeDeCaracteres - indiceCaractere;
      int quantidadeDeDados = Math.min(MAXIMO_DADOS_POR_QUADRO, caracteresRestantes);
      int valorContagem = quantidadeDeDados + 1;
      
      quadroEnquadrado[i] |= valorContagem << 24;

      for (int j = 0; j < quantidadeDeDados; j++) {
        int caractere = obterCaractere(quadro, indiceCaractere);
        int deslocamento = 16 - (j * 8);

        quadroEnquadrado[i] |= caractere << deslocamento;
        indiceCaractere++;
      }
    }

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres

  /*********************************************************************
  * Metodo: contarCaracteres
  * Funcao: contar quantos caracteres validos existem no quadro.
  * Parametros: quadro = quadro recebido da aplicacao.
  * Retorno: quantidade de caracteres.
  *********************************************************************/
  private int contarCaracteres(int[] quadro) {
    int quantidade = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = 0; j < 4; j++) {
        int deslocamento = 24 - (j * 8);
        int caractere = (quadro[i] >>> deslocamento) & 255;

        if (caractere == 0) {
          return quantidade;
        }

        quantidade++;
      }
    }

    return quantidade;
  } // Fim do metodo contarCaracteres

  /*********************************************************************
  * Metodo: obterCaractere
  * Funcao: obter um caractere especifico armazenado no quadro.
  * Parametros: quadro = quadro original;
  * indiceCaractere = posicao do caractere desejado.
  * Retorno: valor do caractere.
  *********************************************************************/
  private int obterCaractere(int[] quadro, int indiceCaractere) {
    int indiceDoInteiro = indiceCaractere / 4;
    int posicaoNoInteiro = indiceCaractere % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    return (quadro[indiceDoInteiro] >>> deslocamento) & 255;
  } // Fim do metodo obterCaractere

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes
  * Funcao: enquadrar os dados utilizando insercao de bytes.
  *         Utiliza FLAG para delimitar os quadros e ESCAPE quando
  *         um dado for igual a FLAG ou ao proprio ESCAPE.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    final int DADOS_POR_QUADRO = 3;
    final int FLAG = 'F';
    final int ESCAPE = '|';

    int quantidadeDeCaracteres = contarCaracteres(quadro);
    int quantidadeDeQuadros = quantidadeDeCaracteres / DADOS_POR_QUADRO;

    if (quantidadeDeCaracteres % DADOS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int quantidadeDeEscapes = 0;

    for (int i = 0; i < quantidadeDeCaracteres; i++) {
      int caractere = obterCaractere(quadro, i);
      
      if (caractere == FLAG || caractere == ESCAPE) {
        quantidadeDeEscapes++;
      }
    }

    int quantidadeDeBytes = quantidadeDeCaracteres + quantidadeDeEscapes + (quantidadeDeQuadros * 2);
    int quantidadeDeInteiros = quantidadeDeBytes / 4;

    if (quantidadeDeBytes % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadroEnquadrado = new int[quantidadeDeInteiros];
    int indiceCaractere = 0;
    int indiceByteSaida = 0;

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, FLAG);

      indiceByteSaida++;
      int caracteresRestantes = quantidadeDeCaracteres - indiceCaractere;
      int quantidadeDeDados = Math.min(DADOS_POR_QUADRO, caracteresRestantes);

      for (int j = 0; j < quantidadeDeDados; j++) {
        int caractere = obterCaractere(quadro, indiceCaractere);

        if (caractere == FLAG || caractere == ESCAPE) {
          inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, ESCAPE);

          indiceByteSaida++;
        }

        inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, caractere);

        indiceByteSaida++;
        indiceCaractere++;
      }

      inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, FLAG);
      
      indiceByteSaida++;
    }

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes

  /*********************************************************************
  * Metodo: inserirByteNoQuadro
  * Funcao: inserir um valor de 8 bits em uma determinada posicao
  *         do quadro.
  * Parametros: quadro = quadro de destino;
  * indiceByte = posicao do grupo de 8 bits;
  * valor = valor que sera inserido.
  * Retorno: void.
  *********************************************************************/
  private void inserirByteNoQuadro(int[] quadro, int indiceByte, int valor) {
    int indiceDoInteiro = indiceByte / 4;
    int posicaoNoInteiro = indiceByte % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    quadro[indiceDoInteiro] |= (valor & 255) << deslocamento;
  } // Fim do metodo inserirByteNoQuadro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits
  * Funcao: realizar enquadramento por insercao de bits.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(int[] quadro) {
    final int FLAG = 0x7E; // 01111110 -> ~
    final int BITS_POR_QUADRO = 24;

    int quantidadeDeCaracteres = contarCaracteres(quadro);
    int quantidadeDeBits = quantidadeDeCaracteres * 8;
    int quantidadeDeQuadros = quantidadeDeBits / BITS_POR_QUADRO;

    if (quantidadeDeBits % BITS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int quantidadeMaximaDeBits = quantidadeDeQuadros * 44;
    int quantidadeDeInteiros = quantidadeMaximaDeBits / 32;

    if (quantidadeMaximaDeBits % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadroEnquadrado = new int[quantidadeDeInteiros];
    int indiceBitOriginal = 0;
    int indiceBitEnquadrado = 0;
    
    for (int numeroDoQuadro = 0; numeroDoQuadro < quantidadeDeQuadros; numeroDoQuadro++) {
      indiceBitEnquadrado = inserirFlag(quadroEnquadrado, indiceBitEnquadrado, FLAG);
      
      int bitsRestantes = quantidadeDeBits - indiceBitOriginal;
      int bitsNesteQuadro = Math.min(BITS_POR_QUADRO, bitsRestantes);
      int quantidadeDeUns = 0;
    
      for (int i = 0; i < bitsNesteQuadro; i++) {
        int bit = obterBitDoQuadro(quadro, indiceBitOriginal);
        inserirBitNoQuadro(quadroEnquadrado, indiceBitEnquadrado, bit);

        indiceBitOriginal++;
        indiceBitEnquadrado++;

        if (bit == 1) {
          quantidadeDeUns++;

          if (quantidadeDeUns == 5) {
            inserirBitNoQuadro(quadroEnquadrado, indiceBitEnquadrado, 0);
            
            indiceBitEnquadrado++;
            quantidadeDeUns = 0;
          }
        }
        else {
          quantidadeDeUns = 0;
        }
      }

      indiceBitEnquadrado = inserirFlag(quadroEnquadrado, indiceBitEnquadrado, FLAG);
    }

    int inteirosUtilizados = indiceBitEnquadrado / 32;

    if (indiceBitEnquadrado % 32 != 0) {
      inteirosUtilizados++;
    }

    int[] resultado = new int[inteirosUtilizados];

    for (int i = 0; i < inteirosUtilizados; i++) {
      resultado[i] = quadroEnquadrado[i];
    }

    return resultado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: realizar enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    return quadro;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErro
  * Funcao: selecionar o algoritmo de controle de erro.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErro(int[] quadro) {
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

    if ((tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1) && ControllerInicial.getTipoDeEnquadramento() == 0 && ControllerInicial.getTipoDeCodificacao() == 0) {
      adicionarParidadeEmCadaQuadro(quadro, tipoDeControleDeErro);
      return;
    }
    
    switch (tipoDeControleDeErro) {
      case 0:
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro);
        break;

      case 1:
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadro);
        break;

      case 2:
        // CRC-32
        break;

      case 3:
        // Codigo de Hamming
        break;

      default:
        break;
    }
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /*********************************************************************
  * Metodo: adicionarParidadeEmCadaQuadro
  * Funcao: acrescentar um bit de paridade em cada quadro enquadrado.
  * Parametros: quadro = quadros de 32 bits;
  * tipo = algoritmo de paridade escolhido.
  * Retorno: void.
  *********************************************************************/
  public void adicionarParidadeEmCadaQuadro(int[] quadro, int tipo) {
    quantidadeDeBitsComControleDeErro = quadro.length * 33;

    int quantidadeInteiros = (quantidadeDeBitsComControleDeErro + 31) / 32;
    int[] protegido = new int[quantidadeInteiros];

    for (int i = 0; i < quadro.length; i++) {
      int[] quadroIndividual = { quadro[i] };

      if (tipo == 0) {
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadroIndividual);
      }
      else {
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadroIndividual);
      }

      int bitParidade = (quadroComControleDeErro[i] >>> 31) & 1;
      int inicio = i * 33;

      for (int j = 0; j < 32; j++) {
        int bit = (quadro[i] >> (31 - j)) & 1;

        inserirBitNoQuadro(protegido, inicio + j, bitParidade);
      }

      inserirBitNoQuadro(protegido, inicio + 32, bitParidade);
    }

    quadroComControleDeErro = protegido;
    quantidadeDeBitsComControleDeErro = quadro.length * 33;
  } // Fim do metodo adicionarParidadeEmCadaQuadro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar
  * Funcao: calcular e acrescentar o bit de paridade par ao quadro.
  * Parametros: quadro = vetor contendo os dados em grupos de 32 bits.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(int[] quadro) {
    int paridade = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int deslocamento = 31; deslocamento >= 0; deslocamento--) {
        int bit = (quadro[i] >>> deslocamento) & 1;

        paridade ^= bit;
      }
    }

    quadroComControleDeErro = new int[quadro.length + 1]; // Acrescenta +1 para o bit de paridade

    for (int i = 0; i < quadro.length; i++) {
      quadroComControleDeErro[i] = quadro[i];
    }

    quadroComControleDeErro[quadro.length] = paridade << 31;

    quantidadeDeBitsComControleDeErro = quadro.length * 32 + 1;
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar
  * Funcao: calcular e acrescentar o bit de paridade impar ao quadro.
  * Parametros: quadro = vetor contendo os dados em grupos de 32 bits.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(int[] quadro) {
    camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro);

    int indiceDaParidade = quadro.length;

    quadroComControleDeErro[indiceDaParidade] ^= (1 << 31); // Inverte o bit da paridade par para o bit de paridade impar
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeFluxo(int[] quadro) {
    // TO_DO
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

  /*********************************************************************
  * Metodo: inserirFlag
  * Funcao: inserir os oito bits da FLAG no quadro.
  * Parametros: quadro = quadro destino;
  * indiceBit = posicao inicial;
  * flag = valor da FLAG.
  * Retorno: proxima posicao disponivel.
  *********************************************************************/
  private int inserirFlag(int[] quadro, int indiceBit, int flag) {
    // Do bit mais significativo para o menos significativo
    for (int i = 7; i >= 0; i--) {
      int bit = (flag >>> i) & 1;
      
      inserirBitNoQuadro(quadro, indiceBit, bit);

      indiceBit++;
    }

    return indiceBit;
  } // Fim do metodo inserirFlag

  /*********************************************************************
  * Metodo: obterBitDoQuadro
  * Funcao: obter um bit em uma determinada posicao do quadro.
  *********************************************************************/
  private int obterBitDoQuadro(int[] quadro, int indiceBit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    return (quadro[indiceDoInteiro] >>> deslocamento) & 1;
  } // Fim do metodo obterBitDoQuadro

  /*********************************************************************
  * Metodo: inserirBitNoQuadro
  * Funcao: inserir um bit em determinada posicao do quadro.
  *********************************************************************/
  private void inserirBitNoQuadro(int[] quadro, int indiceBit, int bit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    quadro[indiceDoInteiro] |= (bit & 1) << deslocamento;
  } // Fim do metodo inserirBitNoQuadro

  /*********************************************************************
  * Metodo: getQuadroComControleDeErro
  * Funcao: retornar o quadro com os bits de controle de erro.
  * Parametros: nenhum.
  * Retorno: quadroComControleDeErro.
  *********************************************************************/
  public int[] getQuadroComControleDeErro() {
    return quadroComControleDeErro;
  } // Fim do metodo getQuadroComControleDeErro

  /*********************************************************************
  * Metodo: getQuantidadeDeBitsComControleDeErro
  * Funcao: retornar a quantidade de bits do quadro protegido.
  * Parametros: nenhum.
  * Retorno: quantidadeDeBitsComControleDeErro.
  *********************************************************************/
  public int getQuantidadeDeBitsComControleDeErro() {
    return quantidadeDeBitsComControleDeErro;
  } // Fim do metodo getQuantidadeDeBitsComControleDeErro

} // Fim da classe CamadaEnlaceDadosTransmissora
