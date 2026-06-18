import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
            
            // ========================================================
            // 1. THE PARSER (This completely replaces command.split)
            // ========================================================
            ArrayList<String> argsList = new ArrayList<>();
            StringBuilder currentArg = new StringBuilder();
            boolean inSingleQuote = false;

            for (int i = 0; i < command.length(); i++) {
                char c = command.charAt(i);

                if (c == '\'') {
                    // Flip the quote flag, but don't add the quote to the word
                    inSingleQuote = !inSingleQuote;
                } else if (c == ' ' && !inSingleQuote) {
                    // We hit a space OUTSIDE a quote. The word is finished!
                    if (currentArg.length() > 0) {
                        argsList.add(currentArg.toString());
                        currentArg.setLength(0); // Clear builder for next word
                    }
                } else {
                    // Any other character gets added
                    currentArg.append(c);
                }
            }
            
            // Add the final word after the loop finishes
            if (currentArg.length() > 0) {
                argsList.add(currentArg.toString());
            }

            // Convert our perfectly parsed List into the array your code expects!
            String[] parts = argsList.toArray(new String[0]);
            String cmd = parts[0];

            // ========================================================
            // 2. COMMAND EXECUTION
            // ========================================================
            
            if (cmd.equals("exit")) {
                break;
                
            } else if (cmd.equals("echo")) {
                StringBuilder echoOutput = new StringBuilder();
                for (int i = 1; i < parts.length; i++) {
                    echoOutput.append(parts[i]);
                    if (i < parts.length - 1) {
                        echoOutput.append(" "); // Put a single space back between arguments
                    }
                }
                System.out.println(echoOutput.toString());
                
            } else if (cmd.equals("type")) {
                if (parts.length > 1) {
                    System.out.println(type(parts[1]));
                }
                
            } else if (cmd.equals("pwd")) {
                System.out.println(currentDirectory);
                
            } else if (cmd.equals("cd")) {
                if (parts.length > 1) {
                    String pathString = parts[1];
                    
                    if (pathString.equals("~")) {
                        pathString = System.getenv("HOME");
                    }
                    
                    Path newPath = currentDirectory.resolve(pathString).normalize();
                    if (Files.exists(newPath) && Files.isDirectory(newPath)) {
                        currentDirectory = newPath;
                    } else {
                        System.out.println("cd: " + pathString + ": No such file or directory");
                    }
                }
                
            } else {
                if (getPath(cmd) != null) {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(parts);
                        pb.directory(currentDirectory.toFile()); 
                        pb.inheritIO();
                        Process process = pb.start();
                        process.waitFor();
                    } catch (Exception e) {
                        System.out.println("Error running program: " + e.getMessage());
                    }
                } else {
                    // Changed from `command` to `cmd` so it prints cleanly!
                    System.out.println(cmd + ": command not found");
                }
            }
        }
    }

    // ========================================================
    // 3. HELPER METHODS (You accidentally deleted these!)
    // ========================================================
    
    public static String type(String command) {
        String[] builtins = {"exit", "echo", "type", "pwd", "cd"};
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
//             ArrayList<String> argsList = new ArrayList<>();
//             StringBuilder currentArg = new StringBuilder();
//             boolean inSingleQuote = false;
//             String[] parts = command.split(" ");
//             String cmd = parts[0];

//             if (cmd.equals("exit")) {
//                 break;
//             } else if (cmd.equals("echo")) {
//                 System.out.println(command.length() > 4 ? command.substring(5) : "");
//             } else if (cmd.equals("type")) {
//                 String typeArg = command.length() > 4 ? command.substring(5) : "";
//                 System.out.println(type(typeArg));
//             } else if (cmd.equals("pwd")) {
//                 System.out.println(currentDirectory);
//             } else if (cmd.equals("cd")) {
//                 String pathString = command.length() > 3 ? command.substring(3).trim() : "";
              
//                 if (pathString.equals("~")) {
//                     pathString = System.getenv("HOME");
//                 }
//                 Path newPath = currentDirectory.resolve(pathString).normalize();
//                 // Path newPath = Path.of(pathString);
//                 if (Files.exists(newPath) && Files.isDirectory(newPath)) {
//                     currentDirectory = newPath;
//                 }else{
//                     System.out.println("cd: " + pathString + ": No such file or directory");
//                 }
//             } else {
//                 if (getPath(cmd) != null) {
//                     try {
//                         ProcessBuilder pb = new ProcessBuilder(parts);
//                         pb.inheritIO();
//                         Process process = pb.start();
//                         process.waitFor();
//                     } catch (Exception e) {
//                         System.out.println("Error running program: " + e.getMessage());
//                     }
//                 } else {
//                     System.out.println(command + ": command not found");
//                 }
//             }
//         }
//     }

//     public static String type(String command) {
//         String[] builtins = {"exit", "echo", "type", "pwd"};
//         for (String b : builtins) {
//             if (b.equals(command)) {
//                 return command + " is a shell builtin";
//             }
//         }

//         String path = getPath(command);
//         if (path != null) {
//             return command + " is " + path;
//         }

//         return command + ": not found";
//     }

//     private static String getPath(String command) {
//         String pathEnv = System.getenv("PATH");
//         if (pathEnv == null || pathEnv.isEmpty()) {
//             return null;
//         }

//         String[] pathDirs = pathEnv.split(File.pathSeparator);
//         for (String dir : pathDirs) {
//             Path filePath = Path.of(dir, command);
//             if (Files.isRegularFile(filePath) && Files.isExecutable(filePath)) {
//                 return filePath.toAbsolutePath().toString();
//             }
//         }

//         return null;
//     }
// }
