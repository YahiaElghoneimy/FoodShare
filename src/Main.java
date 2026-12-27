import javax.swing.SwingUtilities;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        if (mode.equals("gui")) {
            startGui();
        } else if (mode.equals("console")) {
            new ConsoleApp().run();
        } else {
            System.out.println("FoodShare - choose a version:\n1. Graphical (GUI)\n2. Console menu");
            System.out.print("Choice: ");
            String c = new Scanner(System.in).nextLine().trim();
            if (c.equals("2")) new ConsoleApp().run();
            else startGui();
        }
    }

    private static void startGui() {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
