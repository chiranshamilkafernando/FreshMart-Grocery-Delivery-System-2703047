package freshmart.ui;

import freshmart.repository.K2703047_CustomerRepository;
import freshmart.repository.K2703047_OrderRepository;
import freshmart.repository.K2703047_ProductRepository;
import freshmart.service.K2703047_CustomerService;
import freshmart.service.K2703047_OrderService;
import freshmart.service.K2703047_ProductService;
import freshmart.test.K2703047_TestRunner;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;
import java.util.Scanner;

/**
 * Main application launcher for the FreshMart Grocery Delivery System.
 * Supports dual interface modes (CLI and GUI), built-in automated test execution,
 * and high-fidelity GUI snapshot synchronization.
 *
 * @author Student ID: 2703047
 */
public class K2703047_AppLauncher {

    public static void main(String[] args) {
        // Initialize Core Domain Repositories and Services (Dependency Injection)
        K2703047_ProductRepository productRepository = new K2703047_ProductRepository();
        K2703047_CustomerRepository customerRepository = new K2703047_CustomerRepository();
        K2703047_OrderRepository orderRepository = new K2703047_OrderRepository();

        K2703047_ProductService productService = new K2703047_ProductService(productRepository);
        K2703047_CustomerService customerService = new K2703047_CustomerService(customerRepository);
        K2703047_OrderService orderService = new K2703047_OrderService(orderRepository, productService);

        // Check command-line argument overrides
        if (args.length > 0) {
            String arg = args[0].toLowerCase().trim();
            if (arg.equals("--cli") || arg.equals("-c")) {
                launchCLI(productService, customerService, orderService);
                return;
            } else if (arg.equals("--gui") || arg.equals("-g")) {
                launchGUI(productService, customerService, orderService);
                return;
            } else if (arg.equals("--test") || arg.equals("-t")) {
                K2703047_TestRunner.runAllTests();
                return;
            } else if (arg.equals("--snapshot") || arg.equals("-s")) {
                File out = new File("docs/images/figure12_ui_desktop_swing_gui.png");
                K2703047_SwingGUI.exportWindowSnapshot(productService, customerService, orderService, out);
                return;
            }
        }

        // Interactive Interface Selector
        System.out.println("========================================================================");
        System.out.println("           FRESHMART GROCERY DELIVERY SYSTEM - CI6115                   ");
        System.out.println("             Kingston University | Student ID: 2703047                  ");
        System.out.println("========================================================================");
        System.out.println(" Select your preferred interface mode:");
        System.out.println("  1. Interactive Command Line Interface (CLI)");
        System.out.println("  2. Modern Desktop Graphical User Interface (Swing GUI)");
        System.out.println("  3. Run Full Automated Test Suite (All 84 Test Cases)");
        System.out.println("  4. Capture Fresh GUI Screenshot to docs/images/");
        System.out.println("  5. Exit Application");
        System.out.print("\n Enter selection (1-5): ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                launchCLI(productService, customerService, orderService);
                break;
            case "2":
                launchGUI(productService, customerService, orderService);
                break;
            case "3":
                K2703047_TestRunner.runAllTests();
                break;
            case "4":
                File out = new File("docs/images/figure12_ui_desktop_swing_gui.png");
                K2703047_SwingGUI.exportWindowSnapshot(productService, customerService, orderService, out);
                break;
            case "5":
                System.out.println("Exiting FreshMart application. Goodbye!");
                break;
            default:
                System.out.println("Invalid selection. Defaulting to Modern Swing GUI...\n");
                launchGUI(productService, customerService, orderService);
                break;
        }
    }

    public static void launchCLI(K2703047_ProductService ps, K2703047_CustomerService cs, K2703047_OrderService os) {
        K2703047_ConsoleUI cli = new K2703047_ConsoleUI(ps, cs, os);
        cli.start();
    }

    public static void launchGUI(K2703047_ProductService ps, K2703047_CustomerService cs, K2703047_OrderService os) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            K2703047_SwingGUI gui = new K2703047_SwingGUI(ps, cs, os);
            gui.setVisible(true);
        });
    }
}
