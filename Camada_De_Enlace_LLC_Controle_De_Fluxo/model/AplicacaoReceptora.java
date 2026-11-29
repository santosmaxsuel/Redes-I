/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 03/09/2026
* Nome.............: AplicacaoReceptora.java
* Funcao...........: Simular o funcionamento da aplicacao receptora.
*********************************************************************/

package model;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class AplicacaoReceptora {

  private static final int CARACTERES_POR_LINHA = 21;
  private static final double ALTURA_MINIMA_MENSAGEM = 35.0;
  private static final double BASE_INFERIOR_MENSAGEM = 465.0;

  private Label textoMensagemReceptor;
  private ImageView fundoMensagemReceptor;


  /*********************************************************************
  * Metodo: AplicacaoReceptora
  * Funcao: receber os elementos da interface usados pela aplicacao receptora.
  * Parametros: textoMensagemReceptor = texto exibido no receptor;
  * fundoMensagemReceptor = imagem de fundo da mensagem recebida.
  * Retorno: nenhum.
  *********************************************************************/
  public AplicacaoReceptora(Label textoMensagemReceptor, ImageView fundoMensagemReceptor) {
    this.textoMensagemReceptor = textoMensagemReceptor;
    this.fundoMensagemReceptor = fundoMensagemReceptor;
  } // Fim do construtor AplicacaoReceptora

  /*********************************************************************
  * Metodo: aplicacaoReceptora
  * Funcao: apresentar ao usuario a mensagem recebida.
  * Parametros: mensagem = mensagem reconstruida no receptor.
  * Retorno: void.
  *********************************************************************/
  public void aplicacaoReceptora(String mensagem) {
    int quantidadeDeLinhas = (int) Math.ceil(mensagem.length() / (double) CARACTERES_POR_LINHA);

    double altura = Math.max(ALTURA_MINIMA_MENSAGEM, (quantidadeDeLinhas * 19.0) + 6.0);

    fundoMensagemReceptor.setFitHeight(altura);
    fundoMensagemReceptor.setLayoutY(BASE_INFERIOR_MENSAGEM - altura);

    textoMensagemReceptor.setLayoutY(fundoMensagemReceptor.getLayoutY() + 7.0);
    textoMensagemReceptor.setPrefHeight(altura - 10.0);
    textoMensagemReceptor.setText(mensagem);

    fundoMensagemReceptor.setVisible(true);
    textoMensagemReceptor.setVisible(true);
  } // Fim do metodo aplicacaoReceptora

} // Fim da classe AplicacaoReceptora
