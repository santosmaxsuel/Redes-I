public class Uesb {
  public static void main(String[] args) {
    int x = 0;

    x = x | ('U' << 24);
    x = x | ('E' << 16);
    x = x | ('S' << 8);
    x = x | ('B');

    System.out.println(x);
    System.out.println(Integer.toBinaryString(x));
  }
}
