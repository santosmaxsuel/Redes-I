/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 08/12/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerInicial;
import controller.ControllerPrincipal;
import javafx.application.Platform;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class MeioDeComunicacao {

  private static final Semaphore CANAL_VISUAL = new Semaphore(1, true);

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

    // O identificador associa o ACK ao envio correspondente
    int identificador = CamadaEnlaceDadosTransmissora.identificadorDaTentativa();

    if (identificador >= 0) {
      CamadaEnlaceDadosTransmissora.definirTempoLimite(identificador, quantidadeDeBits);
    }

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {
      boolean canalOcupado = false;
      
      try {
        CANAL_VISUAL.acquire();
        canalOcupado = true;
      }
      catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        
        CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoGoBackN(identificador);
        CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoSeletivo(identificador);
        
        return;
      }
      try {
        if (identificador >= 0 && !CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
          CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoGoBackN(identificador);
          CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoSeletivo(identificador);

          return;
        }
        if (!obterAcessoMac(fluxoBrutoDeBits, "Host A - DADOS")) {
          CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoGoBackN(identificador);
          CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoSeletivo(identificador);

          if (identificador < 0) ControllerPrincipal.liberarControlesDepoisDaTransmissao();

          return;
        }

        ControllerPrincipal.limparSinal();
        char sinalAnterior = ' ';
        StringBuilder bitsRecebidos = new StringBuilder();

        for (int i = 0; i < fluxoDeBits.length; i++) {
          if (identificador >= 0 && !CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
            CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoGoBackN(identificador);
            CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoSeletivo(identificador);
        
            return;
          }

          int indiceDoFluxo = i / 32;
          int deslocamento = 31 - (i % 32);
          int bit = fluxoDeBits[i];

          // Somente o sinal sorteado para este quadro eh invertido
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

        Runnable recepcao = () -> {
          try {
            if (identificador >= 0 && !CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
              return;
            }

            CamadaEnlaceDadosTransmissora.prepararRecepcao();
            CamadaFisicaReceptora camadaFisicaReceptora = new CamadaFisicaReceptora();

            int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

            boolean verificarNoReceptor = tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1 || tipoDeControleDeErro == 2 || tipoDeControleDeErro == 3;
          
            if (verificarNoReceptor) {
              camadaFisicaReceptora.definirQuantidadeDeBitsValidos(fluxoDeBits.length);
              camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);

              // O resultado vem dos algoritmos de verificacao do receptor
              if (identificador >= 0) {
                if (!camadaFisicaReceptora.isErroDetectado()) {
                  // Host B envia o ACK pelo meio; so confirma ao chegar ao Host A
                  enviarAck(identificador);
                }
                else {
                  ControllerPrincipal.mostrarStatusEtapa("ERRO NO QUADRO", "status-problema");
                  System.out.println("Quadro defeituoso: ACK nao enviado");
                }
              }
              else if (camadaFisicaReceptora.isErroDetectado()) {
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
            // Uma falha de decodificacao tambem encerra a transmissao
            System.err.println("Falha na recepcao: " + excecao.getMessage());
          
            if (identificador < 0) {
              ControllerPrincipal.mostrarStatusProblema();
            }
            else {
              ControllerPrincipal.mostrarStatusEtapa("ERRO NO QUADRO", "status-problema");
            }
          }
          finally {
            if (identificador < 0) {
              ControllerPrincipal.liberarControlesDepoisDaTransmissao();
            }

            CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoGoBackN(identificador);
            CamadaEnlaceDadosTransmissora.finalizarQuadroFisicoSeletivo(identificador);
          }
        };

        Platform.runLater(() -> {
          if (identificador >= 0 && ControllerInicial.getTipoDeControleDeFluxo() == 3) {
            synchronized (CamadaEnlaceDadosTransmissora.class) {
              recepcao.run();
            }
          }
          else {
            recepcao.run();
          }
        });
      }
      finally {
        if (canalOcupado) CANAL_VISUAL.release();
      }
    });

    transmissao.setDaemon(true);
    transmissao.start();
  } // Fim do metodo meioDeComunicacao

  /*********************************************************************
  * Metodo: enviarAck
  * Funcao: enviar o ACK codificado pelo meio do Host B para o Host A.
  *         O ACK possui 16 bits: 00000110 + identificador (8 bits).
  * Parametros: identificador = tentativa do quadro confirmado.
  * Retorno: void.
  *********************************************************************/
  private void enviarAck(int identificador) {
    if (!CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
      return;
    }

    boolean goBackN = ControllerInicial.getTipoDeControleDeFluxo() == 4;
    boolean seletiva = ControllerInicial.getTipoDeControleDeFluxo() == 5;
    int sequenciaDoQuadro = goBackN ? CamadaEnlaceDadosReceptora.getUltimoAckGoBackN() : seletiva ? CamadaEnlaceDadosReceptora.getUltimoAckSeletivo() : CamadaEnlaceDadosReceptora.getUltimaSequenciaRecebida();

    if (sequenciaDoQuadro < 0) {
      return;
    }
    
    // Um bit usa ACK 0x06/0x86; GBN usa 0x30..0x37 cumulativo; seletiva usa 0x40..0x47 (ACK individual, 3 bits de sequencia).
    // O segundo byte associa o ACK a tentativa fisica.
    final int codigoAck = goBackN ? ((0x30 | (sequenciaDoQuadro & 7)) << 8) | (identificador & 0xFF) : seletiva ? ((0x40 | (sequenciaDoQuadro & 7)) << 8) | (identificador & 0xFF) : ((0x06 | (sequenciaDoQuadro << 7)) << 8) | (identificador & 0xFF);
    final int[] ack = { codigoAck << 16 };
    final int codificacao = ControllerInicial.getTipoDeCodificacao();

    CamadaFisicaTransmissora camadaFisica = new CamadaFisicaTransmissora();
    camadaFisica.definirQuantidadeDeBitsValidos(16);

    int[] fluxoAck;
    int quantidadeDeSinais;

    if (codificacao == 0) {
      fluxoAck = camadaFisica.camadaFisicaTransmissoraCodificacaoBinaria(ack);
      quantidadeDeSinais = 16;
    }
    else if (codificacao == 1) {
      fluxoAck = camadaFisica.camadaFisicaTransmissoraCodificacaoManchester(ack);
      quantidadeDeSinais = 32;
    }
    else {
      fluxoAck = camadaFisica.camadaFisicaTransmissoraCodificacaoManchesterDiferencial(ack);
      quantidadeDeSinais = 32;
    }

    System.out.println("Host B enviando ACK para o Host A: " + identificador);

    final int quantidade = quantidadeDeSinais;
    final int[] sinais = fluxoAck;
    final int[] sinaisRecebidos = new int[(quantidade + 31) / 32];

    Random sorteadorAck = new Random();

    // Um ACK tambem e um quadro de controle: no maximo um sinal com erro
    final int sinalComErro = sorteadorAck.nextInt(100) < ControllerInicial.getPorcentagemDeErro() ? sorteadorAck.nextInt(quantidade) : -1;

    Thread retorno = new Thread(() -> {
      try {
        CANAL_VISUAL.acquire();
      }
      catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
      try {
        if (!CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) return;
        if (!obterAcessoMac(sinais, "Host B - ACK")) return;

        ControllerPrincipal.mostrarStatusEtapa("ACK B -> A", "status-transmitindo");
        ControllerPrincipal.limparSinal();

        char anterior = ' ';

        for (int i = 0; i < quantidade; i++) {
          if (!CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
            return;
          }

          int bit = (sinais[i / 32] >>> (31 - i % 32)) & 1;

          if (i == sinalComErro) {
            bit ^= 1;
          }

          sinaisRecebidos[i / 32] |= bit << (31 - i % 32);

          char atual = bit == 1 ? 'A' : 'B';

          ControllerPrincipal.deslocarSinalReverso();
          ControllerPrincipal.atualizarSinalReverso(atual, anterior);

          anterior = atual;
          pausarTransmissao();
        }

        for (int i = 0; i < 8; i++) {
          if (!CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
            return;
          }
        
          ControllerPrincipal.deslocarSinalReverso();
          pausarTransmissao();
        }

        // Verifica sinais e decodifica no Host A o ACK realmente recebido
        boolean sinalInvalido = false;

        if (codificacao != 0) {
          for (int i = 0; i < quantidade; i += 2) {
            int primeiro = (sinaisRecebidos[i / 32] >>> (31 - i % 32)) & 1;
            int proximo = i + 1;
            int segundo = (sinaisRecebidos[proximo / 32] >>> (31 - proximo % 32)) & 1;

            if (primeiro == segundo) {
              sinalInvalido = true;
              break;
            }
          }
        }

        CamadaFisicaReceptora receptorAck = new CamadaFisicaReceptora();

        receptorAck.definirQuantidadeDeBitsValidos(quantidade);

        int[] decodificado;

        if (codificacao == 0) {
          decodificado = receptorAck.camadaFisicaReceptoraDecodificacaoBinaria(sinaisRecebidos);
        }
        else if (codificacao == 1) {
          decodificado = receptorAck.camadaFisicaReceptoraDecodificacaoManchester(sinaisRecebidos);
        }
        else {
          decodificado = receptorAck.camadaFisicaReceptoraDecodificacaoManchesterDiferencial(sinaisRecebidos);
        }

        int ackRecebido = (decodificado[0] >>> 16) & 0xFFFF;
        boolean sequenciaConfere = goBackN || seletiva || ((ackRecebido >>> 15) & 1) == CamadaEnlaceDadosTransmissora.getNumeroDeSequenciaAtual();
        
        if (!sinalInvalido && ackRecebido == codigoAck && sequenciaConfere && CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
          new CamadaAcessoAoMeioReceptora(true, quadro -> {
            System.out.println("ACK chegou ao Host A: " + identificador);

            if (goBackN) {
              CamadaEnlaceDadosTransmissora.confirmarAckGoBackN((ackRecebido >>> 8) & 7);
            }
            else if (seletiva) {
              CamadaEnlaceDadosTransmissora.confirmarAckSeletivo(identificador, (ackRecebido >>> 8) & 7);
            }
            else {
              CamadaEnlaceDadosTransmissora.confirmarRecepcao(identificador);
            }
          }).camadaAcessoAoMeioReceptora(decodificado);
        }
        else if (CamadaEnlaceDadosTransmissora.tentativaValida(identificador)) {
          ControllerPrincipal.mostrarStatusEtapa("ACK COM ERRO", "status-problema");
          System.out.println("ACK corrompido: aguardando timeout para retransmitir");
        }
      }
      finally {
        CANAL_VISUAL.release();
      }
    }, "ACK-HostB-HostA");

    retorno.setDaemon(true);
    retorno.start();
  } // Fim do metodo enviarAck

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

  /*********************************************************************
  * Metodo: obterAcessoMac
  * Funcao: permitir a animacao somente apos uma disputa MAC bem-sucedida.
  * Parametros: quadro = sinais preparados; origem = host e tipo de quadro.
  * Retorno: true quando o quadro pode ser entregue sem colisao.
  *********************************************************************/
  private boolean obterAcessoMac(int[] quadro, String origem) {
    CamadaAcessoAoMeioTransmissora mac = new CamadaAcessoAoMeioTransmissora(origem);
    
    mac.camadaAcessoAoMeioTransmissora(quadro);

    CanalCompartilhado.Resultado resultado = mac.getResultado();
    ControllerPrincipal.mostrarResultadoMac(origem, resultado);

    if (!resultado.sucesso) {
      ControllerPrincipal.mostrarStatusEtapa("MAC: LIMITE DE TENTATIVAS", "status-problema");

      return false;
    }

    return true;
  } // Fim do metodo obterAcessoMac

} // Fim da classe MeioDeComunicacao
