
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        Path currentDirectory = Path.of(System.getProperty("user.dir"));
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
                System.out.println(command.length() > 4 ? command.substring(5) : "");
            } else if (cmd.equals("type")) {
                String typeArg = command.length() > 4 ? command.substring(5) : "";
                System.out.println(type(typeArg));
            } else if (cmd.equals("pwd")) {
                System.out.println(currentDirectory);
            } else if (cmd.equals("cd")) {
                String pathString = command.length() > 3 ? command.substring(3).trim() : "";
              
                if (pathString.equals("~")) {
                    pathString = System.getenv("HOME");
                }
                Path newPath = currentDirectory.resolve(pathString).normalize();
                // Path newPath = Path.of(pathString);
                if (Files.exists(newPath) && Files.isDirectory(newPath)) {
                    currentDirectory = newPath;
                }else{
                    System.out.println("cd: " + pathString + ": No such file or directory");
                }
            } else {
                if (getPath(cmd) != null) {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        pb.inheritIO();
                        Process process = pb.start();
                        process.waitFor();
                    } catch (Exception e) {
                        System.out.println("Error running program: " + e.getMessage());
                    }
                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }
    }

    public static String type(String command) {
        String[] builtins = {"exit", "echo", "type", "pwd"};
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
