import model.CamadaEnlaceDadosTransmissora;
import controller.ControllerInicial;
import java.lang.reflect.Field;

public class TesteCRC32 {

  public static void main(String[] args) throws Exception {

    // Configura Contagem de Caracteres apenas para o teste
    Field campo = ControllerInicial.class.getDeclaredField("tipoDeEnquadramento");
    campo.setAccessible(true);
    campo.setInt(null, 0);

    CamadaEnlaceDadosTransmissora transmissora = new CamadaEnlaceDadosTransmissora();

    int[] quadros = {
      0x04414243,
      0x02440000
    };

    transmissora.camadaEnlaceDadosTransmissoraControleDeErroCRC(quadros);

    int[] resultado = transmissora.getQuadroComControleDeErro();

    System.out.println("Quantidade de bits: " + transmissora.getQuantidadeDeBitsComControleDeErro());

    for (int i = 0; i < resultado.length; i++) {
      System.out.printf("Inteiro %d: %08X%n", i, resultado[i]);
    }
  }
}
