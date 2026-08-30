/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 30/08/2026
* Nome.............: AplicacaoReceptora.java
* Funcao...........: Simular o funcionamento da aplicacao receptora.
*********************************************************************/

package model;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class AplicacaoReceptora {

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
    textoMensagemReceptor.setText(mensagem);
    fundoMensagemReceptor.setVisible(true);
    textoMensagemReceptor.setVisible(true);
  } // Fim do metodo aplicacaoReceptora

} // Fim da classe AplicacaoReceptora
