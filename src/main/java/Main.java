
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        String path = System.getenv("PATH");
        String[] pathDirs = path.split(":");



        while (true) {
            System.out.print("$ ");
            String command = scanner.nextLine();
            
            if (command.equals("exit")) {
                break;
            } else if (command.startsWith("type ")) {
                String typeArg = command.substring(5);
                System.out.println(type(typeArg));

                // String cmd = command.substring(5);
                // if (cmd.equals("echo") || cmd.equals("type") || cmd.equals("exit")) {
                    // System.out.println(cmd + " is a shell builtin");
                // } else {
                    // System.out.println(cmd + ": not found");
                // }
            } else if (command.startsWith("echo ")) {
                System.out.println(command.substring(5));
            } else {
                System.out.println(command + ": command not found");
            }
        }
    }
    public static String type(String command) {
        String[] builtins = {"exit","echo","type"};
        for(String b : builtins) {
            if(b.equals(command)) {
                return command + " is a shell builtin";
            }
        }
        String path = System.getenv("PATH");
        if (path == null || path.isEmpty()) {
            return command + ": not found";
        }
        String[] pathDirs = path.split(File.pathSeparator);
        for (String dir : pathDirs) {
            Path filePath = Path.of(dir, command);
            if (Files.isRegularFile(filePath) && Files.isExecutable(filePath)) {
                return command + " is " + filePath;
            }
        }

        return command + ": not found";
    }

}
