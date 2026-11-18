/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 17/11/2026
* Nome.............: CamadaEnlaceDadosTransmissora.java
* Funcao...........: Simular a camada de enlace de dados transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Platform;
import controller.ControllerPrincipal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class CamadaEnlaceDadosTransmissora {

  private int[] quadroEnquadrado;
  private int[] quadroComControleDeErro;
  private int quantidadeDeBitsComControleDeErro;

  private static final int CARACTERES_POR_QUADRO = 2; // 2 bytes de dados + 1 byte do cabecalho de sequencia
  private static final int MAXIMO_DE_TENTATIVAS = 4;
  private static boolean transmissaoAtiva;
  private static int proximoIdentificador;
  private static int identificadorAtual = -1;
  private static CountDownLatch confirmacaoAtual;
  private static boolean ackRecebido;
  private static volatile int numeroDeSequenciaAtual = 0;
  private static long tempoLimiteAtual;
  private static String parteRecebida;
  private static final StringBuilder mensagemRecebida = new StringBuilder();

  // Go-Back-N: quatro quadros pendentes, numeros de sequencia 0..7.
  private static final JanelaDeslizante janelaGoBackN = new JanelaDeslizante();
  private static final Map<Integer, Integer> tentativasGoBackN = new HashMap<>();
  private static CountDownLatch quadroFisicoGoBackN;
  private static long inicioTemporizadorGoBackN;
  private static int timeoutsGoBackN;
  private static final int MAXIMO_TIMEOUTS_GBN = MAXIMO_DE_TENTATIVAS;
  private static long geracaoTemporizadorGoBackN;
  // A mesma mensagem pode ter muitos quadros, mas a numeracao transmitida e modulo 8.


  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: executar as funcoes da camada de enlace transmissora
  *         e encaminhar o quadro para a camada fisica.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissora(int[] quadro) {
    // Numero de sequencia integra o quadro ANTES do controle de erros
    // Usa-se um byte de cabecalho cujo unico bit de sequencia eh 0 ou 1
    int[] quadroComSequencia = adicionarNumeroDeSequencia(quadro);

    camadaEnlaceDadosTransmissoraEnquadramento(quadroComSequencia);
    camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadrado);

    int tipo = ControllerInicial.getTipoDeControleDeErro();
    
    boolean controleDeErroIntegrado = (tipo == 0 || tipo == 1 || tipo == 2 || tipo == 3) && ControllerInicial.getTipoDeEnquadramento() != 3;

    int[] quadroParaTransmissao = controleDeErroIntegrado ? quadroComControleDeErro : quadroEnquadrado;

    camadaEnlaceDadosTransmissoraControleDeFluxo(quadroParaTransmissao);

    CamadaFisicaTransmissora camadaFisicaTransmissora = new CamadaFisicaTransmissora();

    if (controleDeErroIntegrado) {
      camadaFisicaTransmissora.definirQuantidadeDeBitsValidos(quantidadeDeBitsComControleDeErro);
      camadaFisicaTransmissora.definirTamanhosDosQuadros(calcularTamanhosDosQuadros());
    }

    camadaFisicaTransmissora.camadaFisicaTransmissora(quadroParaTransmissao);
  } // Fim do metodo camadaEnlaceDadosTransmissora

  /*********************************************************************
  * Metodo: adicionarNumeroDeSequencia
  * Funcao: colocar no enlace o bit alternado de sequencia (0 ou 1).
  *         O marcador 1 ou 2 evita confundir o cabecalho com padding zero.
  * Parametros: quadro = dados recebidos da camada de aplicacao.
  * Retorno: dados com cabecalho de controle de fluxo.
  *********************************************************************/
  private int[] adicionarNumeroDeSequencia(int[] quadro) {
    int quantidade = contarCaracteres(quadro);
    int[] resultado = new int[(quantidade + 1 + 3) / 4];
    int marcador = numeroDeSequenciaAtual + 1;

    resultado[0] = marcador << 24;

    for (int i = 0; i < quantidade; i++) {
      int caractere = obterCaractere(quadro, i);
      int indice = (i + 1) / 4;
      int deslocamento = 24 - (((i + 1) % 4) * 8);

      resultado[indice] |= caractere << deslocamento;
    }

    return resultado;
  } // Fim do metodo adicionarNumeroDeSequencia

  /*********************************************************************
  * Metodo: calcularTamanhosDosQuadros
  * Funcao: informar ao meio os limites dos quadros protegidos.
  *         O Hamming atual protege blocos de 32 bits com 6 paridades.
  * Parametros: nenhum.
  * Retorno: tamanhos dos quadros protegidos em bits.
  *********************************************************************/
  private int[] calcularTamanhosDosQuadros() {
    int tipo = ControllerInicial.getTipoDeControleDeErro();
    List<int[]> limites = localizarQuadros(quadroEnquadrado);
    int[] tamanhos = new int[limites.size()];

    if (tipo == 3) {
      int inicioProtegido = 0;

      for (int i = 0; i < limites.size(); i++) {
        int fimProtegido;

        if (i == limites.size() - 1) {
          fimProtegido = quantidadeDeBitsComControleDeErro;
        }
        else {
          int ultimoDado = limites.get(i)[1] - 1;
          int bloco = ultimoDado / 32;
          int indiceDado = ultimoDado % 32;
          int dadosEncontrados = 0;
          int posicaoProtegida = 0;

          for (int posicao = 1; posicao <= 38; posicao++) {
            if ((posicao & (posicao - 1)) != 0) {
              if (dadosEncontrados == indiceDado) {
                posicaoProtegida = posicao;
                break;
              }

              dadosEncontrados++;
            }
          }

          fimProtegido = bloco * 38 + posicaoProtegida;
        }

        tamanhos[i] = fimProtegido - inicioProtegido;
        inicioProtegido = fimProtegido;
      }

      return tamanhos;
    }

    int redundancia = tipo == 2 ? 32 : 1;

    for (int i = 0; i < limites.size(); i++) {
      int[] limite = limites.get(i);

      tamanhos[i] = limite[1] - limite[0] + redundancia;
    }

    return tamanhos;
  } // Fim do metodo calcularTamanhosDosQuadros

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramento
  * Funcao: escolher o algoritmo de enquadramento.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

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
  * Parametros: quadro = dados recebidos do enquadramento.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErro(int[] quadro) {
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

    switch (tipoDeControleDeErro) {
      case 0:
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro);
        break;

      case 1:
        camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadro);
        break;

      case 2:
        camadaEnlaceDadosTransmissoraControleDeErroCRC(quadro);
        break;

      case 3:
        camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(quadro);
        break;
    }
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar
  * Funcao: acrescentar um bit de paridade par a cada grupo de 32 bits.
  * Parametros: quadro = dados armazenados em inteiros de 32 bits.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(int[] quadro) {
    adicionarParidade(quadro, 0);
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar
  * Funcao: acrescentar um bit de paridade impar a cada grupo de 32 bits.
  * Parametros: quadro = dados armazenados em inteiros de 32 bits.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(int[] quadro) {
    adicionarParidade(quadro, 1);
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar

  /*********************************************************************
  * Metodo: adicionarParidade
  * Funcao: acrescentar um bit de paridade ao final de cada quadro
  *         delimitado pelo enquadramento escolhido.
  * Parametros: quadro = dados enquadrados;
  * tipo = 0 para paridade par e 1 para paridade impar.
  * Retorno: void.
  *********************************************************************/
  private void adicionarParidade(int[] quadro, int tipo) {
    List<int[]> limites = localizarQuadros(quadro);
    int quantidadeDeBits = 0;

    for (int[] limite : limites) {
      quantidadeDeBits += limite[1] - limite[0] + 1;
    }

    quantidadeDeBitsComControleDeErro = quantidadeDeBits;
    quadroComControleDeErro = new int[(quantidadeDeBits + 31) / 32];

    int indiceDestino = 0;

    for (int[] limite : limites) {
      int paridade = tipo;

      for (int i = limite[0]; i < limite[1]; i++) {
        int bit = obterBitDoQuadro(quadro, i);
        paridade ^= bit;
        inserirBitNoQuadro(quadroComControleDeErro, indiceDestino++, bit);
      }

      inserirBitNoQuadro(quadroComControleDeErro, indiceDestino++, paridade);
    }
  } // Fim do metodo adicionarParidade

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCRC
  * Funcao: acrescentar o resto CRC-32 a cada quadro enquadrado.
  * Parametros: quadro = bits dos quadros ja enquadrados.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroCRC(int[] quadro) {
    List<int[]> limites = localizarQuadros(quadro);

    int quantidadeDeBits = 0;

    for (int[] limite : limites) {
      quantidadeDeBits += limite[1] - limite[0] + 32;
    }

    quantidadeDeBitsComControleDeErro = quantidadeDeBits;
    quadroComControleDeErro = new int[(quantidadeDeBits + 31) / 32];

    int indiceDestino = 0;

    for (int[] limite : limites) {
      for (int i = limite[0]; i < limite[1]; i++) {
        int bit = obterBitDoQuadro(quadro, i);

        inserirBitNoQuadro(quadroComControleDeErro, indiceDestino++, bit);
      }

      // Calcula CRC do quadro atual
      int resto = calcularRestoCRC32(quadro, limite[0], limite[1]);

      // Acrescent os 32 bits do resto
      for (int deslocamento = 31; deslocamento >= 0; deslocamento--) {
        int bit = (resto >>> deslocamento) & 1;

        inserirBitNoQuadro(quadroComControleDeErro, indiceDestino++, bit);
      }
    }
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroCRC

  /*********************************************************************
  * Metodo: calcularRestoCRC32
  * Funcao: calcular o resto da divisao binaria pelo polinomio CRC-32.
  * Parametros: quadro = vetor contendo os bits;
  * inicio = posicao inicial do quadro;
  * fim = posicao final exclusiva do quadro.
  * Retorno: resto da divisao CRC-32.
  *********************************************************************/
  private int calcularRestoCRC32(int[] quadro, int inicio, int fim) {
    int polinomio = 0x04C11DB7; // 100000100110000010001110110110111
    int resto = 0;

    for (int i = inicio; i < fim; i++) {
      int bit = obterBitDoQuadro(quadro, i);
      int bitMaisSignificativo = (resto >>> 31) & 1;
      
      resto = (resto << 1) | bit;
    
      if (bitMaisSignificativo == 1) {
        resto ^= polinomio;
      }
    }

    for (int i = 0; i < 32; i++) {
      int bitMaisSignificativo = (resto >>> 31) & 1;

      resto <<= 1;

      if (bitMaisSignificativo == 1) {
        resto ^= polinomio;
      }
    }

    return resto;
  } // Fim do metodo calcularRestoCRC32

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming
  * Funcao: acrescentar bits de paridade de Hamming a cada quadro.
  * Parametros: quadro = quadros ja enquadrados.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(int[] quadro) {
    List<int[]> limites = new ArrayList<int[]>();

    for (int inicio = 0; inicio < quadro.length * 32; inicio += 32) {
      limites.add(new int[] { inicio, inicio + 32 });
    }
    
    int quantidadeDeBits = 0;

    // Calcula quantos bits serao necessarios para todos os quadros
    for (int[] limite : limites) {
      int dados = limite[1] - limite[0];
      int paridades = 0;

      while ((1L << paridades) < dados + paridades + 1) {
        paridades++;
      }

      quantidadeDeBits += dados + paridades;
    }

    quantidadeDeBitsComControleDeErro = quantidadeDeBits;
    quadroComControleDeErro = new int[(quantidadeDeBits + 31) / 32];

    int destino = 0;

    // Monta um codigo de Hamming independente para cada quadro
    for (int[] limite : limites) {
      int dados = limite[1] - limite[0];
      int paridades = 0;

      while ((1L << paridades) < dados + paridades + 1) {
        paridades++;
      }

      int tamanho = dados + paridades;
      int inicioDestino = destino;
      int origem = limite[0];

      // Reserva as posicoes 1, 2, 4, 8, ... para os bits de paridade
      for (int posicao = 1; posicao <= tamanho; posicao++) {
        if ((posicao & (posicao - 1)) != 0) {
          int bit = obterBitDoQuadro(quadro, origem++);
          inserirBitNoQuadro(quadroComControleDeErro, destino, bit);
        }

        destino++;
      }

      // Preenche as posicoes reservadas com paridade par (XOR)
      for (int posicaoParidade = 1; posicaoParidade <= tamanho; posicaoParidade *= 2) {
        int paridade = 0;

        for (int posicao = 1; posicao <= tamanho; posicao++) {
          if ((posicao & posicaoParidade) != 0) {
            paridade ^= obterBitDoQuadro(quadroComControleDeErro, inicioDestino + posicao - 1);
          }
        }

        inserirBitNoQuadro(quadroComControleDeErro, inicioDestino + posicaoParidade - 1, paridade);
      }
    }
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming

  /*********************************************************************
  * Metodo: localizarQuadros
  * Funcao: identificar os limites dos quadros ja enquadrados, sem
  *         considerar os zeros de preenchimento do int[].
  * Parametros: quadro = dados enquadrados.
  * Retorno: lista com as posicoes [inicio, fim) de cada quadro.
  *********************************************************************/
  private List<int[]> localizarQuadros(int[] quadro) {
    List<int[]> limites = new ArrayList<int[]>();

    int totalDeBits = quadro.length * 32;
    int tipo = ControllerInicial.getTipoDeEnquadramento();

    if (tipo == 0) {
      for (int inicio = 0; inicio < totalDeBits; inicio += 32) {
        limites.add(new int[] { inicio, inicio + 32 });
      }
      return limites;
    }

    int inicio = 0;

    while (inicio < totalDeBits) {
      if (tipo == 1) {
        if (inicio + 8 > totalDeBits || lerByte(quadro, inicio) != 'F') {
          break; // Preenchimento do ultimo inteiro
        }

        boolean escapado = false;
        boolean encontrouFim = false;
        int posicao = inicio + 8;

        while (posicao + 8 <= totalDeBits) {
          int valor = lerByte(quadro, posicao);
          posicao += 8;

          if (escapado) {
            escapado = false;
          }
          else if (valor == '|') {
            escapado = true;
          }
          else if (valor == 'F') {
            limites.add(new int[] { inicio, posicao });
            inicio = posicao;
            encontrouFim = true;
            break;
          }
        }

        if (!encontrouFim) {
          throw new IllegalArgumentException("Quadro sem FLAG final");
        }
      }
      else if (tipo == 2) {
        if (!ehFlag(quadro, inicio, totalDeBits)) {
          break; // Preenchimento do ultimo inteiro.
        }

        int posicao = inicio + 8;
        while (posicao + 8 <= totalDeBits &&
               !ehFlag(quadro, posicao, totalDeBits)) {
          posicao++;
        }

        if (!ehFlag(quadro, posicao, totalDeBits)) {
          throw new IllegalArgumentException("Quadro sem FLAG final");
        }

        posicao += 8;
        limites.add(new int[] { inicio, posicao });
        inicio = posicao;
      }
      else {
        break; // Violacao da Camada Fisica: etapa 4.2.
      }
    }

    return limites;
  } // Fim do metodo localizarQuadros

  /*********************************************************************
  * Metodo: lerByte
  * Funcao: ler oito bits a partir de uma posicao do fluxo.
  * Parametros: quadro = fluxo compactado; inicio = posicao em bits.
  * Retorno: byte encontrado.
  *********************************************************************/
  private int lerByte(int[] quadro, int inicio) {
    int valor = 0;
    for (int i = 0; i < 8; i++) {
      valor = (valor << 1) | obterBitDoQuadro(quadro, inicio + i);
    }
    return valor;
  } // Fim do metodo lerByte

  /*********************************************************************
  * Metodo: ehFlag
  * Funcao: identificar a FLAG 01111110 de insercao de bits.
  * Parametros: quadro = fluxo; inicio = posicao; total = limite.
  * Retorno: true se a FLAG foi encontrada.
  *********************************************************************/
  private boolean ehFlag(int[] quadro, int inicio, int total) {
    return inicio + 8 <= total && lerByte(quadro, inicio) == 0x7E;
  } // Fim do metodo ehFlag

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeFluxo(int[] quadro) {
    int tipoDeControleDeFluxo = ControllerInicial.getTipoDeControleDeFluxo();

    switch (tipoDeControleDeFluxo) {
      case 3:
        camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit(quadro);
        break;
      case 4:
        camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN(quadro);
        break;
      case 5:
        camadaEnlaceDadosTransmissoraJanelaDeslizanteComRetransmissaoSeletiva(quadro);
        break;
    }
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit
  * Funcao: encaminhar um quadro com bit de sequencia 0/1.
  *         A janela de tamanho 1 e temporizada em enviarQuadros().
  * Parametros: quadro = quadro com codigo de verificacao de erro.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit(int[] quadro) {
    System.out.println("Janela 1 bit: quadro " + numeroDeSequenciaAtual + " pronto para a camada fisica");
  } // Fim do metodo camadaEnlaceDadosTransmissoraJanelaDeslizanteUmBit

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN
  * Funcao: identificar o quadro protegido para envio dentro da janela
  *         de tamanho 4. A movimentacao da janela e feita pelos ACKs.
  * Parametros: quadro = dados do quadro protegido.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraJanelaDeslizanteGoBackN(int[] quadro) {
    System.out.println("Go-Back-N: seq = " + numeroDeSequenciaAtual + " | base = " + janelaGoBackN.getBase() + " | proximo = " + janelaGoBackN.getProximo());
  }

  public void camadaEnlaceDadosTransmissoraJanelaDeslizanteComRetransmissaoSeletiva(int[] quadro) {
    // Etapa 3.
  }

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

  /*********************************************************************
  * Metodo: iniciarTransmissao
  * Funcao: iniciar o envio quadro a quadro sem bloquear a GUI.
  * Parametros: mensagem = texto enviado pelo usuario.
  * Retorno: void.
  *********************************************************************/
  public static synchronized void iniciarTransmissao(String mensagem) {
    if (transmissaoAtiva) {
      return;
    }

    transmissaoAtiva = true;
    numeroDeSequenciaAtual = 0;

    CamadaEnlaceDadosReceptora.reiniciarJanelaUmBit();

    janelaGoBackN.reiniciar();
    tentativasGoBackN.clear();
    quadroFisicoGoBackN = null;
    timeoutsGoBackN = 0;
    inicioTemporizadorGoBackN = 0L;
    geracaoTemporizadorGoBackN++;

    CamadaEnlaceDadosReceptora.reiniciarJanelaGoBackN();
    
    mensagemRecebida.setLength(0);
    parteRecebida = null;
    
    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    int protocolo = ControllerInicial.getTipoDeControleDeFluxo();
    Thread transmissor = new Thread(
        () -> { 
            if (protocolo == 4) enviarQuadrosGoBackN(mensagem);
            else enviarQuadros(mensagem); 
          },

        protocolo == 4 ? "Transmissor-GoBackN" : "Transmissor-JanelaUmBit");
        
    transmissor.setDaemon(true);
    transmissor.start();
  } // Fim do metodo iniciarTransmissao

  /*********************************************************************
  * Metodo: enviarQuadros
  * Funcao: aguardar o ACK e retransmitir o mesmo quadro no timeout.
  * Parametros: mensagem = texto completo.
  * Retorno: void.
  *********************************************************************/
  private static void enviarQuadros(String mensagem) {
    boolean sucesso = true;

    try {
      int numeroDoQuadro = 0;

      for (int inicio = 0; inicio < mensagem.length(); inicio += CARACTERES_POR_QUADRO) {
        String parte = mensagem.substring(inicio, Math.min(inicio + CARACTERES_POR_QUADRO, mensagem.length()));
        boolean confirmado = false;

        for (int tentativa = 1; tentativa <= MAXIMO_DE_TENTATIVAS; tentativa++) {
          int identificador;
          CountDownLatch confirmacao;

          synchronized (CamadaEnlaceDadosTransmissora.class) {
            identificadorAtual = ++proximoIdentificador;
            identificador = identificadorAtual;
            confirmacaoAtual = new CountDownLatch(1);
            confirmacao = confirmacaoAtual;
            ackRecebido = false;
            tempoLimiteAtual = 3000L;
            // Se o ACK foi perdido, o receptor ja recebeu os dados
            // Preserva-se a parte aceita para confirmar apos o reenvio
            if (tentativa == 1) {
              parteRecebida = null;
            }
          }

          if (tentativa == 1) {
            ControllerPrincipal.mostrarStatusEtapa("ENVIANDO Q" + numeroDoQuadro, "status-transmitindo");
          }
          else {
            ControllerPrincipal.mostrarStatusEtapa("RETRANSMITINDO Q" + numeroDoQuadro, "status-transmitindo");
          }

          ControllerPrincipal.limparSinal();
          System.out.println("Enviando quadro " + numeroDoQuadro + " (tentativa " + tentativa + ")");

          new CamadaAplicacaoTransmissora().camadaAplicacaoTransmissora(parte);

          long prazo;
          synchronized (CamadaEnlaceDadosTransmissora.class) {
            prazo = tempoLimiteAtual;
          }

          long fimDoPrazo = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(prazo);

          while (true) {
            long restante = TimeUnit.NANOSECONDS.toMillis(fimDoPrazo - System.nanoTime());
            ControllerPrincipal.mostrarTemporizadorHostA(Math.max(0, restante));

            if (restante <= 0) {
              break;
            }

            if (confirmacao.await(Math.min(100L, restante), TimeUnit.MILLISECONDS) && ackDaTentativa(identificador)) {
              confirmado = true;
              break;
            }
          }

          ControllerPrincipal.ocultarTemporizadorHostA();

          if (confirmado) {
            synchronized (CamadaEnlaceDadosTransmissora.class) {
              numeroDeSequenciaAtual ^= 1;
            }
            System.out.println("ACK recebido: quadro " + numeroDoQuadro);

            if (ControllerPrincipal.getTempoEntreBits() > 0) {
              Thread.sleep(400);
            }

            break;
          }

          System.out.println("Temporizador expirou: quadro " + numeroDoQuadro);

          ControllerPrincipal.mostrarStatusEtapa("TIMEOUT Q" + numeroDoQuadro, "status-problema");

          // Permite visualizar o timeout antes do reenvio
          if (ControllerPrincipal.getTempoEntreBits() > 0) {
            Thread.sleep(450);
          }
        }

        if (!confirmado) {
          sucesso = false;
          break;
        }

        numeroDoQuadro++;
      }
    }
    catch (InterruptedException excecao) {
      Thread.currentThread().interrupt();
      sucesso = false;
    }
    catch (RuntimeException excecao) {
      System.err.println("Falha na transmissao: " + excecao.getMessage());
      sucesso = false;
    }
    finally {
      final boolean entregue = sucesso;
      final String recebida;

      synchronized (CamadaEnlaceDadosTransmissora.class) {
        recebida = mensagemRecebida.toString();
        transmissaoAtiva = false;
        identificadorAtual = -1;
        confirmacaoAtual = null;
        parteRecebida = null;
      }

      ControllerPrincipal.ocultarTemporizadorHostA();
      Platform.runLater(() -> {
        try {
          if (entregue) {
            ControllerPrincipal.aplicacaoReceptora.aplicacaoReceptora(recebida);
            ControllerPrincipal.mostrarStatusOk();
          }
          else {
            ControllerPrincipal.mostrarStatusProblema();
          }
        }
        finally {
          ControllerPrincipal.liberarControlesDepoisDaTransmissao();
        }
      });
    }
  } // Fim do metodo enviarQuadros

  /*********************************************************************
  * Metodo: enviarQuadrosGoBackN
  * Funcao: transmitir ate quatro quadros sem aguardar o ACK individual;
  *         o timeout da base retransmite TODOS os quadros pendentes.
  * Parametros: mensagem = texto de origem.
  * Retorno: void.
  *********************************************************************/
  private static void enviarQuadrosGoBackN(String mensagem) {
    iniciarAtualizadorTemporizadorGoBackN();

    boolean sucesso = true;

    int total = (mensagem.length() + CARACTERES_POR_QUADRO - 1) / CARACTERES_POR_QUADRO;
    int[] tentativasPorQuadro = new int[total];

    try {
      while (janelaGoBackN.getBase() < total) {
        int indice = -1;

        synchronized (CamadaEnlaceDadosTransmissora.class) {
          long agora = System.nanoTime();
          if (janelaGoBackN.getPendentes() > 0 && agora - inicioTemporizadorGoBackN >= TimeUnit.MILLISECONDS.toNanos(tempoDoTimeoutGoBackN())) {
            timeoutsGoBackN++;

            if (timeoutsGoBackN > MAXIMO_TIMEOUTS_GBN) {
              sucesso = false;
              break;
            }

            int base = janelaGoBackN.getBase();

            System.out.println("Go-Back-N TIMEOUT: voltando ao quadro " + base);

            ControllerPrincipal.mostrarStatusEtapa("TIMEOUT GBN Q" + base, "status-problema");

            janelaGoBackN.voltarAoPrimeiroNaoConfirmado();
            tentativasGoBackN.clear();
            inicioTemporizadorGoBackN = 0L;
          }
          if (janelaGoBackN.getProximo() < total && janelaGoBackN.podeEnviar()) {
            indice = janelaGoBackN.reservarQuadro();

            if (janelaGoBackN.getPendentes() == 1) {
              inicioTemporizadorGoBackN = System.nanoTime();
            }
          }
        }

        if (indice >= 0) {
          int inicio = indice * CARACTERES_POR_QUADRO;

          String parte = mensagem.substring(inicio, Math.min(inicio + CARACTERES_POR_QUADRO, mensagem.length()));

          boolean retransmissao = tentativasPorQuadro[indice]++ > 0;

          enviarQuadroFisicoGoBackN(indice, parte, retransmissao);
        }
        else {
          synchronized (CamadaEnlaceDadosTransmissora.class) {
            CamadaEnlaceDadosTransmissora.class.wait(60L);
          }
        }
      }
    }
    catch (InterruptedException e) {
      Thread.currentThread().interrupt();

      sucesso = false;
    }
    catch (RuntimeException e) {
      System.err.println("Falha no Go-Back-N: " + e.getMessage());

      sucesso = false;
    }
    finally {
      finalizarTransmissaoGoBackN(sucesso && janelaGoBackN.getBase() == total);
    }
  }

  /*********************************************************************
  * Metodo: iniciarAtualizadorTemporizadorGoBackN
  * Funcao: atualizar o relogio da base durante todo o envio, inclusive
  *         quando a thread transmissora aguarda o fim de um quadro fisico.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private static void iniciarAtualizadorTemporizadorGoBackN() {
    final long geracao;

    synchronized (CamadaEnlaceDadosTransmissora.class) {
      geracao = geracaoTemporizadorGoBackN;
    }

    Thread atualizador = new Thread(() -> {
      boolean visivel = false;

      try {
        while (true) {
          boolean ativo;
          boolean existemPendentes;
          long restante = 0L;

          synchronized (CamadaEnlaceDadosTransmissora.class) {
            ativo = transmissaoAtiva && geracao == geracaoTemporizadorGoBackN;
            existemPendentes = ativo && janelaGoBackN.getPendentes() > 0 && inicioTemporizadorGoBackN > 0L;

            if (existemPendentes) {
              long decorrido = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicioTemporizadorGoBackN);
              restante = tempoDoTimeoutGoBackN() - decorrido;
            }
          }

          if (!ativo) {
            break;
          }

          if (existemPendentes) {
            if (restante > 0L) {
              ControllerPrincipal.mostrarTemporizadorHostA(restante);
            }
            else {
              ControllerPrincipal.mostrarTemporizadorHostAExpirado();
            }
            visivel = true;
          }
          else if (visivel) {
            ControllerPrincipal.ocultarTemporizadorHostA();
            visivel = false;
          }

          Thread.sleep(100L);
        }
      }
      catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      finally {
        synchronized (CamadaEnlaceDadosTransmissora.class) {
          if (geracao == geracaoTemporizadorGoBackN) {
            ControllerPrincipal.ocultarTemporizadorHostA();
          }
        }
      }
    }, "Atualizador-Timer-GoBackN");

    atualizador.setDaemon(true);
    atualizador.start();
  }

  /*********************************************************************
  * Metodo: enviarQuadroFisicoGoBackN
  * Funcao: encaminhar um quadro a todas as camadas, mantendo o meio
  *         fisico sequencial. Nao aguarda o ACK para abrir a janela.
  *********************************************************************/
  private static void enviarQuadroFisicoGoBackN(int indice, String parte, boolean retransmissao) throws InterruptedException {
    CountDownLatch fimFisico;
    int identificador;

    synchronized (CamadaEnlaceDadosTransmissora.class) {
      identificadorAtual = ++proximoIdentificador;
      identificador = identificadorAtual;
      tentativasGoBackN.put(identificador, indice);
      numeroDeSequenciaAtual = indice % janelaGoBackN.getModulo();
      quadroFisicoGoBackN = new CountDownLatch(1);
      fimFisico = quadroFisicoGoBackN;
    }

    ControllerPrincipal.mostrarStatusEtapa((retransmissao ? "REENVIO GBN Q" : "ENVIANDO GBN Q") + indice,"status-transmitindo");
    ControllerPrincipal.limparSinal();

    System.out.println("Go-Back-N: transmitindo quadro absoluto " + indice + " (seq " + (indice % janelaGoBackN.getModulo()) + ")");
    new CamadaAplicacaoTransmissora().camadaAplicacaoTransmissora(parte);

    if (!fimFisico.await(180L, TimeUnit.SECONDS)) {
      throw new IllegalStateException("Tempo excedido na transmissao fisica Go-Back-N");
    }
  }

  /*********************************************************************
  * Metodo: tempoDoTimeoutGoBackN
  * Funcao: permitir a animacao da janela inteira e os ACKs no retorno.
  *********************************************************************/
  private static long tempoDoTimeoutGoBackN() {
    long tempoPorSinal = Math.max(1L, ControllerPrincipal.getTempoEntreBits());
    int multiplicador = ControllerInicial.getTipoDeCodificacao() == 0 ? 1 : 2;

    return Math.max(5500L, 4L * (110L * multiplicador + 48L) * tempoPorSinal + 3500L);
  }

  /*********************************************************************
  * Metodo: finalizarQuadroFisicoGoBackN
  * Funcao: liberar o proximo envio apos a recepcao fisica atual.
  *********************************************************************/
  public static synchronized void finalizarQuadroFisicoGoBackN(int identificador) {
    if (ControllerInicial.getTipoDeControleDeFluxo() == 4 && identificador == identificadorAtual && quadroFisicoGoBackN != null) {
      quadroFisicoGoBackN.countDown();
    }
  }

  /*********************************************************************
  * Metodo: confirmarAckGoBackN
  * Funcao: processar ACK cumulativo, descartando ACK velho ou fora da
  *         janela e liberando todas as posicoes ate o ACK recebido.
  *********************************************************************/
  public static synchronized void confirmarAckGoBackN(int sequencia) {
    int quantidade = janelaGoBackN.confirmarAcumulado(sequencia);

    if (quantidade <= 0) {
      return;
    }

    int base = janelaGoBackN.getBase();

    tentativasGoBackN.entrySet().removeIf(e -> e.getValue() < base);
    timeoutsGoBackN = 0;
    inicioTemporizadorGoBackN = janelaGoBackN.getPendentes() > 0 ? System.nanoTime() : 0L;

    System.out.println("ACK cumulativo seq = " + sequencia + " | nova base = " + base);

    ControllerPrincipal.mostrarStatusEtapa("ACK GBN ATE Q" + (base - 1), "status-ok");
    CamadaEnlaceDadosTransmissora.class.notifyAll();
  }

  /*********************************************************************
  * Metodo: finalizarTransmissaoGoBackN
  * Funcao: publicar resultado e liberar os controles da interface.
  *********************************************************************/
  private static void finalizarTransmissaoGoBackN(boolean sucesso) {
    final String recebida;

    synchronized (CamadaEnlaceDadosTransmissora.class) {
      recebida = mensagemRecebida.toString();
      transmissaoAtiva = false;
      identificadorAtual = -1;
      tentativasGoBackN.clear();
      quadroFisicoGoBackN = null;
    }

    ControllerPrincipal.ocultarTemporizadorHostA();

    Platform.runLater(() -> {
      if (sucesso) {
        ControllerPrincipal.aplicacaoReceptora.aplicacaoReceptora(recebida);
        ControllerPrincipal.mostrarStatusOk();
      }
      else {
        ControllerPrincipal.mostrarStatusProblema();
      }

      ControllerPrincipal.liberarControlesDepoisDaTransmissao();
    });
  }

  /*********************************************************************
  * Metodo: identificadorDaTentativa
  * Funcao: relacionar o quadro enviado ao ACK recebido.
  * Parametros: nenhum.
  * Retorno: identificador atual ou -1.
  *********************************************************************/
  public static synchronized int identificadorDaTentativa() {
    return transmissaoAtiva ? identificadorAtual : -1;
  } // Fim do metodo identificadorDaTentativa

  /*********************************************************************
  * Metodo: definirTempoLimite
  * Funcao: ajustar o temporizador ao tempo da animacao do quadro.
  * Parametros: identificador = tentativa; quantidadeDeBits = sinais.
  * Retorno: void.
  *********************************************************************/
  public static synchronized void definirTempoLimite(int identificador, int quantidadeDeBits) {
    if (ControllerInicial.getTipoDeControleDeFluxo() == 4) return;

    if (transmissaoAtiva && identificador == identificadorAtual) {
      long tempoPorBit = Math.max(0L, ControllerPrincipal.getTempoEntreBits());

      // Ida + esvaziamento dos 8 sinais + ACK na volta + esvaziamento
      int sinaisACK = ControllerInicial.getTipoDeCodificacao() == 0 ? 16 : 32;

      tempoLimiteAtual = Math.max(3000L, (quantidadeDeBits + 8L + sinaisACK + 8L) * tempoPorBit + 3500L);
    }
  } // Fim do metodo definirTempoLimite

  /*********************************************************************
  * Metodo: tentativaValida
  * Funcao: impedir que sinais ou ACK antigos interfiram no novo envio.
  * Parametros: identificador = tentativa que originou o sinal.
  * Retorno: true se ela ainda estiver aguardando resposta.
  *********************************************************************/
  public static synchronized boolean tentativaValida(int identificador) {
    if (ControllerInicial.getTipoDeControleDeFluxo() == 4) {
      Integer indice = tentativasGoBackN.get(identificador);

      return transmissaoAtiva && indice != null && indice >= janelaGoBackN.getBase() && indice < janelaGoBackN.getProximo();
    }

    return transmissaoAtiva && identificador == identificadorAtual && !ackRecebido;
  } // Fim do metodo tentativaValida

  /*********************************************************************
  * Metodo: prepararRecepcao
  * Funcao: limpar o trecho temporario antes de receber um quadro.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static synchronized void prepararRecepcao() {
    // O fragmento aceito deve sobreviver a perda do ACK.
    // A limpeza ocorre somente ao iniciar um NOVO quadro.
  } // Fim do metodo prepararRecepcao

  public static synchronized int getNumeroDeSequenciaAtual() {
    return numeroDeSequenciaAtual;
  }

  /*********************************************************************
  * Metodo: guardarParteRecebida
  * Funcao: guardar o texto reconstruido ate a confirmacao.
  * Parametros: parte = trecho recebido.
  * Retorno: void.
  *********************************************************************/
  public static synchronized void guardarParteRecebida(String parte) {
    if (ControllerInicial.getTipoDeControleDeFluxo() == 4) {
      // Go-Back-N entrega imediatamente apenas quadros em ordem
      // O receptor descarta duplicatas antes de chegar a este metodo
      mensagemRecebida.append(parte);
    }
    else {
      parteRecebida = parte;
    }
  } // Fim do metodo guardarParteRecebida

  /*********************************************************************
  * Metodo: confirmarRecepcao
  * Funcao: confirmar o quadro apenas quando o receptor aprovar.
  * Parametros: identificador = tentativa que recebeu ACK.
  * Retorno: void.
  *********************************************************************/
  public static synchronized void confirmarRecepcao(int identificador) {
    if (!transmissaoAtiva || identificador != identificadorAtual || ackRecebido || parteRecebida == null || confirmacaoAtual == null) {
      return;
    }

    mensagemRecebida.append(parteRecebida);
    parteRecebida = null;
    ackRecebido = true;
    confirmacaoAtual.countDown();
  } // Fim do metodo confirmarRecepcao

  /*********************************************************************
  * Metodo: ackDaTentativa
  * Funcao: conferir se o ACK pertence a tentativa enviada.
  * Parametros: identificador = tentativa esperada.
  * Retorno: true quando confirmada.
  *********************************************************************/
  private static synchronized boolean ackDaTentativa(int identificador) {
    return identificador == identificadorAtual && ackRecebido;
  } // Fim do metodo ackDaTentativa

  public static synchronized boolean estaTransmissaoAtiva() {
    return transmissaoAtiva;
  } // Fim do metodo estaTransmissaoAtiva

} // Fim da classe CamadaEnlaceDadosTransmissora
