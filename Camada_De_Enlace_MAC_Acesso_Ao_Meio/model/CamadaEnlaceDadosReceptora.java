/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 19/11/2026
* Nome.............: CamadaEnlaceDadosReceptora.java
* Funcao...........: Simular a camada de enlace de dados receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;
import java.util.HashMap;
import java.util.Map;

public class CamadaEnlaceDadosReceptora {

  private boolean erroDetectado;
  private boolean quadroDuplicado;

  private static volatile int sequenciaEsperada = 0;
  private static volatile int ultimaSequenciaRecebida = -1;
  private static int gbnSequenciaEsperada = 0;
  private static int gbnUltimoAck = -1;
  private static int srBaseRecepcao = 0; // A janela seletiva mantem ate quatro quadros fora de ordem.
  private static int srUltimoAck = -1;
  private static final Map<Integer, int[]> bufferSeletivo = new HashMap<>();

  private boolean sinalFisicoInvalido;
  
  private int quantidadeDeBitsValidos = -1;
  private int[] quadroSemControleDeErro;
  private int[] quadroDesenquadrado;
  private int inicioDoQuadroEmVerificacao = 0;
  private int tamanhoDoQuadroEmVerificacao = 32;
 
  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: executar as funcoes da camada de enlace receptora
  *         e encaminhar o quadro para a camada de aplicacao.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptora(int[] quadro) {
    erroDetectado = false;
    quadroDuplicado = false;

    int[] quadroRecebido = quadro;

    if (quantidadeDeBitsValidos >= 0) {
      camadaEnlaceDadosReceptoraControleDeErro(quadro);

      // Nao entrega a mensagem se o algoritmo ou a codificacao fisica identificar uma inconsistencia no quadro recebido.
      if (erroDetectado || sinalFisicoInvalido) {
        erroDetectado = true;
        return;
      }

      quadroRecebido = quadroSemControleDeErro;
    }

    camadaEnlaceDadosReceptoraEnquadramento(quadroRecebido);
    camadaEnlaceDadosReceptoraControleDeFluxo(quadroDesenquadrado);

    // Quadro duplicado e confirmado novamente, mas nao entregue duas vezes
    if (erroDetectado || quadroDuplicado) {
      return;
    }

    CamadaAplicacaoReceptora camadaAplicacaoReceptora = new CamadaAplicacaoReceptora();
    camadaAplicacaoReceptora.camadaAplicacaoReceptora(quadroDesenquadrado);
  } // Fim do metodo camadaEnlaceDadosReceptora

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar a quantidade de bits de enlace recebidos.
  * Parametros: quantidadeDeBits = quantidade de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsValidos = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: definirSinalFisicoInvalido
  * Funcao: impedir entrega de quadros com sinais Manchester invalidos,
  *         apos a verificacao do controle de erro do enlace.
  * Parametros: invalido = true quando foi encontrado sinal invalido.
  * Retorno: void.
  *********************************************************************/
  public void definirSinalFisicoInvalido(boolean invalido) {
    sinalFisicoInvalido = invalido;
  } // Fim do metodo definirSinalFisicoInvalido

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramento
  * Funcao: escolher o algoritmo de desenquadramento.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    switch (tipoDeEnquadramento) {
      case 0:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroDesenquadrado = quadro;
        break;
    }

  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramento

   /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres
  * Funcao: remover o enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    int quantidadeDeCaracteres = 0;

    for (int i = 0; i < quadro.length; i++) {
      int valorContagem = (quadro[i] >>> 24) & 255;
      
      if (valorContagem == 0) {
        break;
      }

      quantidadeDeCaracteres += valorContagem - 1;
    }

    int quantidadeDeInteiros = quantidadeDeCaracteres / 4;

    if (quantidadeDeCaracteres % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadroDesenquadrado = new int[quantidadeDeInteiros];
    int indiceCaractereDestino = 0;

    for (int i = 0; i < quadro.length; i++) {
      int valorContagem = (quadro[i] >>> 24) & 255;

      if (valorContagem == 0) {
        break;
      }

      int quantidadeDeDados = valorContagem - 1;

      // [CONTAGEM][DADO 1][DADO 2][DADO 3]
      for (int j = 0; j < quantidadeDeDados; j++) {
        int deslocamentoOrigem = 16 - (j * 8);
        int caractere = (quadro[i] >>> deslocamentoOrigem) & 255;
        int indiceDoInteiroDestino = indiceCaractereDestino / 4;
        int posicaoNoInteiroDestino = indiceCaractereDestino % 4;
        int deslocamentoDestino = 24 - (posicaoNoInteiroDestino * 8);

        quadroDesenquadrado[indiceDoInteiroDestino] |= caractere << deslocamentoDestino;
        indiceCaractereDestino++;
      }
    }

    return quadroDesenquadrado;
  } // Fim da classe camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes
  * Funcao: remover FLAGS e ESCAPES inseridos pelo enquadramento
  *         por insercao de bytes.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    final int FLAG = 'F';
    final int ESCAPE = '|';

    int[] quadroDesenquadrado = new int[quadro.length];
    int indiceByteDestino = 0;

    boolean proximoByteEscapado = false;

    int quantidadeDeBytes = quadro.length * 4;

    for (int i = 0; i < quantidadeDeBytes; i++) {
      int byteAtual = obterByteDoQuadro(quadro, i);

      if (byteAtual == 0) {
        break;
      }

      if (proximoByteEscapado) {
        inserirByteNoQuadro(quadroDesenquadrado, indiceByteDestino, byteAtual);

        indiceByteDestino++;
        proximoByteEscapado = false;
        continue;
      }

      if (byteAtual == ESCAPE) {
        proximoByteEscapado = true;
        continue;
      }

      if (byteAtual == FLAG) {
        continue;
      }

      inserirByteNoQuadro(quadroDesenquadrado, indiceByteDestino, byteAtual);
      indiceByteDestino++;
    }

    int quantidadeDeInteiros = indiceByteDestino / 4;

    if (indiceByteDestino % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] resultado = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeInteiros; i++) {
      resultado[i] = quadroDesenquadrado[i];
    }

    return resultado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: remover as FLAGS e os bits 0 inseridos pelo bit stuffing.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int[] quadro) {
    final int FLAG = 0x7E;

    int[] quadroDesenquadrado = new int[quadro.length];
    int quantidadeTotalDeBits = quadro.length * 32;
    int indiceBitOrigem = 0;
    int indiceBitDestino = 0;
    int quantidadeDeUns = 0;

    boolean dentroDoQuadro = false;

    while (indiceBitOrigem < quantidadeTotalDeBits) {
      if (ehFlag(quadro, indiceBitOrigem, quantidadeTotalDeBits, FLAG)) {
        dentroDoQuadro = !dentroDoQuadro;

        indiceBitOrigem += 8;
        quantidadeDeUns = 0;

        continue;
      }

      if (!dentroDoQuadro) {
        indiceBitOrigem++;
        
        continue;
      }

      int bit = obterBitDoQuadro(quadro, indiceBitOrigem);

      if (bit == 1) {
        inserirBitNoQuadro(quadroDesenquadrado, indiceBitDestino, 1);

        indiceBitDestino++;
        indiceBitOrigem++;
        quantidadeDeUns++;
      }
      else {
        if (quantidadeDeUns == 5) {
          indiceBitOrigem++;
          quantidadeDeUns = 0;
        }
        else {
          inserirBitNoQuadro(quadroDesenquadrado, indiceBitDestino, 0);

          indiceBitDestino++;
          indiceBitOrigem++;
          quantidadeDeUns = 0;
        }
      }
    }

    int quantidadeDeInteiros = indiceBitDestino / 32;

    if (indiceBitDestino % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] resultado = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeInteiros; i++) {
      resultado[i] = quadroDesenquadrado[i];
    }

    return resultado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: remover o enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    return quadro;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErro(int[] quadro) {
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

    switch (tipoDeControleDeErro) {
      case 0:
      case 1:
        verificarQuadrosComParidade(quadro, tipoDeControleDeErro);
        break;

      case 2:
        verificarQuadrosComCRC(quadro);
        break;

      case 3:
        verificarQuadrosComHamming(quadro);
        break;
    }
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar
  * Funcao: verificar o bit de paridade par recebido.
  * Parametros: quadro = dados e bit de paridade.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(int[] quadro) {
    verificarParidade(quadro, 0);
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar
  
  /*********************************************************************
   * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar
   * Funcao: verificar o bit de paridade impar recebido.
   * Parametros: quadro = dados e bit de paridade.
   * Retorno: void.
  *********************************************************************/
 public void camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(int[] quadro) {
    verificarParidade(quadro, 1);
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar

  /*********************************************************************
  * Metodo: verificarParidade
  * Funcao: verificar a paridade dos bits validos de um quadro.
  * Parametros: quadro = fluxo recebido;
  * tipo = 0 para paridade par e 1 para paridade impar.
  * Retorno: void.
  *********************************************************************/
  private void verificarParidade(int[] quadro, int tipo) {
    erroDetectado = false;
    int paridadeCalculada = tipo;

    for (int i = 0; i < tamanhoDoQuadroEmVerificacao; i++) {
      paridadeCalculada ^= obterBitDoQuadro(quadro, inicioDoQuadroEmVerificacao + i);
    }

    int paridadeRecebida = obterBitDoQuadro(quadro, inicioDoQuadroEmVerificacao + tamanhoDoQuadroEmVerificacao);

    erroDetectado = paridadeCalculada != paridadeRecebida;
  } // Fim do metodo verificarParidade

  /*********************************************************************
  * Metodo: verificarQuadrosComParidade
  * Funcao: verificar a paridade de cada quadro logico e reconstruir
  *         o fluxo enquadrado sem os bits de controle.
  * Parametros: quadro = fluxo protegido; tipo = paridade par ou impar.
  * Retorno: void.
  *********************************************************************/
  private void verificarQuadrosComParidade(int[] quadro, int tipo) {
    if (quantidadeDeBitsValidos <= 0 || quantidadeDeBitsValidos > quadro.length * 32) {
      erroDetectado = true;
      return;
    }

    int[] semParidade = new int[quadro.length];
    int origem = 0;
    int destino = 0;

    while (origem < quantidadeDeBitsValidos) {
      int fim = encontrarFimDoQuadro(quadro, origem);

      // Deve existir um bit de paridade logo depois do quadro
      if (fim <= origem || fim >= quantidadeDeBitsValidos) {
        erroDetectado = true;
        return;
      }

      inicioDoQuadroEmVerificacao = origem;
      tamanhoDoQuadroEmVerificacao = fim - origem;

      if (tipo == 0) {
        camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadro);
      }
      else {
        camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadro);
      }

      if (erroDetectado) {
        System.out.println("Quadro descartado por erro de paridade.");
        return;
      }

      for (int i = origem; i < fim; i++) {
        inserirBitNoQuadro(semParidade, destino++, obterBitDoQuadro(quadro, i));
      }

      origem = fim + 1; // Ignora o bit de paridade verificado
    }

    if (origem != quantidadeDeBitsValidos) {
      erroDetectado = true;
      return;
    }

    quadroSemControleDeErro = new int[(destino + 31) / 32];
    for (int i = 0; i < quadroSemControleDeErro.length; i++) {
      quadroSemControleDeErro[i] = semParidade[i];
    }
  } // Fim do metodo verificarQuadrosComParidade

  /*********************************************************************
  * Metodo: verificarQuadrosComCRC
  * Funcao: verificar os 32 bits de CRC de cada quadro e reconstruir
  *         os dados enquadrados sem os bits de controle.
  * Parametros: quadro = fluxo de bits recebido com CRC.
  * Retorno: void.
  *********************************************************************/
  private void verificarQuadrosComCRC(int[] quadro) {
    if (quadro == null || quantidadeDeBitsValidos <= 0 || quantidadeDeBitsValidos > quadro.length * 32) {
      erroDetectado = true;
      return;
    }

    int[] semCRC = new int[quadro.length];
    int origem = 0;
    int destino = 0;

    while (origem < quantidadeDeBitsValidos) {
      int fim = encontrarFimDoQuadro(quadro, origem);

      // Cada quadro deve conter 32 bits adicionais de CRC
      if (fim <= origem || fim + 32 > quantidadeDeBitsValidos) {
        erroDetectado = true;
        return;
      }

      inicioDoQuadroEmVerificacao = origem;
      tamanhoDoQuadroEmVerificacao = fim - origem;

      camadaEnlaceDadosReceptoraControleDeErroCRC(quadro);

      if (erroDetectado) {
        System.out.println("Quadro descartado por erro de CRC-32.");
        return;
      }

      // Copia somente os bits enquadrados
      for (int i = origem; i < fim; i++) {
        inserirBitNoQuadro(semCRC, destino++, obterBitDoQuadro(quadro, i));
      }

      origem = fim + 32;
    }

    if (origem != quantidadeDeBitsValidos) {
      erroDetectado = true;
      return;
    }

    quadroSemControleDeErro = new int[(destino + 31) / 32];

    for (int i = 0; i < quadroSemControleDeErro.length; i++) {
      quadroSemControleDeErro[i] = semCRC[i];
    }
  } // Fim do metodo verificarQuadrosComCRC

  /*********************************************************************
  * Metodo: verificarQuadrosComHamming
  * Funcao: verificar os quadros Hamming de 38 bits
  *         e reunir os dados enquadrados em um unico vetor.
  * Parametros: quadro = bits protegidos recebidos.
  * Retorno: void.
  *********************************************************************/
  private void verificarQuadrosComHamming(int[] quadro) {
    // Cada quadro de Contagem tem 32 bits de dados e 6 de paridade
    final int BITS_POR_QUADRO = 38;

    if (quadro == null || quantidadeDeBitsValidos <= 0 || quantidadeDeBitsValidos > quadro.length * 32 || quantidadeDeBitsValidos % BITS_POR_QUADRO != 0) {
      erroDetectado = true;
      return;
    }

    int quantidadeDeQuadros = quantidadeDeBitsValidos / BITS_POR_QUADRO;
    int[] dadosRecuperados = new int[quantidadeDeQuadros];

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      inicioDoQuadroEmVerificacao = i * BITS_POR_QUADRO;
      tamanhoDoQuadroEmVerificacao = 32;

      camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(quadro);

      if (erroDetectado) {
        return;
      }

      dadosRecuperados[i] = quadroSemControleDeErro[0];
    }

    quadroSemControleDeErro = dadosRecuperados;
    erroDetectado = false;
  } // Fim do metodo verificarQuadrosComHamming

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCRC
  * Funcao: verificar o resto CRC-32 dos dados e dos 32 bits recebidos.
  * Parametros: quadro = fluxo recebido com o CRC de cada quadro.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErroCRC(int[] quadro) {
    erroDetectado = true; // Suponhamos, inicialmente, o pior caso: o erro

    int inicio = inicioDoQuadroEmVerificacao;
    int fim = inicio + tamanhoDoQuadroEmVerificacao + 32;

    if (quadro == null || inicio < 0 || tamanhoDoQuadroEmVerificacao <= 0 || fim > quadro.length * 32) {
      return;
    }

    int polinomio = 0x04C11DB7; // 100000100110000010001110110110111
    int resto = 0;

    // Processa os bits do quadro, incluindo os 32 bits de CRC
    for (int i = inicio; i < fim; i++) {
      int bit = obterBitDoQuadro(quadro, i);
      int bitMaisSignificativo = (resto >>> 31) & 1;

      resto = (resto << 1) | bit;

      if (bitMaisSignificativo == 1) {
        resto ^= polinomio;
      }
    }

    erroDetectado = resto != 0;
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroCRC

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming
  * Funcao: detectar erros pelo codigo de Hamming e descartar quadros
  *         com sindrome diferente de zero; retirar as paridades.
  * Parametros: quadro = fluxo recebido com bits de Hamming.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(int[] quadro) {
    erroDetectado = true;
    quadroSemControleDeErro = null;

    int dados = tamanhoDoQuadroEmVerificacao;
    int inicio = inicioDoQuadroEmVerificacao;
    int paridades = 0;

    // 2^r >= m + r + 1
    while ((1L << paridades) < dados + paridades + 1) {
      paridades++;
    }

    int  tamanho = dados + paridades;
    int total = quantidadeDeBitsValidos >= 0 ? quantidadeDeBitsValidos : (quadro == null ? 0 : quadro.length * 32);

    if (quadro == null || inicio < 0 || dados <= 0 || total > quadro.length * 32 || (long) inicio + tamanho > total) {
      return;
    }

    // Cada paridade que falha contribui com sua posicao na sindrome
    int sindrome = 0;

    for (int posicaoParidade = 1; posicaoParidade <= tamanho; posicaoParidade *= 2) {
      int paridade = 0;

      for (int posicao = 1; posicao <= tamanho; posicao++) {
        if ((posicao & posicaoParidade) != 0) {
          paridade ^= obterBitDoQuadro(quadro, inicio + posicao - 1);
        }
      }

      if (paridade != 0) {
        sindrome |= posicaoParidade;
      }
    }

    // Uma sindrome alem do quadro nao identifica um bit corrigivel
    if (sindrome != 0) {
      return;
    }

    quadroSemControleDeErro = new int[(dados + 31) / 32];
    int destino = 0;

     // Remove as posicoes 1, 2, 4, 8... e corrige o bit indicado
     for (int posicao = 1; posicao <= tamanho; posicao++) {
      if ((posicao & (posicao - 1)) != 0) {
        int bit = obterBitDoQuadro(quadro, inicio + posicao - 1);

        inserirBitNoQuadro(quadroSemControleDeErro, destino++, bit);
      }
     }

     erroDetectado = false;
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming

  /*********************************************************************
  * Metodo: encontrarFimDoQuadro
  * Funcao: encontrar o fim de um quadro dentro do fluxo protegido.
  * Parametros: quadro = fluxo protegido; inicio = primeiro bit.
  * Retorno: primeiro indice apos os bits do quadro, ou -1.
  *********************************************************************/
  private int encontrarFimDoQuadro(int[] quadro, int inicio) {
    int tipo = ControllerInicial.getTipoDeEnquadramento();
    int total = quantidadeDeBitsValidos;

    if (tipo == 0) {
      return inicio + 33 <= total ? inicio + 32 : -1;
    }

    if (tipo == 1) {
      if (inicio + 8 > total || lerByte(quadro, inicio) != 'F') {
        return -1;
      }

      boolean escapado = false;
      for (int posicao = inicio + 8; posicao + 8 < total; posicao += 8) {
        int valor = lerByte(quadro, posicao);
        if (escapado) {
          escapado = false;
        }
        else if (valor == '|') {
          escapado = true;
        }
        else if (valor == 'F') {
          return posicao + 8;
        }
      }
    }
    else if (tipo == 2) {
      if (!ehFlag(quadro, inicio, total, 0x7E)) {
        return -1;
      }

      for (int posicao = inicio + 8; posicao + 8 < total; posicao++) {
        if (ehFlag(quadro, posicao, total, 0x7E)) {
          return posicao + 8;
        }
      }
    }

    return -1;
  } // Fim do metodo encontrarFimDoQuadro

  /*********************************************************************
  * Metodo: lerByte
  * Funcao: ler oito bits do fluxo em uma posicao especifica.
  * Parametros: quadro = bits compactados; inicio = posicao inicial.
  * Retorno: valor de 8 bits.
  *********************************************************************/
  private int lerByte(int[] quadro, int inicio) {
    int valor = 0;
    for (int i = 0; i < 8; i++) {
      valor = (valor << 1) | obterBitDoQuadro(quadro, inicio + i);
    }
    return valor;
  } // Fim do metodo lerByte

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeFluxo(int[] quadro) {
    int tipoDeControleDeFluxo = ControllerInicial.getTipoDeControleDeFluxo();

    switch (tipoDeControleDeFluxo) {
      case 3:
        camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit(quadro);
        break;
      case 4:
        camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN(quadro);
        break;
      case 5:
        camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva(quadro);
        break;
    }
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeFluxo

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit
  * Funcao: aceitar apenas o numero de sequencia esperado (0/1).
  *         Reenvios por ACK perdido sao confirmados sem duplicar dados.
  * Parametros: quadro = quadro desenquadrado e validado.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit(int[] quadro) {
    if (quadro.length == 0) {
      erroDetectado = true;
      return;
    }

    int marcador = (quadro[0] >>> 24) & 0xFF;

    if (marcador != 1 && marcador != 2) {
      erroDetectado = true;
      return;
    }

    int numeroDeSequencia = marcador - 1;
    ultimaSequenciaRecebida = numeroDeSequencia;

    if (numeroDeSequencia != sequenciaEsperada) {
      quadroDuplicado = true;
      System.out.println("Quadro duplicado " + numeroDeSequencia + ": ACK sera reenviado");
      return;
    }

    sequenciaEsperada ^= 1;

    // Retira o byte do cabecalho de enlace antes da aplicacao
    int[] dados = new int[quadro.length];
    for (int i = 0; i < quadro.length; i++) {
      int atual = quadro[i] << 8;
      int proximo = i + 1 < quadro.length ? (quadro[i + 1] >>> 24) & 0xFF : 0;
      dados[i] = atual | proximo;
    }
    quadroDesenquadrado = dados;
  } // Fim do metodo camadaEnlaceDadosReceptoraJanelaDeslizanteUmBit

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN
  * Funcao: aceitar apenas o quadro esperado. Fora de ordem eh descartado
  *         e o ACK cumulativo do ultimo quadro valido eh repetido.
  * Parametros: quadro = quadro desenquadrado e verificado.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraJanelaDeslizanteGoBackN(int[] quadro) {
    if (quadro == null || quadro.length == 0) {
      erroDetectado = true;
      return;
    }

    int marcador = (quadro[0] >>> 24) & 0xFF;

    if (marcador < 1 || marcador > 8) {
      erroDetectado = true;
      return;
    }
    
    int sequencia = marcador - 1;
    
    synchronized (CamadaEnlaceDadosReceptora.class) {
      if (sequencia != gbnSequenciaEsperada) {
        quadroDuplicado = true;
        System.out.println("Go-Back-N receptor: descartando seq = " + sequencia + " (esperada " + gbnSequenciaEsperada + ")");
        
        return;
      }

      gbnUltimoAck = sequencia;
      gbnSequenciaEsperada = (gbnSequenciaEsperada + 1) % 8;
    }

    // O cabecalho com a sequencia eh interno ao enlace.
    int[] dados = new int[quadro.length];
    
    for (int i = 0; i < quadro.length; i++) {
      int atual = quadro[i] << 8;
      int proximo = i + 1 < quadro.length ? (quadro[i + 1] >>> 24) & 0xFF : 0;
    
      dados[i] = atual | proximo;
    }
    
    quadroDesenquadrado = dados;
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva
  * Funcao: armazenar quadros validos fora de ordem, enviar ACK individual
  *         e liberar somente sequencias contiguas para a aplicacao.
  * Parametros: quadro = dados ja desenquadrados e validados.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraJanelaDeslizanteComRetransmissaoSeletiva(int[] quadro) {
    if (quadro == null || quadro.length == 0) {
      erroDetectado = true;
      return;
    }
    
    int marcador = (quadro[0] >>> 24) & 0xFF;
    
    if (marcador < 1 || marcador > 8) {
      erroDetectado = true;
      return;
    }
    
    int sequencia = marcador - 1;
    int[] dados = new int[quadro.length];
    
    for (int i = 0; i < quadro.length; i++) {
      int proximo = i + 1 < quadro.length ? (quadro[i + 1] >>> 24) & 0xFF : 0;
      dados[i] = (quadro[i] << 8) | proximo;
    }

    synchronized (CamadaEnlaceDadosReceptora.class) {
      int baseModulo = srBaseRecepcao % 8;
      int distancia = (sequencia - baseModulo + 8) % 8;

      srUltimoAck = sequencia; // ACK individual inclusive para duplicatas antigas

      if (distancia < 4) {
        int indiceAbsoluto = srBaseRecepcao + distancia;

        if (!bufferSeletivo.containsKey(indiceAbsoluto)) {
          bufferSeletivo.put(indiceAbsoluto, dados);
          System.out.println("SR receptor: guardou Q" + indiceAbsoluto + " (seq " + sequencia + ")");
        }

        // Nenhum quadro pode subir fora de ordem para a aplicacao
        while (bufferSeletivo.containsKey(srBaseRecepcao)) {
          int[] liberado = bufferSeletivo.remove(srBaseRecepcao);
          new CamadaAplicacaoReceptora().camadaAplicacaoReceptora(liberado);

          System.out.println("SR receptor: entregou Q" + srBaseRecepcao);
          
          srBaseRecepcao++;
        }
      }
      else {
        // Com tamanho de janela 4 e modulo 8, a outra metade do espaco representa confirmacoes perdidas de quadros ja entregues.
        System.out.println("SR receptor: quadro duplicado seq = " + sequencia);
      }
    }
    // A entrega foi feita somente quando possivel; evita entrega dupla no fluxo padrao da camadaEnlaceDadosReceptora().
    quadroDuplicado = true;
  }

  public static synchronized void reiniciarJanelaSeletiva() {
    srBaseRecepcao = 0;
    srUltimoAck = -1;
    bufferSeletivo.clear();
  }

  public static synchronized int getUltimoAckSeletivo() {
    return srUltimoAck;
  }

  public static synchronized void reiniciarJanelaGoBackN() {
    gbnSequenciaEsperada = 0;
    gbnUltimoAck = -1;
  }

  public static synchronized int getUltimoAckGoBackN() {
    return gbnUltimoAck;
  }

  public static void reiniciarJanelaUmBit() {
    sequenciaEsperada = 0;
    ultimaSequenciaRecebida = -1;
  }

  public static int getUltimaSequenciaRecebida() {
    return ultimaSequenciaRecebida;
  }

  /*********************************************************************
  * Metodo: obterByteDoQuadro
  * Funcao: obter um grupo de 8 bits de uma determinada posicao.
  * Parametros: quadro = quadro recebido;
  * indiceByte = posicao desejada.
  * Retorno: valor dos 8 bits.
  *********************************************************************/
  private int obterByteDoQuadro(int[] quadro, int indiceByte) {
    int indiceDoInteiro = indiceByte / 4;
    int posicaoNoInteiro = indiceByte % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    return (quadro[indiceDoInteiro] >>> deslocamento) & 255;
  } // Fim do metodo obterByteDoQuadro

  /*********************************************************************
  * Metodo: inserirByteNoQuadro
  * Funcao: inserir um valor de 8 bits em uma determinada
  *         posicao do quadro.
  * Parametros: quadro = quadro destino;
  * indiceByte = posicao desejada;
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
  * Metodo: ehFlag
  * Funcao: verificar se os proximos 8 bits correspondem a FLAG 01111110.
  *********************************************************************/
  private boolean ehFlag(int[] quadro, int indiceBit, int quantidadeTotalDeBits, int flag) {
    if (indiceBit + 8 > quantidadeTotalDeBits) {
      return false;
    }

    for (int i = 0; i < 8; i++) {
      int bitDoQuadro = obterBitDoQuadro(quadro, indiceBit + i);
      int bitDaFlag = (flag >>> (7 - i)) & 1;

      if (bitDoQuadro != bitDaFlag) {
        return false;
      }
    }

    return true;
  } // Fim do metodo ehFlag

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
  * Metodo: isErroDetectado
  * Funcao: informar o resultado da ultima verificacao de paridade.
  * Parametros: nenhum.
  * Retorno: true se houve erro e false caso contrario.
  *********************************************************************/
  public boolean isErroDetectado() {
    return erroDetectado;
  } // Fim do metodo isErroDetectado

} // Fim da classe CamadaEnlaceDadosReceptora
