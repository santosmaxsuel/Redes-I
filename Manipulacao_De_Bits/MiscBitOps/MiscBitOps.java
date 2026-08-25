import java.util.Scanner;

public class MiscBitOps {
  public static void main(String[] args) {
    int choice, first, second, result = 0;

    Scanner scanner = new Scanner(System.in);

    while (true) {
      System.out.println("\n\nPlease choose the operation:");
      System.out.printf("%s%s", "1 - AND \n2 - Inclusive OR \n", "3 - Exclusive OR \n4 - Complement \n5 - Exit\n");
      choice = scanner.nextInt();

      switch (choice) {
        case 1: // E
          System.out.print("Please enter two integers: ");
          first = scanner.nextInt();
          BitRepresentation.display(first);
          System.out.println();
          second = scanner.nextInt();
          BitRepresentation.display(second);
          result = first & second;
          System.out.printf("\n\n%d & %d = %d", first, second, result);
          BitRepresentation.display(result);
          break;
        case 2: // Inclusive OR
          System.out.print("Please enter two integers: ");
          first = scanner.nextInt();
          BitRepresentation.display(first);
          System.out.println();
          second = scanner.nextInt();
          BitRepresentation.display(second);
          result = first | second;
          System.out.printf("\n\n%d | %d = %d", first, second, result);
          BitRepresentation.display(result);
          break;
        case 3: // Exclusive OR
          System.out.print("Please enter two integers: ");
          first = scanner.nextInt();
          BitRepresentation.display(first);
          System.out.println();
          second = scanner.nextInt();
          BitRepresentation.display(second);
          result = first ^ second;
          System.out.printf("\n\n%d ^ %d = %d", first, second, result);
          BitRepresentation.display(result);
          break;
        case 4: // Complement
          System.out.print("Please enter two integers: ");
          first = scanner.nextInt();
          BitRepresentation.display(first);
          System.out.println();
          second = scanner.nextInt();
          BitRepresentation.display(second);
          result = ~first;
          System.out.printf("\n\n%d ~ %d = %d", first, second, result);
          BitRepresentation.display(result);
          break;
        case 5: default: // Exit
          System.exit(0);
      }
    }
  }
}
