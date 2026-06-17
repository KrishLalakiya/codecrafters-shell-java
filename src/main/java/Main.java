
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String command = scanner.nextLine().trim();

            if (command.isEmpty()) {
                continue;
            }

            String[] parts = command.split(" ");
            String cmd = parts[0];

            if (cmd.equals("exit")) {
                break;
            } else if (cmd.equals("echo")) {
                System.out.println(command.substring(5));
            } else if (cmd.equals("type")) {
                String typeArg = command.substring(5);
                System.out.println(type(typeArg));

            } else {
                String execPath = getPath(cmd);

                if (execPath != null) {
                    try {
                        parts[0] = execPath;

                        // 3. Run the process with the parts array (which includes arguments)
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        pb.inheritIO(); // Connect the program's output to our console
                        Process process = pb.start();
                        process.waitFor(); // Wait for the program to finish before printing "$ " again

                    } catch (Exception e) {
                        System.out.println("Error running program: " + e.getMessage());
                    }
                } else {
                    // 4. If it's not a builtin and not in PATH, print command not found
                    System.out.println(command + ": command not found");
                }
            }
        }
    }

    public static String type(String command) {
        String[] builtins = {"exit", "echo", "type"};
        for (String b : builtins) {
            if (b.equals(command)) {
                return command + " is a shell builtin";
            }
        }
        String path = getPath(command);
        if (path != null) {
            return command + " is " + path;
        }

        return command + ": not found";
    }

    private static String getPath(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null || pathEnv.isEmpty()) {
            return null;
        }

        String[] pathDirs = pathEnv.split(File.pathSeparator);
        for (String dir : pathDirs) {
            Path filePath = Path.of(dir, command);
            if (Files.isRegularFile(filePath) && Files.isExecutable(filePath)) {
                return filePath.toAbsolutePath().toString();
            }
        }

        return null;
    }
}
