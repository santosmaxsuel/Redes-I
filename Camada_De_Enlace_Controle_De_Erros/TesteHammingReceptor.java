import controller.ControllerInicial;
import model.CamadaEnlaceDadosTransmissora;
import model.CamadaEnlaceDadosReceptora;
import java.lang.reflect.Field;

public class TesteHammingReceptor {

  public static void main(String[] args) throws Exception {
    Field enquadramento = ControllerInicial.class.getDeclaredField("tipoDeEnquadramento");
    enquadramento.setAccessible(true);
    enquadramento.setInt(null, 0);

    CamadaEnlaceDadosTransmissora transmissora = new CamadaEnlaceDadosTransmissora();
    transmissora.camadaEnlaceDadosTransmissoraControleDeErroCodigoDeHamming(new int[] { 0x04414243 });

    int[] protegido = transmissora.getQuadroComControleDeErro();
    int total = transmissora.getQuantidadeDeBitsComControleDeErro();

    CamadaEnlaceDadosReceptora receptora = new CamadaEnlaceDadosReceptora();
    receptora.definirQuantidadeDeBitsValidos(total);

    Field dadosRecuperados = CamadaEnlaceDadosReceptora.class.getDeclaredField("quadroSemControleDeErro");
    dadosRecuperados.setAccessible(true);

    // Teste 1: quadro sem erro
    receptora.camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(protegido);
    int[] original = (int[]) dadosRecuperados.get(receptora);
    System.out.printf("Sem erro: %08X%n", original[0]);
    System.out.println("Falha na verificacao: " + receptora.isErroDetectado());

    // Teste 2: inverte um bit da palavra Hamming (posicao 13)
    int posicao = 13;
    int indice = posicao - 1;
    protegido[indice / 32] ^= 1 << (31 - indice % 32);

    receptora.camadaEnlaceDadosReceptoraControleDeErroCodigoDeHamming(protegido);
    int[] corrigido = (int[]) dadosRecuperados.get(receptora);
    System.out.printf("Apos correcao: %08X%n", corrigido[0]);
    System.out.println("Falha na verificacao: " + receptora.isErroDetectado());
  }
}
