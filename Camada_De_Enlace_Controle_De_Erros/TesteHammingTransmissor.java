import controller.ControllerInicial;
import model.CamadaEnlaceDadosTransmissora;
import java.lang.reflect.Field;

public class TesteHammingTransmissor {

  public static void main(String[] args) throws Exception {
    Field campo = ControllerInicial.class.getDeclaredField("tipoDeEnquadramento");
    campo.setAccessible(true);
    campo.setInt(null, 0);

    CamadaEnlaceDadosTransmissora transmissora = new CamadaEnlaceDadosTransmissora();

    // Quadro ja enquadrado de 32 bits: contagem 4, dados "ABC"
    int[] quadro = { 0x04414243 };
    transmissora.camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(quadro);

    int[] resultado = transmissora.getQuadroComControleDeErro();
    int quantidade = transmissora.getQuantidadeDeBitsComControleDeErro();

    System.out.println("Quantidade de bits: " + quantidade);
    System.out.print("Hamming: ");

    for (int i = 0; i < quantidade; i++) {
      int bit = (resultado[i / 32] >>> (31 - (i % 32))) & 1;
      System.out.print(bit);
    }

    System.out.println();
  }
}
