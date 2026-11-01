/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 01/11/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerInicial;
import controller.ControllerPrincipal;
import javafx.application.Platform;

import java.util.Random;

public class MeioDeComunicacao {

  private int quantidadeDeBitsValidos = -1;
  private int[] tamanhosDosQuadros;

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar quantos sinais fisicos serao transmitidos.
  * Parametros: quantidadeDeBits = total de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsValidos = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValido

  /*********************************************************************
  * Metodo: definirTamanhosDosQuadros
  * Funcao: receber os limites usados no sorteio por quadro.
  * Parametros: tamanhos = quantidades de sinais de cada quadro.
  * Retorno: void.
  *********************************************************************/
  public void definirTamanhosDosQuadros(int[] tamanhos) {
    tamanhosDosQuadros = tamanhos;
  } // Fim do metodo definirTamanhosDosQuadros

  /*********************************************************************
  * Metodo: escolherSinaisComProblema
  * Funcao: sortear por quadro e marcar no maximo um sinal de cada.
  * Parametros: quantidadeDeBits = quantidade de sinais fisicos validos;
  * porcentagemDeErros = probabilidade de problema por quadro.
  * Retorno: vetor de posicoes a serem invertidas.
  *********************************************************************/
  private boolean[] escolherSinaisComProblema(int quantidadeDeBits, int porcentagemDeErros) {
    boolean[] sinaisComProblema = new boolean[quantidadeDeBits];

    Random sorteador = new Random();
    
    int[] tamanhos = tamanhosDosQuadros != null ? tamanhosDosQuadros : new int[] { quantidadeDeBits };
    int inicio = 0;

    for (int tamanho : tamanhos) {
      if (tamanho <= 0 || inicio + tamanho > quantidadeDeBits) {
        throw new IllegalArgumentException("Tamanho de quadro invalido");
      }

      if (sorteador.nextInt(100) < porcentagemDeErros) {
        int posicao = inicio + sorteador.nextInt(tamanho);
      
        sinaisComProblema[posicao] = true;
      }

      inicio += tamanho;
    }

    if (inicio != quantidadeDeBits) {
      throw new IllegalArgumentException("Os limites dos quadros nao correspondem ao fluxo");
    }

    return sinaisComProblema;
  } // Fim do metodo escolherSinaisComProblema

  /*********************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: transmitir os bits do ponto A para o ponto B,
  *         sorteando no maximo uma inversao por quadro.
  * Parametros: fluxoBrutoDeBits = fluxo fisico compactado.
  * Retorno: void.
  *********************************************************************/
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    int quantidadeDeBits = quantidadeDeBitsValidos >= 0 ? quantidadeDeBitsValidos : fluxoBrutoDeBits.length * 32;

    int[] fluxoDeBits = new int[quantidadeDeBits];

    for (int i = 0; i < quantidadeDeBits; i++) {
      fluxoDeBits[i] = (fluxoBrutoDeBits[i / 32] >>> (31 - i % 32)) & 1;
    }

    int[] fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBits.length];
    int porcentagemDeErros = ControllerInicial.getPorcentagemDeErro();
    boolean[] sinaisComProblema = escolherSinaisComProblema(quantidadeDeBits, porcentagemDeErros);

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {
      char sinalAnterior = ' ';
      StringBuilder bitsRecebidos = new StringBuilder();

      for (int i = 0; i < fluxoDeBits.length; i++) {
        int indiceDoFluxo = i / 32;
        int deslocamento = 31 - (i % 32);
        int bit = fluxoDeBits[i];

        if (sinaisComProblema[i]) {
          bit = bit == 0 ? 1 : 0;
        }

        fluxoBrutoDeBitsPontoB[indiceDoFluxo] |= bit << deslocamento;
        bitsRecebidos.append(bit);

        char sinalAtual = bit == 1 ? 'A' : 'B';

        ControllerPrincipal.deslocarSinal();
        ControllerPrincipal.atualizarSinal(sinalAtual, sinalAnterior);

        sinalAnterior = sinalAtual;
        pausarTransmissao();
      }

      for (int i = 0; i < 8; i++) {
        ControllerPrincipal.deslocarSinal();
        pausarTransmissao();
      }

      ControllerPrincipal.atualizarQuadroRecebido(bitsRecebidos.toString());

      Platform.runLater(() -> {
        try {
          CamadaFisicaReceptora camadaFisicaReceptora = new CamadaFisicaReceptora();
          int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

          boolean verificarNoReceptor = tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1 || tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3;
          
          if (verificarNoReceptor) {
            camadaFisicaReceptora.definirQuantidadeDeBitsValidos(fluxoDeBits.length);
            camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);

            // O resultado vem dos algoritmos de verificacao do receptor
            if (camadaFisicaReceptora.isErroDetectado()) {
              ControllerPrincipal.mostrarStatusProblema();
            }
            else {
              ControllerPrincipal.mostrarStatusOk();
            }
          }
          else {
            camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
          }
        }
        catch (RuntimeException excecao) {
          System.err.println("Falha na recepcao: " + excecao.getMessage());
          ControllerPrincipal.mostrarStatusProblema();
        }
        finally {
          ControllerPrincipal.liberarControlesDepoisDaTransmissao();
        }
      });
    });

    transmissao.setDaemon(true);
    transmissao.start();
  } // Fim do metodo meioDeComunicacao

  /*********************************************************************
  * Metodo: pausarTransmissao
  * Funcao: aguardar o tempo definido pelo controle de velocidade.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void pausarTransmissao() {
    try {
      Thread.sleep(ControllerPrincipal.getTempoEntreBits());
    }
    catch (InterruptedException excecao) {
      Thread.currentThread().interrupt();
    }
  } // Fim do metodo pausarTransmissao

} // Fim da classe MeioDeComunicacao
