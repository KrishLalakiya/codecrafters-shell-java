
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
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

            ArrayList<String> argsList = new ArrayList<>();
            StringBuilder currentArg = new StringBuilder();

            boolean inSingleQuote = false;
            boolean inDoubleQuote = false;

            for (int i = 0; i < command.length(); i++) {
                char c = command.charAt(i);

                if (c == '\\' && !inSingleQuote && !inDoubleQuote) {
                    if (i + 1 < command.length()) {
                        currentArg.append(command.charAt(i + 1));
                        i++;
                    }
                } else if (c == '\'' && !inDoubleQuote) {
                    inSingleQuote = !inSingleQuote;
                } else if (c == '"' && !inSingleQuote) {
                    inDoubleQuote = !inDoubleQuote;
                } else if (c == ' ' && !inSingleQuote && !inDoubleQuote) {
                    if (currentArg.length() > 0) {
                        argsList.add(currentArg.toString());
                        currentArg.setLength(0);
                    }
                } else if (c == '\\' && inDoubleQuote && (i + 1 < command.length())) {
                    char nextChar = command.charAt(i + 1);
                    if (nextChar == '"' || nextChar == '\\') {
                        currentArg.append(nextChar);
                        i++;
                    } else {
                        currentArg.append(c);
                    }
                } else {
                    currentArg.append(c);
                }
            }

            if (currentArg.length() > 0) {
                argsList.add(currentArg.toString());
            }

            String[] parts = argsList.toArray(new String[0]);
            String outputFile = null;
            String errorFile = null;
            boolean appendOutput = false; // NEW: Track if we should append!
            ArrayList<String> cleanArgs = new ArrayList<>();

            for (int j = 0; j < parts.length; j++) {
                if (parts[j].equals(">") || parts[j].equals("1>")) {
                    if (j + 1 < parts.length) {
                        outputFile = parts[j + 1];
                        appendOutput = false; // Overwrite mode
                        j++;
                    }
                } else if (parts[j].equals(">>") || parts[j].equals("1>>")) { // NEW: Catch append!
                    if (j + 1 < parts.length) {
                        outputFile = parts[j + 1];
                        appendOutput = true; // Append mode
                        j++;
                    }
                } else if (parts[j].equals("2>")) {
                    if (j + 1 < parts.length) {
                        errorFile = parts[j + 1];
                        j++;
                    }
                } else {
                    cleanArgs.add(parts[j]);
                }
            }

            parts = cleanArgs.toArray(new String[0]);
            String cmd = parts[0];
            if (cmd.equals("exit")) {
                break;

            }
            if (errorFile != null) {
                Path errPath = currentDirectory.resolve(errorFile).normalize();
                Files.writeString(errPath, ""); // Creates the file or empties it if it exists
            }
            if (cmd.equals("echo")) {
                StringBuilder echoOutput = new StringBuilder();
                for (int i = 1; i < parts.length; i++) {
                    echoOutput.append(parts[i]);
                    if (i < parts.length - 1) {
                        echoOutput.append(" ");
                    }
                }

                String finalOutput = echoOutput.toString();

                // Route the output!
                // Route the output!
                if (outputFile != null) {
                    Path outPath = currentDirectory.resolve(outputFile).normalize();

                    if (appendOutput) {
                        // Append mode
                        Files.writeString(outPath, finalOutput + "\n",
                                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                    } else {
                        // Overwrite mode (default)
                        Files.writeString(outPath, finalOutput + "\n");
                    }
                } else {
                    System.out.println(finalOutput);
                }
                // StringBuilder echoOutput = new StringBuilder();
                // for (int i = 1; i < parts.length; i++) {
                // echoOutput.append(parts[i]);
                // if (i < parts.length - 1) {
                // echoOutput.append(" "); // Put a single space back between arguments
                // }
                // }
                // System.out.println(echoOutput.toString());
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

                        // 1. Route Standard Output
                        // 1. Route Standard Output
                        if (outputFile != null) {
                            File fOut = currentDirectory.resolve(outputFile).normalize().toFile();

                            if (appendOutput) {
                                // Append mode!
                                pb.redirectOutput(ProcessBuilder.Redirect.appendTo(fOut));
                            } else {
                                // Overwrite mode!
                                pb.redirectOutput(fOut);
                            }
                        } else {
                            pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                        }

                        // 2. Route Standard Error
                        if (errorFile != null) {
                            File fErr = currentDirectory.resolve(errorFile).normalize().toFile();
                            pb.redirectError(fErr);
                        } else {
                            pb.redirectError(ProcessBuilder.Redirect.INHERIT); // Send to terminal
                        }

                        // DO NOT call pb.inheritIO() here!
                        Process process = pb.start();
                        process.waitFor();
                    } catch (Exception e) {
                        System.out.println("Error running program: " + e.getMessage());
                    }
                } else {
                    System.out.println(cmd + ": command not found");
                }
            }
        }
    }

    // ========================================================
    // 3. HELPER METHODS (You accidentally deleted these!)
    // ========================================================
    public static String type(String command) {
        String[] builtins = { "exit", "echo", "type", "pwd", "cd" };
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
// ArrayList<String> argsList = new ArrayList<>();
// StringBuilder currentArg = new StringBuilder();
// boolean inSingleQuote = false;
// String[] parts = command.split(" ");
// String cmd = parts[0];

// if (cmd.equals("exit")) {
// break;
// } else if (cmd.equals("echo")) {
// System.out.println(command.length() > 4 ? command.substring(5) : "");
// } else if (cmd.equals("type")) {
// String typeArg = command.length() > 4 ? command.substring(5) : "";
// System.out.println(type(typeArg));
// } else if (cmd.equals("pwd")) {
// System.out.println(currentDirectory);
// } else if (cmd.equals("cd")) {
// String pathString = command.length() > 3 ? command.substring(3).trim() : "";
// if (pathString.equals("~")) {
// pathString = System.getenv("HOME");
// }
// Path newPath = currentDirectory.resolve(pathString).normalize();
// // Path newPath = Path.of(pathString);
// if (Files.exists(newPath) && Files.isDirectory(newPath)) {
// currentDirectory = newPath;
// }else{
// System.out.println("cd: " + pathString + ": No such file or directory");
// }
// } else {
// if (getPath(cmd) != null) {
// try {
// ProcessBuilder pb = new ProcessBuilder(parts);
// pb.inheritIO();
// Process process = pb.start();
// process.waitFor();
// } catch (Exception e) {
// System.out.println("Error running program: " + e.getMessage());
// }
// } else {
// System.out.println(command + ": command not found");
// }
// }
// }
// }
// public static String type(String command) {
// String[] builtins = {"exit", "echo", "type", "pwd"};
// for (String b : builtins) {
// if (b.equals(command)) {
// return command + " is a shell builtin";
// }
// }
// String path = getPath(command);
// if (path != null) {
// return command + " is " + path;
// }
// return command + ": not found";
// }
// private static String getPath(String command) {
// String pathEnv = System.getenv("PATH");
// if (pathEnv == null || pathEnv.isEmpty()) {
// return null;
// }
// String[] pathDirs = pathEnv.split(File.pathSeparator);
// for (String dir : pathDirs) {
// Path filePath = Path.of(dir, command);
// if (Files.isRegularFile(filePath) && Files.isExecutable(filePath)) {
// return filePath.toAbsolutePath().toString();
// }
// }
// return null;
// }
// }
