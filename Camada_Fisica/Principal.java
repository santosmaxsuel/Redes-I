/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/08/2026
* Nome.............: Principal.java
* Funcao...........: Iniciar a aplicacao ZapMax.
*********************************************************************/

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import controller.ControllerInicial;
import controller.ControllerPrincipal;

@SuppressWarnings("unused")
public class Principal extends Application {

  /*********************************************************************
  * Metodo: start
  * Funcao: iniciar a janela principal da aplicacao.
  * Parametros: palcoPrincipal = janela principal da aplicacao.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void start(Stage palcoPrincipal) throws Exception {
    Parent raiz = FXMLLoader.load(getClass().getResource("/view/TelaInicial.fxml"));

    Scene cena = new Scene(raiz);

    palcoPrincipal.setTitle("ZapMax");
    palcoPrincipal.setScene(cena);
    palcoPrincipal.setResizable(false);
    palcoPrincipal.centerOnScreen();
    palcoPrincipal.show();
  } // Fim do metodo start

  /*********************************************************************
  * Metodo: main
  * Funcao: iniciar a execucao do programa.
  * Parametros: args = argumentos da linha de comando.
  * Retorno: void.
  *********************************************************************/
  public static void main(String[] args) {
    launch(args);
  } // Fim do metodo main

} // Fim da classe Principal
